package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.BankService;
import com.mycompany.bankify.shared.Client;
import com.mycompany.bankify.shared.Loan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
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

public class LoanPanel extends JPanel {

    private final BankService bankService;
    private final Client client;
    private final Runnable onBalanceChanged; // Optional callback to refresh dashboard balance

    private final JTextField amountField = new JTextField(12);
    private final JComboBox<Integer> durationBox = new JComboBox<>(new Integer[]{12, 24, 36, 48, 60});
    private final DefaultTableModel tableModel;

    public LoanPanel(BankService bankService, Client client, Runnable onBalanceChanged) {
        this.bankService = bankService;
        this.client = client;
        this.onBalanceChanged = onBalanceChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Top: Eligibility Info + Request Form
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        double maxMonthly = Math.round(client.getSalary() * 0.30 * 100.0) / 100.0;
        JLabel infoLabel = new JLabel(
            "Age: " + client.getAge() + " yrs | Salary: " + client.getSalary() + " DZD | Max Monthly Payment (30%): " + maxMonthly + " DZD"
        );
        topPanel.add(infoLabel);

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.add(new JLabel("Amount (DZD):"));
        formPanel.add(amountField);
        formPanel.add(new JLabel("Duration (Months):"));
        formPanel.add(durationBox);

        JButton submitBtn = new JButton("Request Credit");
        formPanel.add(submitBtn);
        topPanel.add(formPanel);

        add(topPanel, BorderLayout.NORTH);

        // Center: Loan History Table
        String[] columns = {"ID", "Amount (DZD)", "Months", "Monthly Payment", "Status", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable loanTable = new JTable(tableModel);
        add(new JScrollPane(loanTable), BorderLayout.CENTER);

        submitBtn.addActionListener(e -> handleLoanRequest());
        loadLoans();
    }

    private void handleLoanRequest() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            int months = (Integer) durationBox.getSelectedItem();

            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Enter a positive amount.");
                return;
            }

            Loan result = bankService.requestLoan(client.getAccountNumber(), amount, months);

            if ("APPROVED".equals(result.getStatus())) {
                JOptionPane.showMessageDialog(this,
                    "Credit APPROVED!\nMonthly Payment: " + result.getMonthlyPayment() + " DZD\n" + amount + " DZD has been added to your balance.",
                    "Credit Approved", JOptionPane.INFORMATION_MESSAGE);
                if (onBalanceChanged != null) {
                    onBalanceChanged.run();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Credit REJECTED.\nCalculated Monthly Payment (" + result.getMonthlyPayment()
                    + " DZD) exceeds 30% of your salary, or age at loan completion exceeds 65.",
                    "Credit Rejected", JOptionPane.WARNING_MESSAGE);
            }

            amountField.setText("");
            loadLoans();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Server error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadLoans() {
        try {
            tableModel.setRowCount(0);
            List<Loan> loans = bankService.getLoans(client.getAccountNumber());
            for (Loan l : loans) {
                tableModel.addRow(new Object[]{
                    l.getId(),
                    l.getAmount(),
                    l.getDurationMonths(),
                    l.getMonthlyPayment(),
                    l.getStatus(),
                    l.getCreatedAt()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load loan history: " + ex.getMessage());
        }
    }
}