package com.example.banking.service;

import com.example.banking.dto.AuthRequest;
import com.example.banking.dto.AuthResponse;
import com.example.banking.dto.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
}
