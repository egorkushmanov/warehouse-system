package com.warehouse.system.service;

import com.warehouse.system.dto.common.PageResponse;
import com.warehouse.system.dto.user.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse getById(Long id);
    PageResponse<UserResponse> getAll(Pageable pageable);
    void updateRole(Long id, String roleName);
}
