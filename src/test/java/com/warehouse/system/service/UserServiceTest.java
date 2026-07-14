package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.user.UserResponse;
import com.warehouse.system.entity.Role;
import com.warehouse.system.entity.User;
import com.warehouse.system.exception.BadRequestException;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.RoleRepository;
import com.warehouse.system.repository.UserRepository;
import com.warehouse.system.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;

    @InjectMocks private UserServiceImpl userService;

    @Test
    void getById_ReturnsUser() {
        Role role = Role.builder().id(1L).name("USER").build();
        User user = User.builder().id(1L).email("user@shop.com").fullName("Test User").role(role).enabled(true).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(1L);

        assertThat(response.email()).isEqualTo("user@shop.com");
        assertThat(response.role()).isEqualTo("USER");
    }

    @Test
    void getById_ThrowsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAll_ReturnsPagedUsers() {
        Role role = Role.builder().id(1L).name("USER").build();
        User user = User.builder().id(1L).email("user@shop.com").fullName("Test").role(role).enabled(true).build();
        Pageable pageable = PageRequest.of(0, 20);
        Page<User> page = new PageImpl<>(List.of(user));
        when(userRepository.findAll(pageable)).thenReturn(page);

        PageResponse<UserResponse> result = userService.getAll(pageable);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).email()).isEqualTo("user@shop.com");
    }

    @Test
    void updateRole_Success() {
        Role userRole = Role.builder().id(1L).name("USER").build();
        Role adminRole = Role.builder().id(2L).name("ADMIN").build();
        User user = User.builder().id(1L).email("user@shop.com").role(userRole).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));

        userService.updateRole(1L, "ADMIN");

        assertThat(user.getRole().getName()).isEqualTo("ADMIN");
        verify(userRepository).save(user);
    }

    @Test
    void updateRole_InvalidRole_ThrowsBadRequest() {
        User user = User.builder().id(1L).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateRole(1L, "INVALID"))
                .isInstanceOf(BadRequestException.class);
    }
}
