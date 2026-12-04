/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bankify.shared;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 *
 * @author aness
 */
public interface BankService extends Remote {
    // to check if swing -> rmi -> interface works
    String ping() throws RemoteException;
    //returns the 14 digits generated number
    String register(String fullName,String email,int age,double salary,String password) throws RemoteException;
    //sign in validation
    Client login(String accountNumber,String password) throws RemoteException;
    
}
