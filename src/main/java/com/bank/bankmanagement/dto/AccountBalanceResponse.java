package com.bank.bankmanagement.dto;

import java.math.BigDecimal;

public class AccountBalanceResponse {

    private Long accountId;
    private BigDecimal balance;

    public AccountBalanceResponse(Long accountId, BigDecimal balance) {
        this.accountId = accountId;
        this.balance = balance;
    }

//    public Long getAccountId() {
//        return accountId;
//    }

    public Long getAccountId(){
        return accountId;
    }


    public BigDecimal getBalance(){
        return  balance;
    }
}