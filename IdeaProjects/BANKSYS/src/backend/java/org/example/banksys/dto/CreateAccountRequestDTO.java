package org.example.banksys.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateAccountRequestDTO {

    @NotNull(message = "Account number is required.")
    private Long accountNumber;

    @NotBlank(message = "Account holder name must not be empty.")
    private String accountHolderName;

    @NotBlank(message = "Password is required.")
    private String password;

    @NotNull(message = "Initial deposit is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Initial deposit must be zero or greater.")
    private BigDecimal initialDeposit;

    public CreateAccountRequestDTO() {
    }

    public CreateAccountRequestDTO(Long accountNumber, String accountHolderName, String password, BigDecimal initialDeposit) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.password = password;
        this.initialDeposit = initialDeposit;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public BigDecimal getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(BigDecimal initialDeposit) {
        this.initialDeposit = initialDeposit;
    }
}
