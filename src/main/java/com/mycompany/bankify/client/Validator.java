package com.mycompany.bankify.client;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class Validator {

    private Validator() {}

    // Returns the amount, or null (after showing an error) if it is not a valid positive number
    public static Double parseAmount(Component parent, String text) {
        if (text == null || text.trim().isEmpty()) {
            showError(parent, "Please enter an amount.");
            return null;
        }
        try {
            double value = Double.parseDouble(text.trim().replace(',', '.'));
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                showError(parent, "Please enter a valid number, for example 150.50.");
                return null;
            }
            if (value <= 0) {
                showError(parent, "The amount must be greater than zero.");
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            showError(parent, "Please enter a valid number, for example 150.50.");
            return null;
        }
    }

    // Returns true if the text is exactly 14 digits
    public static boolean isAccountNumber(Component parent, String text) {
        if (text == null || !text.trim().matches("\\d{14}")) {
            showError(parent, "The account number must contain exactly 14 digits.");
            return false;
        }
        return true;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
