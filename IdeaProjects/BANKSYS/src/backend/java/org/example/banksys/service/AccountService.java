package org.example.banksys.service;

import org.example.banksys.dto.CreateAccountRequestDTO;
import org.example.banksys.dto.LoginRequestDTO;
import org.example.banksys.entity.Account;
import org.example.banksys.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AccountService(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Transactional
    public Account createAccount(CreateAccountRequestDTO request) {

        if (request.getAccountNumber() == null) {
            throw new IllegalArgumentException("Account number is required.");
        }

        if (accountRepository.existsById(request.getAccountNumber())) {
            throw new IllegalArgumentException("Account number " + request.getAccountNumber() + " already exists. Please choose a unique account number.");
        }

        if (request.getAccountHolderName() == null || request.getAccountHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name must not be empty.");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (request.getInitialDeposit() == null) {
            throw new IllegalArgumentException("Initial deposit is required.");
        }

        if (request.getInitialDeposit().signum() < 0) {
            throw new IllegalArgumentException("Initial deposit must be zero or greater.");
        }

        Account account = new Account();
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName().trim());
        account.setPassword(request.getPassword().trim());
        account.setInitialDeposit(request.getInitialDeposit());
        account.setCreatedAt(LocalDateTime.now());

        Account savedAccount = accountRepository.save(account);

        transactionService.recordInitialDeposit(savedAccount);

        return savedAccount;
    }

    @Transactional(readOnly = true)
    public Account authenticate(LoginRequestDTO request) {
        if (request.getAccountNumber() == null) {
            throw new IllegalArgumentException("Account number is required.");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        Account account = accountRepository.findById(request.getAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Account number not found."));

        if (!account.getPassword().equals(request.getPassword().trim())) {
            throw new IllegalArgumentException("Invalid password. Please try again.");
        }

        return account;
    }

    @Transactional(readOnly = true)
    public Account getAccount(Long accountNumber) {
        if (accountNumber == null) {
            throw new IllegalArgumentException("Account number is required.");
        }

        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account number " + accountNumber + " not found."));
    }

    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
}
