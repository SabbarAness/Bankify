package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.BankService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.rmi.RemoteException;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class ExchangeRatePanel extends JPanel {

    private final BankService bank;
    private Map<String, Double> rates; // units per 1 EUR

    private final DefaultTableModel ratesModel = new DefaultTableModel(
            new Object[]{"Currency", "Rate (per 1 EUR)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTextField amountField = new JTextField(10);
    private final JComboBox<String> fromBox = new JComboBox<>();
    private final JComboBox<String> toBox = new JComboBox<>();
    private final JLabel resultLabel = new JLabel(" ");

    public ExchangeRatePanel(BankService bank) {
        this.bank = bank;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(new JTable(ratesModel)), BorderLayout.CENTER);
        add(buildConverter(), BorderLayout.SOUTH);

        loadRates();
    }

    private JPanel buildConverter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(fromBox);
        panel.add(new JLabel("to"));
        panel.add(toBox);

        JButton convertButton = new JButton("Convert");
        convertButton.addActionListener(e -> convert());
        panel.add(convertButton);
        panel.add(resultLabel);
        return panel;
    }

    private void loadRates() {
        try {
            rates = bank.getExchangeRates();
            ratesModel.setRowCount(0);
            fromBox.removeAllItems();
            toBox.removeAllItems();
            for (Map.Entry<String, Double> entry : rates.entrySet()) {
                ratesModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
                fromBox.addItem(entry.getKey());
                toBox.addItem(entry.getKey());
            }
            toBox.setSelectedIndex(Math.min(1, toBox.getItemCount() - 1));
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void convert() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            String from = (String) fromBox.getSelectedItem();
            String to = (String) toBox.getSelectedItem();

            // Convert to EUR first, then to the target currency
            double inEur = amount / rates.get(from);
            double result = inEur * rates.get(to);

            resultLabel.setText(String.format("%.2f %s = %.2f %s", amount, from, result, to));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

