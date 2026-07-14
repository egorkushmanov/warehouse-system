package com.warehouse.system.service;

import com.warehouse.system.dto.category.CategoryRequest;
import com.warehouse.system.dto.category.CategoryResponse;
import com.warehouse.system.entity.Category;
import com.warehouse.system.exception.NotFoundException;
import com.warehouse.system.repository.CategoryRepository;
import com.warehouse.system.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceExtendedTest {

    @Mock private CategoryRepository categoryRepository;

    @InjectMocks private CategoryServiceImpl categoryService;

    @Test
    void update_Success() {
        Category category = Category.builder().id(1L).name("Old").description("Old desc").build();
        CategoryRequest request = new CategoryRequest("New", "New desc");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse response = categoryService.update(1L, request);

        assertThat(response.name()).isEqualTo("New");
        assertThat(response.description()).isEqualTo("New desc");
    }

    @Test
    void update_NotFound_ThrowsNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> categoryService.update(99L, new CategoryRequest("X", "Y")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAll_ReturnsList() {
        Category cat1 = Category.builder().id(1L).name("A").build();
        Category cat2 = Category.builder().id(2L).name("B").build();
        when(categoryRepository.findAll()).thenReturn(List.of(cat1, cat2));

        List<CategoryResponse> result = categoryService.getAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void getById_NotFound_ThrowsNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> categoryService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_Success() {
        Category category = Category.builder().id(1L).name("Test").build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        categoryService.delete(1L);
        verify(categoryRepository).delete(category);
    }
}
