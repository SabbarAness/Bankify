/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bankify.server;

import com.mycompany.bankify.shared.BankService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 *
 * @author aness
 */
public class ServerMain {
    public static void main(String[] args){
        try{
            BankService service = new BankServiceImpl();
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("BankService", service);
            System.out.println("Bankify RMI Server is running on port 1099");
            
        }catch(Exception e){
            System.err.println("Server failed to start: "+e.getMessage());
            e.printStackTrace();
        }
    }
    
}
