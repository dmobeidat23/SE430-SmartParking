package com.smartparking.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** The single point of access to SQLite. All queries use parameters. */
public class Database implements AutoCloseable {
    /** Turns one result row into an object. */
    public interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    private static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY, email TEXT UNIQUE NOT NULL,"
            + " full_name TEXT NOT NULL, age INTEGER, role TEXT NOT NULL, password_hash TEXT NOT NULL,"
            + " failed_attempts INTEGER NOT NULL DEFAULT 0, locked_at TEXT)",
        "CREATE TABLE IF NOT EXISTS vehicles(id INTEGER PRIMARY KEY, user_id INTEGER NOT NULL REFERENCES users(id),"
            + " plate TEXT UNIQUE NOT NULL, model_year INTEGER, height_cm INTEGER, size TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS floors(floor INTEGER PRIMARY KEY, capacity INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS spots(id INTEGER PRIMARY KEY, code TEXT UNIQUE NOT NULL,"
            + " floor INTEGER NOT NULL REFERENCES floors(floor), size TEXT NOT NULL, maintenance_until TEXT)",
        "CREATE TABLE IF NOT EXISTS rates(size TEXT PRIMARY KEY, hourly TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS reservations(id INTEGER PRIMARY KEY, user_id INTEGER NOT NULL REFERENCES users(id),"
            + " vehicle_id INTEGER NOT NULL REFERENCES vehicles(id), spot_id INTEGER NOT NULL REFERENCES spots(id),"
            + " start TEXT NOT NULL, minutes INTEGER NOT NULL, status TEXT NOT NULL, paid TEXT NOT NULL,"
            + " penalty TEXT NOT NULL DEFAULT '0.00', refund TEXT NOT NULL DEFAULT '0.00', created_on TEXT NOT NULL)"
    };

    private final Connection connection;

    public Database(String file) {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + file);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                for (String sql : SCHEMA) {
                    statement.execute(sql);
                }
            }
            seed();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot open the database", e);
        }
    }

    /** Default floors, rates and spots, added once to an empty database. */
    private void seed() {
        if (number("SELECT COUNT(*) FROM rates") > 0) {
            return;
        }
        update("INSERT INTO rates VALUES ('COMPACT','1.00'), ('STANDARD','1.50'), ('LARGE','2.00')");
        for (int floor = 1; floor <= 2; floor++) {
            update("INSERT INTO floors VALUES (?, 20)", floor);
            String[] sizes = {"COMPACT", "COMPACT", "STANDARD", "STANDARD", "LARGE"};
            for (int i = 0; i < sizes.length; i++) {
                update("INSERT INTO spots(code, floor, size) VALUES (?,?,?)",
                        String.format("F%d-%02d", floor, i + 1), floor, sizes[i]);
            }
        }
    }

    public int update(String sql, Object... values) {
        try (PreparedStatement statement = prepare(sql, values)) {
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database update failed", e);
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... values) {
        try (PreparedStatement statement = prepare(sql, values); ResultSet rows = statement.executeQuery()) {
            List<T> result = new ArrayList<>();
            while (rows.next()) {
                result.add(mapper.map(rows));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Database query failed", e);
        }
    }

    public int number(String sql, Object... values) {
        return query(sql, row -> row.getInt(1), values).get(0);
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot close the database", e);
        }
    }
}
