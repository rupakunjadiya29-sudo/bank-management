package com.bank.bankmanagement.service;

import com.bank.bankmanagement.dto.AccountRequest;
import com.bank.bankmanagement.dto.AccountResponse;
import com.bank.bankmanagement.dto.TransactionResponse;
import com.bank.bankmanagement.entity.Account;
import com.bank.bankmanagement.entity.Transaction;
import com.bank.bankmanagement.exception.AccountNotFoundException;
import com.bank.bankmanagement.exception.InsufficientBalanceException;
import com.bank.bankmanagement.repository.AccountRepository;
import com.bank.bankmanagement.repository.TransactionRepository;

import org.hibernate.property.access.internal.PropertyAccessCompositeUserTypeImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // =========================
    // CREATE ACCOUNT
    // =========================

    public AccountResponse createAccount(AccountRequest request) {

        Account account = new Account();

        account.setName(request.getName());
        account.setAccountNumber(request.getAccountNumber());
        account.setBalance(request.getBalance());

        Account savedAccount = accountRepository.save(account);

        return new AccountResponse(
                savedAccount.getId(),
                savedAccount.getName(),
                savedAccount.getAccountNumber(),
                savedAccount.getBalance()
        );
    }

    // =========================
    // GET ALL ACCOUNTS
    // =========================

    public List<AccountResponse> getAllAccounts() {

        List<Account> accounts = accountRepository.findAll();

        return accounts.stream()
                .map(account -> new AccountResponse(
                        account.getId(),
                        account.getName(),
                        account.getAccountNumber(),
                        account.getBalance()
                ))
                .toList();
    }

    // =========================
    // GET ACCOUNT BY ID
    // =========================

    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found"));

        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountNumber(),
                account.getBalance()
        );
    }

    // =========================
    // UPDATE ACCOUNT
    // =========================

    public AccountResponse updateAccount(
            Long id,
            AccountRequest request) {

        Account existingAccount = accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found"));

        existingAccount.setName(request.getName());
        existingAccount.setAccountNumber(request.getAccountNumber());
        existingAccount.setBalance(request.getBalance());

        Account updatedAccount =
                accountRepository.save(existingAccount);

        return new AccountResponse(
                updatedAccount.getId(),
                updatedAccount.getName(),
                updatedAccount.getAccountNumber(),
                updatedAccount.getBalance()
        );
    }

    // =========================
    // DELETE ACCOUNT
    // =========================

    public void deleteAccount(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found"));

        accountRepository.delete(account);
    }

    // =========================
    // DEPOSIT MONEY
    // =========================

    @Transactional
    public AccountResponse depositMoney(
            Long id,
            BigDecimal amount) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found"));

        account.setBalance(
                account.getBalance().add(amount)
        );

        Account updatedAccount =
                accountRepository.save(account);

        Transaction transaction = new Transaction();

        transaction.setAccountId(account.getId());
        transaction.setType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setDescription("Money deposited");
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        return new AccountResponse(
                updatedAccount.getId(),
                updatedAccount.getName(),
                updatedAccount.getAccountNumber(),
                updatedAccount.getBalance()
        );
    }

    // =========================
    // WITHDRAW MONEY
    // =========================

    @Transactional
    public AccountResponse withdrawMoney(
            Long id,
            BigDecimal amount) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new AccountNotFoundException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        account.setBalance(
                account.getBalance().subtract(amount)
        );

        Account updatedAccount =
                accountRepository.save(account);

        Transaction transaction = new Transaction();

        transaction.setAccountId(account.getId());
        transaction.setType("WITHDRAW");
        transaction.setAmount(amount);
        transaction.setDescription("Money withdrawn");
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        return new AccountResponse(
                updatedAccount.getId(),
                updatedAccount.getName(),
                updatedAccount.getAccountNumber(),
                updatedAccount.getBalance()
        );
    }

    // =========================
    // TRANSFER MONEY
    // =========================

    @Transactional
    public void transferMoney(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount) {

        if (fromAccountId.equals(toAccountId)) {
            throw new RuntimeException(
                    "Sender and receiver account cannot be same"
            );
        }

        Account sender = accountRepository.findById(fromAccountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Sender account not found"
                        ));

        Account receiver = accountRepository.findById(toAccountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Receiver account not found"
                        ));

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance"
            );
        }

        sender.setBalance(
                sender.getBalance().subtract(amount)
        );

        receiver.setBalance(
                receiver.getBalance().add(amount)
        );

        accountRepository.save(sender);
        accountRepository.save(receiver);

        // Sender transaction

        Transaction senderTransaction = new Transaction();

        senderTransaction.setAccountId(sender.getId());
        senderTransaction.setType("TRANSFER_OUT");
        senderTransaction.setAmount(amount);
        senderTransaction.setDescription(
                "Money transferred to account "
                        + receiver.getAccountNumber()
        );
        senderTransaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(senderTransaction);

        // Receiver transaction

        Transaction receiverTransaction = new Transaction();

        receiverTransaction.setAccountId(receiver.getId());
        receiverTransaction.setType("TRANSFER_IN");
        receiverTransaction.setAmount(amount);
        receiverTransaction.setDescription(
                "Money received from account "
                        + sender.getAccountNumber()
        );
        receiverTransaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(receiverTransaction);
    }

    // =========================
    // TRANSACTION HISTORY
    // =========================

    public List<TransactionResponse> getTransactionHistory(
            Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found"
                        ));

        return transactionRepository
                .findByAccountIdOrderByCreatedAtDesc(accountId)
                .stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getId(),
                        transaction.getAccountId(),
                        transaction.getType(),
                        transaction.getAmount(),
                        transaction.getDescription(),
                        transaction.getCreatedAt()
                ))
                .toList();
    }
    public List<AccountResponse> searchAccounts(String name) {

        List<Account> accounts =
                accountRepository.findByNameContainingIgnoreCase(name);

        return accounts.stream()
                .map(account -> new AccountResponse(
                        account.getId(),
                        account.getName(),
                        account.getAccountNumber(),
                        account.getBalance()
                ))
                .toList();
    }

    public Page<AccountResponse> getAccountsWithPagination(
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Account> accounts =
                accountRepository.findAll(pageable);

        return accounts.map(account -> new AccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountNumber(),
                account.getBalance()
        ));
    }
    public Page<AccountResponse> getAccountsWithPagination(
            int page,
            int size,
            String sortBy) {

        Sort sort = Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Account> accounts =
                accountRepository.findAll(pageable);

        return accounts.map(account -> new AccountResponse(
                account.getId(),
                account.getName(),
                account.getAccountNumber(),
                account.getBalance()
        ));
    }

}