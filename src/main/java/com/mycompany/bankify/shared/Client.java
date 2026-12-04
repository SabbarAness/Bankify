/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bankify.shared;
import java.io.Serializable;

public class Client implements Serializable{
    private static final long serialVersionUID = 1L;
    
    private String accountNumber;
    private  String fullName;
    private String email;
    private int age;
    private double salary;
    private double balance;
    
    public Client(String accountNumber,String fullName,String email,int age,double salary,double balance){
        this.accountNumber=accountNumber;
        this.fullName=fullName;
        this.email=email;
        this.age=age;
        this.salary=salary;
        this.balance=balance;
    }
    
    public String getAccountNumber() {return accountNumber;}
    public String getFullName(){return fullName;}
    public String getEmail(){return email;}
    public int getAge(){return age;}
    public double getSalary(){return salary;}
    public double getBalance(){return balance;}
}

/**
 *
 * @author aness
 */

