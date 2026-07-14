package com.warehouse.system.service;

import com.warehouse.system.dto.auth.AuthResponse;
import com.warehouse.system.dto.auth.LoginRequest;
import com.warehouse.system.dto.auth.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
