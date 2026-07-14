package com.warehouse.system.controller;

import com.warehouse.system.dto.auth.AuthResponse;
import com.warehouse.system.dto.auth.LoginRequest;
import com.warehouse.system.dto.auth.RegisterRequest;
import com.warehouse.system.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock private AuthService authService;
    @InjectMocks private AuthController authController;

    @Test
    void register_Returns201() {
        RegisterRequest request = new RegisterRequest("new@shop.com", "password123", "New User");
        AuthResponse response = AuthResponse.builder().token("jwt").email("new@shop.com").role("USER").build();
        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        var result = authController.register(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody().email()).isEqualTo("new@shop.com");
    }

    @Test
    void login_Returns200() {
        LoginRequest request = new LoginRequest("user@shop.com", "password");
        AuthResponse response = AuthResponse.builder().token("jwt").email("user@shop.com").role("USER").build();
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        var result = authController.login(request);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody().token()).isEqualTo("jwt");
    }
}
