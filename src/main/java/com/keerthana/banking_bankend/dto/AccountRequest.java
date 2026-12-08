package com.keerthana.banking_bankend.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
public class AccountRequest {

    @NotBlank(message="Acccount Holder Name is required")
    private String accountHolderName;

    @NotBlank(message="Account number is required")
    private String accountNumber;

    @NotNull(message="Balance is required")
    @DecimalMin(value="0.00", message="Balance cannot be negative")
    private BigDecimal balance;

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
