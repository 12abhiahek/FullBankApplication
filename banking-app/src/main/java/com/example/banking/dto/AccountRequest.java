package com.example.banking.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountRequest {
    private String accountType;
    private BigDecimal initialDeposit;
}
