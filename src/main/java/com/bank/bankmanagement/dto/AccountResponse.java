package com.bank.bankmanagement.dto;

import java.math.BigDecimal;

public class AccountResponse {

    private Long id;
    private String name;
    private String accountNumber;
    private BigDecimal balance;

    public AccountResponse() {
    }

    public AccountResponse(Long id, String name, String accountNumber, BigDecimal balance) {
        this.id = id;
        this.name = name;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}