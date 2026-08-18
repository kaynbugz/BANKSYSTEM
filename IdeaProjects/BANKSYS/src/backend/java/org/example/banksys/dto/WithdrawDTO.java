package org.example.banksys.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class WithdrawDTO {

    @NotNull(message = "Account number is required.")
    private Long accountNumber;

    @NotNull(message = "Withdrawal amount is required.")
    @DecimalMin(value = "0.01", message = "Withdrawal amount must be greater than zero.")
    private BigDecimal amount;

    public WithdrawDTO() {
    }

    public WithdrawDTO(Long accountNumber, BigDecimal amount) {
        this.accountNumber = accountNumber;
        this.amount = amount;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
