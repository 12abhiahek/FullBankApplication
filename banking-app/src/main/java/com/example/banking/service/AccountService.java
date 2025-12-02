package com.example.banking.service;

import com.example.banking.dto.AccountRequest;
import com.example.banking.dto.AccountResponse;

import java.util.List;

public interface AccountService {
    AccountResponse createAccount(AccountRequest request, String userEmail);
    List<AccountResponse> getAccountsForUser(String userEmail);
    AccountResponse getAccountById(Long id, String userEmail);
}
