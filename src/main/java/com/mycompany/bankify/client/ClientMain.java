package com.mycompany.bankify.client;

import com.mycompany.bankify.shared.BankService;
import com.mycompany.bankify.shared.Client;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class ClientMain extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);
    private BankService bankService;
    private Client currentClient;

    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private JPanel dashboardScreen;

    public ClientMain() {
        setTitle("Bankify - E-Banking");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectToServer();

        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);

        mainContainer.add(loginPanel, "LOGIN");
        mainContainer.add(registerPanel, "REGISTER");

        add(mainContainer);
        showScreen("LOGIN");
    }

    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            bankService = (BankService) registry.lookup("BankService");
            bankService.ping();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Could not connect to Bankify Server (make sure ServerMain is running):\n" + e.getMessage(),
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public BankService getBankService() {
        return bankService;
    }

    public void showScreen(String name) {
        cardLayout.show(mainContainer, name);
    }

    public void goToLoginWithAccount(String accNum) {
        loginPanel.prefillAccountNumber(accNum);
        showScreen("LOGIN");
    }

    public void onLoginSuccess(Client client) {
        this.currentClient = client;
        if (dashboardScreen != null) {
            mainContainer.remove(dashboardScreen);
        }
        dashboardScreen = buildDashboardScreen(client.getAccountNumber());
        mainContainer.add(dashboardScreen, "DASHBOARD");
        mainContainer.revalidate();
        showScreen("DASHBOARD");
    }

    private JPanel buildDashboardScreen(String accountNumber) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(new DashboardPanel(bankService, accountNumber), BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            currentClient = null;
            showScreen("LOGIN");
        });
        wrapper.add(logoutBtn, BorderLayout.SOUTH);
        return wrapper;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientMain().setVisible(true));
    }
}

