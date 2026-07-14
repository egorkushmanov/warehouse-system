package com.warehouse.system.service.impl;

import com.warehouse.system.dto.auth.AuthResponse;
import com.warehouse.system.dto.auth.LoginRequest;
import com.warehouse.system.dto.auth.RegisterRequest;
import com.warehouse.system.entity.Role;
import com.warehouse.system.entity.User;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.RoleRepository;
import com.warehouse.system.repository.UserRepository;
import com.warehouse.system.security.JwtTokenProvider;
import com.warehouse.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE = "USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email is already registered: " + request.email());
        }

        Role role = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new NotFoundException("Default role not found, check DB seed data"));

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .role(role)
                .enabled(true)
                .build();

        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getEmail(), role.getName());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(role.getName())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new NotFoundException("User not found: " + request.email()));

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().getName());
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().getName())
                .build();
    }
}
