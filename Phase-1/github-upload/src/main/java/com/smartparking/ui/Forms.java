package com.smartparking.ui;

import com.smartparking.rules.RuleException;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Small helpers shared by the screens. */
final class Forms {
    private Forms() { }

    /** A two-column form. Items are label, field, label, field... */
    static JPanel form(Object... items) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < items.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            panel.add(items[i] instanceof String text ? new JLabel(text) : (JComponent) items[i], c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add((JComponent) items[i + 1], c);
        }
        JPanel top = new JPanel(new java.awt.BorderLayout());
        top.add(panel, java.awt.BorderLayout.NORTH);
        return top;
    }

    static JButton button(Component parent, String text, Supplier<String> action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> run(parent, action));
        return button;
    }

    /** Runs an action and shows its result or its validation message. */
    static void run(Component parent, Supplier<String> action) {
        try {
            String message = action.get();
            if (message != null) {
                JOptionPane.showMessageDialog(parent, message);
            }
        } catch (NumberFormatException e) {
            error(parent, "Enter a valid number");
        } catch (java.time.format.DateTimeParseException e) {
            error(parent, "Use the date format yyyy-MM-dd HH:mm");
        } catch (RuleException | IllegalStateException e) {
            error(parent, e.getMessage());
        }
    }

    private static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
