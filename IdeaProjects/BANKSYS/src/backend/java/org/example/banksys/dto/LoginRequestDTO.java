package org.example.banksys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LoginRequestDTO {

    @NotNull(message = "Account number is required.")
    private Long accountNumber;

    @NotBlank(message = "Password is required.")
    private String password;

    public LoginRequestDTO() {
    }

    public LoginRequestDTO(Long accountNumber, String password) {
        this.accountNumber = accountNumber;
        this.password = password;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
