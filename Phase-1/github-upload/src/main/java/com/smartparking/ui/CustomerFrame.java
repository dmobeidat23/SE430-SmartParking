package com.smartparking.ui;

import com.smartparking.model.Reservation;
import com.smartparking.model.Spot;
import com.smartparking.model.User;
import com.smartparking.model.Vehicle;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class CustomerFrame extends JFrame {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Services services;
    private final User user;
    private final JComboBox<Vehicle> vehicles = new JComboBox<>();
    private final JComboBox<Spot> spots = new JComboBox<>();
    private final DefaultTableModel table = new DefaultTableModel(
            new String[] {"ID", "Spot", "Start", "Minutes", "Status", "Paid (JOD)"}, 0);

    public CustomerFrame(Services services, User user) {
        super("Smart Parking - " + user.fullName());
        this.services = services;
        this.user = user;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Reserve", reservePanel());
        tabs.addTab("My reservations", reservationsPanel());
        tabs.addTab("Vehicles", vehiclePanel());
        tabs.addTab("Password", passwordPanel());
        add(tabs);
        refresh();
        setSize(720, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel vehiclePanel() {
        JTextField plate = new JTextField();
        JTextField year = new JTextField();
        JTextField height = new JTextField();
        return Forms.form("Plate (12-34567)", plate, "Model year", year, "Height (cm)", height,
                "", Forms.button(this, "Add vehicle", () -> {
                    String message = services.accounts().addVehicle(user, plate.getText().trim(),
                            Integer.parseInt(year.getText().trim()), Integer.parseInt(height.getText().trim()));
                    refresh();
                    return message;
                }));
    }

    private JPanel reservePanel() {
        JTextField start = new JTextField(LocalDateTime.now().plusHours(1).format(FORMAT));
        JTextField minutes = new JTextField("120");
        JTextField payment = new JTextField();
        JButton search = Forms.button(this, "Search free spots", () -> {
            Vehicle vehicle = selectedVehicle();
            int duration = Integer.parseInt(minutes.getText().trim());
            spots.removeAllItems();
            services.reservations().availableSpots(vehicle.size(),
                    LocalDateTime.parse(start.getText().trim(), FORMAT), duration).forEach(spots::addItem);
            return spots.getItemCount() + " spot(s) free. Price "
                    + services.reservations().quote(vehicle.size(), duration) + " JOD";
        });
        JButton reserve = Forms.button(this, "Reserve and pay", () -> {
            Spot spot = (Spot) spots.getSelectedItem();
            if (spot == null) {
                return "Search for a free spot first";
            }
            String message = services.reservations().reserve(user, selectedVehicle(), spot,
                    LocalDateTime.parse(start.getText().trim(), FORMAT),
                    Integer.parseInt(minutes.getText().trim()), new BigDecimal(payment.getText().trim()));
            refresh();
            return message;
        });
        return Forms.form("Vehicle", vehicles, "Start", start, "Duration (minutes)", minutes, "", search,
                "Free spot", spots, "Payment (JOD)", payment, "", reserve);
    }

    private JPanel reservationsPanel() {
        JTable view = new JTable(table);
        JTextField extra = new JTextField("60", 5);
        JTextField payment = new JTextField("10", 5);
        JPanel buttons = new JPanel();
        buttons.add(Forms.button(this, "Check in", () -> after(services.reservations().checkIn(selected(view)))));
        buttons.add(Forms.button(this, "Check out", () -> after(services.reservations().checkOut(selected(view)))));
        buttons.add(Forms.button(this, "Cancel", () -> after(services.reservations().cancel(selected(view)))));
        buttons.add(new javax.swing.JLabel("Minutes"));
        buttons.add(extra);
        buttons.add(new javax.swing.JLabel("Pay"));
        buttons.add(payment);
        buttons.add(Forms.button(this, "Extend", () -> after(services.reservations().extend(selected(view),
                Integer.parseInt(extra.getText().trim()), new BigDecimal(payment.getText().trim())))));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(view));
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel passwordPanel() {
        JPasswordField current = new JPasswordField();
        JPasswordField next = new JPasswordField();
        return Forms.form("Current password", current, "New password", next,
                "", Forms.button(this, "Change password", () -> services.accounts().changePassword(
                        user, new String(current.getPassword()), new String(next.getPassword()))));
    }

    private Vehicle selectedVehicle() {
        Vehicle vehicle = (Vehicle) vehicles.getSelectedItem();
        if (vehicle == null) {
            throw new com.smartparking.rules.RuleException("Add a vehicle first");
        }
        return vehicle;
    }

    private int selected(JTable view) {
        if (view.getSelectedRow() < 0) {
            throw new com.smartparking.rules.RuleException("Select a reservation first");
        }
        return (Integer) table.getValueAt(view.getSelectedRow(), 0);
    }

    private String after(String message) {
        refresh();
        return message;
    }

    private void refresh() {
        vehicles.removeAllItems();
        services.accounts().vehicles(user).forEach(vehicles::addItem);
        table.setRowCount(0);
        for (Reservation r : services.reservations().reservations(user)) {
            table.addRow(new Object[] {r.id(), r.spotCode(), r.start().format(FORMAT), r.minutes(),
                    r.status(), r.paid()});
        }
    }
}
