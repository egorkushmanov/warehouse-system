package com.warehouse.system.controller;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.user.UpdateRoleRequest;
import com.warehouse.system.dto.user.UserResponse;
import com.warehouse.system.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;
    @InjectMocks private UserController userController;

    @Test
    void getAll() {
        when(userService.getAll(any(Pageable.class)))
                .thenReturn(PageResponse.<UserResponse>builder()
                        .content(List.of()).page(0).size(20).totalElements(0).totalPages(0).last(true).build());
        var response = userController.getAll(Pageable.unpaged());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getById() {
        when(userService.getById(1L)).thenReturn(UserResponse.builder().id(1L).email("user@shop.com").build());
        var response = userController.getById(1L);
        assertThat(response.getBody().email()).isEqualTo("user@shop.com");
    }

    @Test
    void updateRole() {
        var response = userController.updateRole(1L, new UpdateRoleRequest("ADMIN"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(userService).updateRole(1L, "ADMIN");
    }
}
