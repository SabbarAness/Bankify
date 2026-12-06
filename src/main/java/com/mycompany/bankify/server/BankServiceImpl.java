package com.mycompany.bankify.server;

import com.mycompany.bankify.shared.BankService;
import com.mycompany.bankify.shared.Client;
import com.mycompany.bankify.shared.Transaction;
import com.mycompany.bankify.shared.Loan;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class BankServiceImpl extends UnicastRemoteObject implements BankService {

    public BankServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public String ping() throws RemoteException {
        try (Connection conn = Database.getConnection()) {
            return "Connected Successfully to RMI and Psql (" + conn.getMetaData().getDatabaseProductName() + ")";
        } catch (SQLException e) {
            return "RMI Connected, but DB Error: " + e.getMessage();
        }
    }

    @Override
    public String register(String fullName, String email, int age, double salary, String password) throws RemoteException {
        String sql = "INSERT INTO clients (account_number, full_name, email, age, salary, password) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection()) {
            String accountNumber = generateUniqueAccountNumber(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, accountNumber);
                ps.setString(2, fullName);
                ps.setString(3, email);
                ps.setInt(4, age);
                ps.setDouble(5, salary);
                ps.setString(6, password);
                ps.executeUpdate();
            }
            return accountNumber;
        } catch (SQLException e) {
            throw new RemoteException("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public Client login(String accountNumber, String password) throws RemoteException {
        String sql = "SELECT account_number, full_name, email, age, salary, balance FROM clients WHERE account_number = ? AND password = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Client(
                        rs.getString("account_number"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getDouble("salary"),
                        rs.getDouble("balance"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RemoteException("Login error: " + e.getMessage());
        }
    }

    // ---------- Tour 3 ----------

    @Override
    public Client getClientInfo(String accountNumber) throws RemoteException {
        String sql = "SELECT account_number, full_name, email, age, salary, balance FROM clients WHERE account_number = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RemoteException("Account not found: " + accountNumber);
                }
                return new Client(
                        rs.getString("account_number"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getInt("age"),
                        rs.getDouble("salary"),
                        rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> getStatement(String accountNumber) throws RemoteException {
        String sql = "SELECT type, amount, description, created_at FROM transactions "
                   + "WHERE account_number = ? ORDER BY created_at DESC, id DESC";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getString("type"),
                            rs.getDouble("amount"),
                            rs.getString("description"),
                            rs.getTimestamp("created_at").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public double deposit(String accountNumber, double amount) throws RemoteException {
        return applyOperation(accountNumber, amount, "DEPOSIT");
    }

    @Override
    public double withdraw(String accountNumber, double amount) throws RemoteException {
        return applyOperation(accountNumber, amount, "WITHDRAW");
    }

    // Updates the balance and records the operation in one SQL transaction.
    // For a withdrawal, "balance >= ?" in the UPDATE prevents overdrafts.
    private double applyOperation(String accountNumber, double amount, String type) throws RemoteException {
        if (amount <= 0) {
            throw new RemoteException("The amount must be greater than zero.");
        }
        boolean isWithdraw = type.equals("WITHDRAW");
        String updateSql = isWithdraw
                ? "UPDATE clients SET balance = balance - ? WHERE account_number = ? AND balance >= ?"
                : "UPDATE clients SET balance = balance + ? WHERE account_number = ?";
        String selectSql = "SELECT balance FROM clients WHERE account_number = ?";
        String insertSql = "INSERT INTO transactions (account_number, type, amount, description) VALUES (?, ?, ?, ?)";
        String description = isWithdraw ? "Withdrawal" : "Deposit";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int rows;
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setDouble(1, amount);
                    ps.setString(2, accountNumber);
                    if (isWithdraw) {
                        ps.setDouble(3, amount);
                    }
                    rows = ps.executeUpdate();
                }
                if (rows == 0) {
                    throw new RemoteException(isWithdraw
                            ? "Insufficient funds or unknown account."
                            : "Account not found: " + accountNumber);
                }

                double newBalance;
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setString(1, accountNumber);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        newBalance = rs.getDouble("balance");
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, accountNumber);
                    ps.setString(2, type);
                    ps.setDouble(3, amount);
                    ps.setString(4, description);
                    ps.executeUpdate();
                }

                conn.commit();
                return newBalance;
            } catch (SQLException e) {
                conn.rollback();
                throw new RemoteException("Database error: " + e.getMessage(), e);
            } catch (RemoteException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error: " + e.getMessage(), e);
        }
    }

    // ---------- Tour 4 ----------

    @Override
    public void transfer(String fromAccount, String toAccount, double amount) throws RemoteException {
        if (amount <= 0) {
            throw new RemoteException("The amount must be greater than zero.");
        }
        if (fromAccount.equals(toAccount)) {
            throw new RemoteException("You cannot transfer money to your own account.");
        }

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock both rows in a fixed order to avoid deadlocks
                Map<String, Double> balances = new HashMap<>();
                String lockSql = "SELECT account_number, balance FROM clients "
                               + "WHERE account_number IN (?, ?) ORDER BY account_number FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                    ps.setString(1, fromAccount);
                    ps.setString(2, toAccount);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            balances.put(rs.getString("account_number"), rs.getDouble("balance"));
                        }
                    }
                }

                if (!balances.containsKey(fromAccount)) {
                    throw new RemoteException("Your account was not found.");
                }
                if (!balances.containsKey(toAccount)) {
                    throw new RemoteException("Recipient account not found: " + toAccount);
                }

                double senderBalance = balances.get(fromAccount);
                double receiverBalance = balances.get(toAccount);
                if (senderBalance < amount) {
                    throw new RemoteException("Insufficient funds.");
                }

                updateBalance(conn, fromAccount, senderBalance - amount);
                updateBalance(conn, toAccount, receiverBalance + amount);
                insertTransaction(conn, fromAccount, "TRANSFER_OUT", amount, "Transfer to " + toAccount);
                insertTransaction(conn, toAccount, "TRANSFER_IN", amount, "Transfer from " + fromAccount);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new RemoteException("Transfer failed: " + e.getMessage(), e);
            } catch (RemoteException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RemoteException("Database error: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Double> getExchangeRates() throws RemoteException {
        // Units of each currency for 1 EUR. Update these values before submitting.
        Map<String, Double> rates = new LinkedHashMap<>();
        rates.put("EUR", 1.0);
        rates.put("DZD", 145.0);
        rates.put("USD", 1.08);
        return rates;
    }

    // ---------- Helpers ----------

    private void updateBalance(Connection conn, String accountNumber, double newBalance) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE clients SET balance = ? WHERE account_number = ?")) {
            ps.setDouble(1, newBalance);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
        }
    }

    private void insertTransaction(Connection conn, String accountNumber, String type,
                                   double amount, String description) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO transactions (account_number, type, amount, description) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, accountNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    // Generates a 14-digit number and ensures it doesn't already exist in DB
    private String generateUniqueAccountNumber(Connection conn) throws SQLException {
        String checkSql = "SELECT 1 FROM clients WHERE account_number = ?";
        while (true) {
            long num = ThreadLocalRandom.current().nextLong(10_000_000_000_000L, 100_000_000_000_000L);
            String candidate = String.valueOf(num);
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
            }
        }
    }
    @Override
public Loan requestLoan(String accountNumber, double amount, int durationMonths) throws RemoteException {
    if (amount <= 0 || durationMonths <= 0) {
        throw new RemoteException("Loan amount and duration must be greater than zero.");
    }

    String clientSql = "SELECT age, salary FROM clients WHERE account_number = ?";
    String insertLoanSql = "INSERT INTO loans (account_number, amount, duration_months, monthly_payment, status) "
                         + "VALUES (?, ?, ?, ?, ?) RETURNING id, created_at";
    String creditBalanceSql = "UPDATE clients SET balance = balance + ? WHERE account_number = ?";
    String insertTxSql = "INSERT INTO transactions (account_number, type, amount, description) VALUES (?, 'DEPOSIT', ?, ?)";

    try (Connection conn = Database.getConnection()) {
        conn.setAutoCommit(false);

        try {
            // 1. Fetch client's real age and salary from PostgreSQL
            int age;
            double salary;
            try (PreparedStatement ps = conn.prepareStatement(clientSql)) {
                ps.setString(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new RemoteException("Client account not found.");
                    }
                    age = rs.getInt("age");
                    salary = rs.getDouble("salary");
                }
            }

            // 2. Calculate monthly payment (0% interest)
            double monthlyPayment = Math.round((amount / durationMonths) * 100.0) / 100.0;

            // 3. Evaluate rules: max 30% of salary & age <= 65 at end of loan
            double maxMonthlyAllowed = salary * 0.30;
            double ageAtEndOfLoan = age + (durationMonths / 12.0);
            boolean isApproved = (age >= 18) && (ageAtEndOfLoan <= 65.0) && (monthlyPayment <= maxMonthlyAllowed);
            String status = isApproved ? "APPROVED" : "REJECTED";

            // 4. Record the loan request (whether approved or rejected)
            int loanId;
            java.sql.Timestamp createdAt;
            try (PreparedStatement ps = conn.prepareStatement(insertLoanSql)) {
                ps.setString(1, accountNumber);
                ps.setDouble(2, amount);
                ps.setInt(3, durationMonths);
                ps.setDouble(4, monthlyPayment);
                ps.setString(5, status);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    loanId = rs.getInt("id");
                    createdAt = rs.getTimestamp("created_at");
                }
            }

            // 5. If approved, disburse funds into balance and log transaction
            if (isApproved) {
                try (PreparedStatement psBal = conn.prepareStatement(creditBalanceSql);
                     PreparedStatement psTx = conn.prepareStatement(insertTxSql)) {
                    psBal.setDouble(1, amount);
                    psBal.setString(2, accountNumber);
                    psBal.executeUpdate();

                    psTx.setString(1, accountNumber);
                    psTx.setDouble(2, amount);
                    psTx.setString(3, "Bank credit approved (#" + loanId + ")");
                    psTx.executeUpdate();
                }
            }

            conn.commit();
            return new Loan(loanId, accountNumber, amount, durationMonths, monthlyPayment, status, createdAt);

        } catch (Exception ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    } catch (SQLException e) {
        throw new RemoteException("Loan processing error: " + e.getMessage());
    }
}
@Override
public List<Loan> getLoans(String accountNumber) throws RemoteException {
    String sql = "SELECT id, account_number, amount, duration_months, monthly_payment, status, created_at "
               + "FROM loans WHERE account_number = ? ORDER BY created_at DESC, id DESC";
    List<Loan> list = new ArrayList<>();

    try (Connection conn = Database.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, accountNumber);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Loan(
                    rs.getInt("id"),
                    rs.getString("account_number"),
                    rs.getDouble("amount"),
                    rs.getInt("duration_months"),
                    rs.getDouble("monthly_payment"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at")
                ));
            }
        }
        return list;
    } catch (SQLException e) {
        throw new RemoteException("Failed to fetch loans: " + e.getMessage());
    }
}

}


   