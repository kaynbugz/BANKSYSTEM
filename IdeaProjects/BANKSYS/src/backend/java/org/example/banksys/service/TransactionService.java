package org.example.banksys.service;

import org.example.banksys.dto.DepositDTO;
import org.example.banksys.dto.TransferDTO;
import org.example.banksys.dto.WithdrawDTO;
import org.example.banksys.entity.Account;
import org.example.banksys.entity.Transaction;
import org.example.banksys.repository.AccountRepository;
import org.example.banksys.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    private synchronized String generateReference() {
        long count = transactionRepository.count();
        return String.format("TXN-%03d", count + 1);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByAccount(Long accountNumber) {
        if (accountNumber == null) {
            throw new IllegalArgumentException("Account number is required.");
        }

        if (!accountRepository.existsById(accountNumber)) {
            throw new IllegalArgumentException("Account number " + accountNumber + " does not exist.");
        }

        return transactionRepository.findByAccountNumberOrderByCreatedAtAsc(accountNumber);
    }

    @Transactional
    public Transaction deposit(DepositDTO dto) {
        if (dto.getAccountNumber() == null) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }

        Account account = accountRepository.findById(dto.getAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Account number " + dto.getAccountNumber() + " not found."));

        BigDecimal currentBalance = account.getInitialDeposit() != null ? account.getInitialDeposit() : BigDecimal.ZERO;
        BigDecimal newBalance = currentBalance.add(dto.getAmount());

        // Update account balance
        account.setInitialDeposit(newBalance);
        accountRepository.save(account);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(generateReference());
        transaction.setAccountNumber(account.getAccountNumber());
        transaction.setTransactionType("DEPOSIT");
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(newBalance);
        transaction.setReferenceAccount(null);
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction withdraw(WithdrawDTO dto) {
        if (dto.getAccountNumber() == null) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }

        Account account = accountRepository.findById(dto.getAccountNumber())
                .orElseThrow(() -> new IllegalArgumentException("Account number " + dto.getAccountNumber() + " not found."));

        BigDecimal currentBalance = account.getInitialDeposit() != null ? account.getInitialDeposit() : BigDecimal.ZERO;

        if (dto.getAmount().compareTo(currentBalance) > 0) {
            throw new IllegalArgumentException("Withdrawal amount must not exceed the current balance.");
        }

        BigDecimal newBalance = currentBalance.subtract(dto.getAmount());

        // Update account balance
        account.setInitialDeposit(newBalance);
        accountRepository.save(account);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(generateReference());
        transaction.setAccountNumber(account.getAccountNumber());
        transaction.setTransactionType("WITHDRAW");
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(newBalance);
        transaction.setReferenceAccount(null);
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction transfer(TransferDTO dto) {
        if (dto.getFromAccount() == null || dto.getToAccount() == null) {
            throw new IllegalArgumentException("Both source and destination account numbers are required.");
        }
        if (dto.getFromAccount().equals(dto.getToAccount())) {
            throw new IllegalArgumentException("Source and destination accounts must be different.");
        }
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }

        Account fromAccount = accountRepository.findById(dto.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source account " + dto.getFromAccount() + " not found."));

        Account toAccount = accountRepository.findById(dto.getToAccount())
                .orElseThrow(() -> new IllegalArgumentException("Destination account " + dto.getToAccount() + " not found."));

        BigDecimal fromBalance = fromAccount.getInitialDeposit() != null ? fromAccount.getInitialDeposit() : BigDecimal.ZERO;

        if (dto.getAmount().compareTo(fromBalance) > 0) {
            throw new IllegalArgumentException("Source account must have sufficient balance.");
        }

        BigDecimal toBalance = toAccount.getInitialDeposit() != null ? toAccount.getInitialDeposit() : BigDecimal.ZERO;

        BigDecimal fromNewBalance = fromBalance.subtract(dto.getAmount());
        BigDecimal toNewBalance = toBalance.add(dto.getAmount());

        fromAccount.setInitialDeposit(fromNewBalance);
        toAccount.setInitialDeposit(toNewBalance);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        String reference = generateReference();

        // Record transaction for source account
        Transaction sourceTxn = new Transaction();
        sourceTxn.setTransactionReference(reference);
        sourceTxn.setAccountNumber(fromAccount.getAccountNumber());
        sourceTxn.setTransactionType("TRANSFER");
        sourceTxn.setAmount(dto.getAmount());
        sourceTxn.setBalance(fromNewBalance);
        sourceTxn.setReferenceAccount(String.valueOf(toAccount.getAccountNumber()));
        sourceTxn.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(sourceTxn);

        // Record transaction for destination account
        Transaction destTxn = new Transaction();
        destTxn.setTransactionReference(reference);
        destTxn.setAccountNumber(toAccount.getAccountNumber());
        destTxn.setTransactionType("TRANSFER");
        destTxn.setAmount(dto.getAmount());
        destTxn.setBalance(toNewBalance);
        destTxn.setReferenceAccount(String.valueOf(fromAccount.getAccountNumber()));
        destTxn.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(destTxn);

        return sourceTxn;
    }

    @Transactional
    public void recordInitialDeposit(Account account) {
        if (account.getInitialDeposit() != null && account.getInitialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            Transaction initialTxn = new Transaction();
            initialTxn.setTransactionReference(generateReference());
            initialTxn.setAccountNumber(account.getAccountNumber());
            initialTxn.setTransactionType("DEPOSIT");
            initialTxn.setAmount(account.getInitialDeposit());
            initialTxn.setBalance(account.getInitialDeposit());
            initialTxn.setReferenceAccount(null);
            initialTxn.setCreatedAt(LocalDateTime.now());
            transactionRepository.save(initialTxn);
        }
    }
}
