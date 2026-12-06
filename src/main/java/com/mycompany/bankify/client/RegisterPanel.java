package com.mycompany.bankify.client;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class RegisterPanel extends JPanel {

    private final JTextField nameField = new JTextField(16);
    private final JTextField emailField = new JTextField(16);
    private final JTextField ageField = new JTextField(16);
    private final JTextField salaryField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);

    public RegisterPanel(ClientMain app) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Open an Online Account");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        addRow(gbc, 1, "Full Name:", nameField);
        addRow(gbc, 2, "Email:", emailField);
        addRow(gbc, 3, "Age:", ageField);
        addRow(gbc, 4, "Monthly Salary (DZD):", salaryField);
        addRow(gbc, 5, "Choose Password:", passwordField);

        JButton backBtn = new JButton("Back to Login");
        JButton submitBtn = new JButton("Create Account");

        gbc.gridx = 0; gbc.gridy = 6;
        add(backBtn, gbc);
        gbc.gridx = 1;
        add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            try {
                String fullName = nameField.getText().trim();
                String email = emailField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                double salary = Double.parseDouble(salaryField.getText().trim());
                String password = new String(passwordField.getPassword());

                if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required.");
                    return;
                }
                if (age < 18) {
                    JOptionPane.showMessageDialog(this, "You must be at least 18 years old.");
                    return;
                }
                
                if (age > 100) {
    JOptionPane.showMessageDialog(this, "Please enter a valid age.");
    return;
}
if (salary < 0) {
    JOptionPane.showMessageDialog(this, "The salary cannot be negative.");
    return;
}
if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
    JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
    return;
}
if (password.length() < 4) {
    JOptionPane.showMessageDialog(this, "The password must contain at least 4 characters.");
    return;
}

                String newAccountNumber = app.getBankService().register(fullName, email, age, salary, password);

                // Show selectable text field in dialog so user can copy their 14-digit number
                JTextField copyField = new JTextField(newAccountNumber);
                copyField.setEditable(false);
                Object[] msg = {
                    "Account created successfully! Save your 14-digit Account Number:",
                    copyField
                };
                JOptionPane.showMessageDialog(this, msg, "Account Opened", JOptionPane.INFORMATION_MESSAGE);

                clearFields();
                app.goToLoginWithAccount(newAccountNumber);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age and Salary must be valid numbers.", "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        backBtn.addActionListener(e -> app.showScreen("LOGIN"));
    }

    private void addRow(GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row;
        add(new JLabel(label), gbc);
        gbc.gridx = 1;
        add(field, gbc);
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        ageField.setText("");
        salaryField.setText("");
        passwordField.setText("");
    }
}
