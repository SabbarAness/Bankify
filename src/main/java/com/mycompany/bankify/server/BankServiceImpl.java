package com.mycompany.bankify.server;

import com.mycompany.bankify.shared.BankService;
import com.mycompany.bankify.shared.Client;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
                        rs.getDouble("balance")
                    );
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RemoteException("Login error: " + e.getMessage());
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
}