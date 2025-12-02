package com.example.banking.service;

import com.example.banking.dto.DepositWithdrawRequest;
import com.example.banking.dto.TransactionResponse;
import com.example.banking.dto.TransferRequest;

import java.util.List;

public interface TransactionService {
    TransactionResponse deposit(DepositWithdrawRequest request, String userEmail);
    TransactionResponse withdraw(DepositWithdrawRequest request, String userEmail);
    void transfer(TransferRequest request, String userEmail);
    List<TransactionResponse> getTransactionsForAccount(Long accountId, String userEmail);
}
