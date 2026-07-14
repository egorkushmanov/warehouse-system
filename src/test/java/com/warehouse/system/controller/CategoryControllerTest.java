package com.warehouse.system.controller;

import com.warehouse.system.dto.category.CategoryRequest;
import com.warehouse.system.dto.category.CategoryResponse;
import com.warehouse.system.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock private CategoryService categoryService;
    @InjectMocks private CategoryController categoryController;

    @Test
    void getAll() {
        when(categoryService.getAll()).thenReturn(List.of());
        var response = categoryController.getAll();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getById() {
        when(categoryService.getById(1L)).thenReturn(CategoryResponse.builder().id(1L).name("Test").build());
        var response = categoryController.getById(1L);
        assertThat(response.getBody().name()).isEqualTo("Test");
    }

    @Test
    void create() {
        CategoryRequest request = new CategoryRequest("New", "desc");
        CategoryResponse resp = CategoryResponse.builder().id(1L).name("New").build();
        when(categoryService.create(request)).thenReturn(resp);
        var response = categoryController.create(request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void update() {
        CategoryRequest request = new CategoryRequest("Updated", "desc");
        CategoryResponse resp = CategoryResponse.builder().id(1L).name("Updated").build();
        when(categoryService.update(1L, request)).thenReturn(resp);
        var response = categoryController.update(1L, request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void delete() {
        var response = categoryController.delete(1L);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
