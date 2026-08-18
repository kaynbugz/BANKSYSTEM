package org.example.banksys.controller;

import jakarta.validation.Valid;
import org.example.banksys.dto.DepositDTO;
import org.example.banksys.dto.TransferDTO;
import org.example.banksys.dto.WithdrawDTO;
import org.example.banksys.entity.Transaction;
import org.example.banksys.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<?> getAccountTransactions(@PathVariable Long accountNumber) {
        try {
            List<Transaction> transactions = transactionService.getTransactionsByAccount(accountNumber);
            return ResponseEntity.ok(transactions);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<?> getTransactions(@RequestParam(value = "accountNumber", required = false) Long accountNumber) {
        if (accountNumber == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Account number parameter is required.");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        return getAccountTransactions(accountNumber);
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@Valid @RequestBody DepositDTO request) {
        try {
            Transaction txn = transactionService.deposit(request);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Deposit successful.");
            response.put("transactionReference", txn.getTransactionReference());
            response.put("accountNumber", txn.getAccountNumber());
            response.put("amount", txn.getAmount());
            response.put("balance", txn.getBalance());
            response.put("createdAt", txn.getCreatedAt());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@Valid @RequestBody WithdrawDTO request) {
        try {
            Transaction txn = transactionService.withdraw(request);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Withdrawal successful.");
            response.put("transactionReference", txn.getTransactionReference());
            response.put("accountNumber", txn.getAccountNumber());
            response.put("amount", txn.getAmount());
            response.put("balance", txn.getBalance());
            response.put("createdAt", txn.getCreatedAt());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransferDTO request) {
        try {
            Transaction txn = transactionService.transfer(request);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transfer successful.");
            response.put("transactionReference", txn.getTransactionReference());
            response.put("fromAccount", request.getFromAccount());
            response.put("toAccount", request.getToAccount());
            response.put("amount", txn.getAmount());
            response.put("newBalance", txn.getBalance());
            response.put("createdAt", txn.getCreatedAt());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
