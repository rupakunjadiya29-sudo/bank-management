package com.bank.bankmanagement.dto;

import java.math.BigDecimal;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalAccounts;
    private BigDecimal totalBalance;

    public AdminDashboardResponse(
            long totalUsers,
            long totalAccounts,
            BigDecimal totalBalance) {

        this.totalUsers = totalUsers;
        this.totalAccounts = totalAccounts;
        this.totalBalance = totalBalance;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalAccounts() {
        return totalAccounts;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }
}