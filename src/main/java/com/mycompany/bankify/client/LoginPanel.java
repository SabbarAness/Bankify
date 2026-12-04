package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.Client;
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

public class LoginPanel extends JPanel {

    private final JTextField accountField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);

    public LoginPanel(ClientMain app) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Bankify - Sign In");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Account Number (14 digits):"), gbc);
        gbc.gridx = 1;
        add(accountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        JButton goRegisterBtn = new JButton("Open New Account");

        gbc.gridx = 0; gbc.gridy = 3;
        add(goRegisterBtn, gbc);
        gbc.gridx = 1;
        add(loginBtn, gbc);

        loginBtn.addActionListener(e -> {
            String accNum = accountField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (accNum.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in both fields.");
                return;
            }

            try {
                Client client = app.getBankService().login(accNum, pass);
                if (client != null) {
                    passwordField.setText("");
                    app.onLoginSuccess(client);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid account number or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Server error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        goRegisterBtn.addActionListener(e -> app.showScreen("REGISTER"));
    }

    public void prefillAccountNumber(String accNum) {
        accountField.setText(accNum);
        passwordField.setText("");
    }
}