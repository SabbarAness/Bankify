package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.BankService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.rmi.RemoteException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class TransferPanel extends JPanel {

    private final BankService bank;
    private final String accountNumber;
    private final Runnable onSuccess;

    private final JTextField recipientField = new JTextField(16);
    private final JTextField amountField = new JTextField(10);
    private final JLabel messageLabel = new JLabel(" ");

    public TransferPanel(BankService bank, String accountNumber, Runnable onSuccess) {
        this.bank = bank;
        this.accountNumber = accountNumber;
        this.onSuccess = onSuccess;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Recipient account (14 digits):"));
        form.add(recipientField);
        form.add(new JLabel("Amount:"));
        form.add(amountField);

        JButton sendButton = new JButton("Transfer");
        sendButton.addActionListener(e -> doTransfer());
        form.add(new JLabel(""));
        form.add(sendButton);

        add(form, BorderLayout.NORTH);
        add(messageLabel, BorderLayout.CENTER);
    }

    private void doTransfer() {
        String recipient = recipientField.getText().trim();
        if (!recipient.matches("\\d{14}")) {
            showError("The recipient account must contain exactly 14 digits.");
            return;
        }
        try {
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            bank.transfer(accountNumber, recipient, amount);

            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText("Transfer of " + amount + " sent to " + recipient + ".");
            recipientField.setText("");
            amountField.setText("");
            onSuccess.run();
        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");
        } catch (RemoteException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        messageLabel.setForeground(Color.RED);
        messageLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

