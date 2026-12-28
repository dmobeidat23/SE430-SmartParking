package com.smartparking.ui;

import com.smartparking.model.Role;
import com.smartparking.model.User;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    public LoginFrame(Services services) {
        super("Smart Parking - Sign in");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sign in", loginPanel(services));
        if (!services.accounts().hasAdmin()) {
            tabs.addTab("Create administrator", registerPanel(services, true));
            tabs.setSelectedIndex(1);
        }
        tabs.addTab("Register", registerPanel(services, false));
        add(tabs);
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel loginPanel(Services services) {
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        return Forms.form("Email", email, "Password", password, "", Forms.button(this, "Sign in", () -> {
            User user = services.accounts().login(email.getText().trim(), new String(password.getPassword()));
            JFrame next = user.role() == Role.ADMIN
                    ? new AdminFrame(services, user) : new CustomerFrame(services, user);
            next.setVisible(true);
            dispose();
            return null;
        }));
    }

    private JPanel registerPanel(Services services, boolean admin) {
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField age = new JTextField();
        JPasswordField password = new JPasswordField();
        return Forms.form("Full name", name, "Email", email, "Age", age, "Password", password,
                "", Forms.button(this, "Create account", () -> {
                    int years = Integer.parseInt(age.getText().trim());
                    String secret = new String(password.getPassword());
                    return admin
                            ? services.accounts().createFirstAdmin(name.getText(), email.getText().trim(), years, secret)
                            : services.accounts().register(name.getText(), email.getText().trim(), years, secret);
                }));
    }
}
