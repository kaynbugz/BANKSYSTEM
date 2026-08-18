package org.example.banksys.repository;

import org.example.banksys.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountNumberOrderByCreatedAtAsc(Long accountNumber);
    List<Transaction> findByAccountNumberOrderByIdAsc(Long accountNumber);
}
