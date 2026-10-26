package com.bank.bankmanagement.controller;

import com.bank.bankmanagement.dto.*;
import com.bank.bankmanagement.service.AccountService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // =========================
    // CREATE ACCOUNT
    // =========================

    @PostMapping
    public AccountResponse createAccount(
            @Valid @RequestBody AccountRequest request) {

        return accountService.createAccount(request);
    }


    // =========================
    // GET ALL ACCOUNTS
    // =========================

    @GetMapping
    public List<AccountResponse> getAllAccounts() {

        return accountService.getAllAccounts();
    }


    // =========================
    // GET ACCOUNT BY ID
    // =========================

    @GetMapping("/{id}")
    public AccountResponse getAccountById(
            @PathVariable Long id) {

        return accountService.getAccountById(id);
    }


    // =========================
    // UPDATE ACCOUNT
    // =========================

    @PutMapping("/{id}")
    public AccountResponse updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody AccountRequest request) {

        return accountService.updateAccount(id, request);
    }


    // =========================
    // DELETE ACCOUNT
    // =========================

    @DeleteMapping("/{id}")
    public String deleteAccount(
            @PathVariable Long id) {

        accountService.deleteAccount(id);

        return "Account deleted successfully";
    }


    // =========================
    // DEPOSIT MONEY
    // =========================

    @PostMapping("/{id}/deposit")
    public AccountResponse depositMoney(
            @PathVariable Long id,
            @Valid @RequestBody DepositRequest request) {

        return accountService.depositMoney(
                id,
                request.getAmount()
        );
    }


    // =========================
    // WITHDRAW MONEY
    // =========================

    @PostMapping("/{id}/withdraw")
    public AccountResponse withdrawMoney(
            @PathVariable Long id,
            @Valid @RequestBody WithdrawRequest request) {

        return accountService.withdrawMoney(
                id,
                request.getAmount()
        );
    }


    // =========================
    // TRANSFER MONEY
    // =========================

    @PostMapping("/transfer")
    public String transferMoney(
            @Valid @RequestBody TransferRequest request) {

        accountService.transferMoney(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount()
        );

        return "Money transferred successfully";
    }


    // =========================
    // TRANSACTION HISTORY
    // =========================

    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> getTransactionHistory(
            @PathVariable Long id) {

        return accountService.getTransactionHistory(id);
    }
    @GetMapping("/search")
    public List<AccountResponse> searchAccounts(
            @RequestParam String name) {

        return accountService.searchAccounts(name);
    }
    @GetMapping("/page")
    public Page<AccountResponse> getAccountsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        return accountService.getAccountsWithPagination(
                page,
                size,
                sortBy
        );
    }

    @GetMapping("/my")
    public UserProfileResponse myProfile(Authentication authentication) {

        return new UserProfileResponse(
                authentication.getName(),
                authentication.getAuthorities()
                        .stream()
                        .findFirst()
                        .map(authority -> authority.getAuthority())
                        .orElse("UNKNOWN")
        );
    }
}