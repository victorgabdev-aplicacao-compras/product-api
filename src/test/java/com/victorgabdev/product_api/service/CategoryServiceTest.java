package com.victorgabdev.product_api.service;

import com.victorgabdev.product_api.dto.CategoryDTO;
import com.victorgabdev.product_api.dto.CategoryPatchDTO;
import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.exception.CategoryInUseException;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.model.Category;
import com.victorgabdev.product_api.repository.CategoryRepository;
import com.victorgabdev.product_api.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService service;

    private Category category() {
        Category category = new Category();
        category.setId(1L);
        category.setNome("Eletrônico");
        return category;
    }

    @Test
    void getAllReturnsPageAndNormalizesParams() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id"));
        when(categoryRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(category()), pageable, 1));

        PageResponse<CategoryDTO> response = service.getAll(-1, 0);

        assertEquals("Eletrônico", response.content().get(0).getNome());
        assertEquals(0, response.page());
        assertEquals(10, response.size());
        assertEquals(1, response.totalElements());
    }

    @Test
    void findByIdReturnsCategory() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));

        assertEquals("Eletrônico", service.findById(1L).getNome());
    }

    @Test
    void findByIdNotFoundThrows() {
        assertThrows(CategoryNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void saveIgnoresClientId() {
        when(categoryRepository.save(any(Category.class))).thenReturn(category());

        CategoryDTO saved = service.save(CategoryDTO.convert(category()));

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals(1L, saved.getId());
    }

    @Test
    void deleteRemovesUnusedCategory() {
        when(categoryRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(categoryRepository).deleteById(1L);
    }

    @Test
    void deleteUnknownCategoryThrows() {
        assertThrows(CategoryNotFoundException.class, () -> service.delete(99L));
        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void deleteCategoryWithProductsThrows() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(productRepository.existsByCategoryId(1L)).thenReturn(true);

        assertThrows(CategoryInUseException.class, () -> service.delete(1L));
        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void updateChangesName() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));
        when(categoryRepository.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));
        CategoryDTO dto = new CategoryDTO();
        dto.setNome("Livros");

        CategoryDTO updated = service.update(1L, dto);

        assertEquals(1L, updated.getId());
        assertEquals("Livros", updated.getNome());
    }

    @Test
    void patchWithoutFieldsKeepsName() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category()));
        when(categoryRepository.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));

        assertEquals("Eletrônico", service.patch(1L, new CategoryPatchDTO()).getNome());
    }

    @Test
    void updateAndPatchUnknownCategoryThrow() {
        assertThrows(CategoryNotFoundException.class, () -> service.update(99L, new CategoryDTO()));
        assertThrows(CategoryNotFoundException.class, () -> service.patch(99L, new CategoryPatchDTO()));
        verify(categoryRepository, never()).save(any());
    }
}
