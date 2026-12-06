/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bankify.shared;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 *
 * @author aness
 */
public class Loan implements Serializable{
    private static final long serialVersionUID=1L;
    
    private int id;
    private String accountNumber;
    private double amount;
    private int durationMonths;
    private double monthlyPayment;
    private String status;
    private Timestamp createdAt;
    
    public Loan(int id, String accountNumber,double amount,int durationMonths,double monthlyPayment,String status,Timestamp createdAt){
        this.id=id;
        this.accountNumber=accountNumber;
        this.amount=amount;
        this.durationMonths=durationMonths;
        this.monthlyPayment=monthlyPayment;
        this.status=status;
        this.createdAt=createdAt;
    }
    
    public int getId(){return id;}
    public String getAccountNumber(){return accountNumber;}
    public double getAmount(){return amount;}
    public int getDurationMonths(){return durationMonths;}
    public double getMonthlyPayment(){return monthlyPayment;}
    public String getStatus(){return status;}
    public Timestamp getCreatedAt(){return createdAt;}
    
    
}
