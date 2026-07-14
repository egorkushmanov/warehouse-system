package com.warehouse.system.service;

import com.warehouse.system.dto.auth.LoginRequest;
import com.warehouse.system.dto.auth.RegisterRequest;
import com.warehouse.system.entity.Role;
import com.warehouse.system.entity.User;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.RoleRepository;
import com.warehouse.system.repository.UserRepository;
import com.warehouse.system.security.JwtTokenProvider;
import com.warehouse.system.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceLoginTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks private AuthServiceImpl authService;

    @Test
    void registersNewUserSuccessfully() {
        RegisterRequest request = new RegisterRequest("new@shop.com", "password123", "New User");
        Role userRole = Role.builder().id(3L).name("USER").build();

        when(userRepository.existsByEmail("new@shop.com")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtTokenProvider.generateToken("new@shop.com", "USER")).thenReturn("fake-jwt-token");

        var response = authService.register(request);

        assertThat(response.token()).isEqualTo("fake-jwt-token");
        assertThat(response.role()).isEqualTo("USER");
    }

    @Test
    void throwsWhenEmailAlreadyRegistered() {
        RegisterRequest request = new RegisterRequest("existing@shop.com", "password123", "Existing User");
        when(userRepository.existsByEmail("existing@shop.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        LoginRequest request = new LoginRequest("user@shop.com", "password123");
        Role role = Role.builder().id(3L).name("USER").build();
        User user = User.builder().id(1L).email("user@shop.com").role(role).build();

        when(userRepository.findByEmail("user@shop.com")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateToken("user@shop.com", "USER")).thenReturn("fake-jwt-token");

        var response = authService.login(request);

        assertThat(response.token()).isEqualTo("fake-jwt-token");
    }

    @Test
    void loginWithInvalidCredentials_ThrowsBadCredentials() {
        LoginRequest request = new LoginRequest("user@shop.com", "wrong-password");
        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager)
                .authenticate(any());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void register_MissingDefaultRole_ThrowsNotFound() {
        RegisterRequest request = new RegisterRequest("new@shop.com", "password123", "New User");
        when(userRepository.existsByEmail("new@shop.com")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(NotFoundException.class);
    }
}
