package com.mycompany.bankify.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface BankService extends Remote {

    String ping() throws RemoteException;

    String register(String fullName, String email, int age, double salary, String password) throws RemoteException;

    Client login(String accountNumber, String password) throws RemoteException;

    // Tour 3
    Client getClientInfo(String accountNumber) throws RemoteException;

    List<Transaction> getStatement(String accountNumber) throws RemoteException;

    double deposit(String accountNumber, double amount) throws RemoteException;

    double withdraw(String accountNumber, double amount) throws RemoteException;

    // Tour 4
    void transfer(String fromAccount, String toAccount, double amount) throws RemoteException;

    Map<String, Double> getExchangeRates() throws RemoteException;
    
    Loan requestLoan(String accountNumber,double amount,int durationMonths) throws RemoteException;
    List<Loan> getLoans(String accountNumber) throws RemoteException;
}
