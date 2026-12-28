package com.smartparking.ui;

import com.smartparking.model.Spot;
import com.smartparking.model.SpotSize;
import com.smartparking.model.User;
import java.math.BigDecimal;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class AdminFrame extends JFrame {
    private final Services services;
    private final User admin;
    private final JComboBox<Spot> spots = new JComboBox<>();

    public AdminFrame(Services services, User admin) {
        super("Smart Parking - Administrator");
        this.services = services;
        this.admin = admin;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add spot", spotPanel());
        tabs.addTab("Floor capacity", capacityPanel());
        tabs.addTab("Rates", ratePanel());
        tabs.addTab("Maintenance", maintenancePanel());
        add(tabs);
        refresh();
        setSize(560, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel spotPanel() {
        JTextField floor = new JTextField();
        JTextField number = new JTextField();
        JComboBox<SpotSize> size = new JComboBox<>(SpotSize.values());
        return Forms.form("Floor (1-5)", floor, "Number (1-99)", number, "Size", size,
                "", Forms.button(this, "Add spot", () -> {
                    String message = services.admin().addSpot(admin, Integer.parseInt(floor.getText().trim()),
                            Integer.parseInt(number.getText().trim()), (SpotSize) size.getSelectedItem());
                    refresh();
                    return message;
                }));
    }

    private JPanel capacityPanel() {
        JTextField floor = new JTextField();
        JTextField capacity = new JTextField();
        return Forms.form("Floor", floor, "Capacity (1-50)", capacity, "", Forms.button(this, "Save",
                () -> services.admin().setCapacity(admin, Integer.parseInt(floor.getText().trim()),
                        Integer.parseInt(capacity.getText().trim()))));
    }

    private JPanel ratePanel() {
        JComboBox<SpotSize> size = new JComboBox<>(SpotSize.values());
        JTextField rate = new JTextField();
        return Forms.form("Size", size, "Hourly rate (JOD)", rate, "", Forms.button(this, "Update rate",
                () -> services.admin().updateRate(admin, (SpotSize) size.getSelectedItem(),
                        new BigDecimal(rate.getText().trim()))));
    }

    private JPanel maintenancePanel() {
        JTextField hours = new JTextField();
        return Forms.form("Spot", spots, "Hours (1-72)", hours, "", Forms.button(this, "Schedule",
                () -> services.admin().scheduleMaintenance(admin, (Spot) spots.getSelectedItem(),
                        Integer.parseInt(hours.getText().trim()))));
    }

    private void refresh() {
        spots.removeAllItems();
        services.admin().spots().forEach(spots::addItem);
    }
}
