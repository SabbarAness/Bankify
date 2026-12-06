package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.BankService;
import com.mycompany.bankify.shared.Client;
import com.mycompany.bankify.shared.Transaction;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.rmi.RemoteException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final BankService bank;
    private final String accountNumber;

    private final JLabel nameLabel = new JLabel();
    private final JLabel accountLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();
    private final DefaultTableModel statementModel = new DefaultTableModel(
            new Object[]{"Date", "Type", "Amount", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTextField amountField = new JTextField(10);
    private final JLabel messageLabel = new JLabel(" ");

    public DashboardPanel(BankService bank,Client client) {
        
        this.bank = bank;
        this.accountNumber = client.getAccountNumber();

        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", buildOverviewTab());
        tabs.addTab("Deposit / Withdraw", buildOperationsTab());
        tabs.addTab("Transfer", new TransferPanel(bank, accountNumber, this::refresh));
        tabs.addTab("Exchange Rates", new ExchangeRatePanel(bank));
        tabs.addTab("Credit / Loan", new LoanPanel(bank, client, this::refresh));
        add(tabs, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel info = new JPanel(new GridLayout(3, 1));
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(Font.BOLD, 18f));
        info.add(nameLabel);
        info.add(accountLabel);
        info.add(balanceLabel);

        panel.add(info, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(statementModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildOperationsTab() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Amount:"));
        form.add(amountField);

        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        depositButton.addActionListener(e -> doOperation(true));
        withdrawButton.addActionListener(e -> doOperation(false));
        form.add(depositButton);
        form.add(withdrawButton);

        JPanel wrapper = new JPanel(new BorderLayout(10, 10));
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        wrapper.add(form, BorderLayout.NORTH);
        wrapper.add(messageLabel, BorderLayout.CENTER);
        return wrapper;
    }

    private void doOperation(boolean isDeposit) {
        try {
            double amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
            if (isDeposit) {
                bank.deposit(accountNumber, amount);
            } else {
                bank.withdraw(accountNumber, amount);
            }
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText((isDeposit ? "Deposit" : "Withdrawal") + " of " + amount + " completed.");
            amountField.setText("");
            refresh();
        } catch (NumberFormatException e) {
            showError("Please enter a valid amount.");
        } catch (RemoteException e) {
            showError(e.getMessage());
        }
    }

    public void refresh() {
        try {
            Client client = bank.getClientInfo(accountNumber);
            nameLabel.setText("Holder: " + client.getFullName());
            accountLabel.setText("Account number: " + client.getAccountNumber());
            balanceLabel.setText("Balance: " + String.format("%.2f", client.getBalance()));

            statementModel.setRowCount(0);
            List<Transaction> statement = bank.getStatement(accountNumber);
            for (Transaction t : statement) {
                statementModel.addRow(new Object[]{
                        t.getDate().format(DATE_FORMAT),
                        t.getType(),
                        String.format("%.2f", t.getAmount()),
                        t.getDescription()
                });
            }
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

