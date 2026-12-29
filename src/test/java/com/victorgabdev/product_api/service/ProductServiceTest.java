package com.victorgabdev.product_api.service;

import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.ProductDTO;
import com.victorgabdev.product_api.dto.ProductPatchDTO;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.exception.ProductAlreadyExistsException;
import com.victorgabdev.product_api.exception.ProductNotFoundException;
import com.victorgabdev.product_api.model.Category;
import com.victorgabdev.product_api.model.Product;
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

import java.math.BigDecimal;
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
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService service;

    private Product product() {
        Category category = new Category();
        category.setId(1L);

        Product product = new Product();
        product.setId(10L);
        product.setProductIdentifier("TV-001");
        product.setNome("Smart TV");
        product.setPreco(new BigDecimal("2499.90"));
        product.setDescricao("Smart TV 4K");
        product.setCategory(category);
        return product;
    }

    @Test
    void getAllReturnsRequestedPage() {
        Pageable pageable = PageRequest.of(1, 5, Sort.by("id"));
        when(productRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(product()), pageable, 6));

        PageResponse<ProductDTO> response = service.getAll(1, 5);

        assertEquals("TV-001", response.content().get(0).getProductIdentifier());
        assertEquals(1, response.page());
        assertEquals(5, response.size());
        assertEquals(6, response.totalElements());
        assertEquals(2, response.totalPages());
    }

    @Test
    void getAllNormalizesInvalidPageParams() {
        Pageable defaults = PageRequest.of(0, 10, Sort.by("id"));
        Pageable capped = PageRequest.of(0, 100, Sort.by("id"));
        when(productRepository.findAll(defaults)).thenReturn(new PageImpl<>(List.of(), defaults, 0));
        when(productRepository.findAll(capped)).thenReturn(new PageImpl<>(List.of(), capped, 0));

        assertEquals(10, service.getAll(-1, 0).size());
        assertEquals(100, service.getAll(0, 1000).size());
    }

    @Test
    void getProductByCategoryIdReturnsPage() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id"));
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(productRepository.getProductByCategory(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(product()), pageable, 1));

        PageResponse<ProductDTO> response = service.getProductByCategoryId(1L, 0, 10);

        assertEquals(1L, response.content().get(0).getCategoryId());
        assertEquals(1, response.totalElements());
    }

    @Test
    void getProductByCategoryIdWithUnknownCategoryThrows() {
        assertThrows(CategoryNotFoundException.class, () -> service.getProductByCategoryId(99L, 0, 10));
    }

    @Test
    void findByProductIdentifierReturnsProduct() {
        when(productRepository.findByProductIdentifier("TV-001")).thenReturn(Optional.of(product()));

        assertEquals(10L, service.findByProductIdentifier("TV-001").getId());
    }

    @Test
    void findByProductIdentifierNotFoundThrows() {
        assertThrows(ProductNotFoundException.class, () -> service.findByProductIdentifier("X"));
    }

    @Test
    void saveIgnoresClientIdAndReturnsSavedProduct() {
        ProductDTO input = ProductDTO.convert(product());
        input.setId(99L);
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(product());

        ProductDTO saved = service.save(input);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals(10L, saved.getId());
    }

    @Test
    void saveWithDuplicateIdentifierThrows() {
        when(productRepository.findByProductIdentifier("TV-001")).thenReturn(Optional.of(product()));

        assertThrows(ProductAlreadyExistsException.class, () -> service.save(ProductDTO.convert(product())));
        verify(productRepository, never()).save(any());
    }

    @Test
    void saveWithUnknownCategoryThrows() {
        assertThrows(CategoryNotFoundException.class, () -> service.save(ProductDTO.convert(product())));
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteRemovesExistingProduct() {
        when(productRepository.existsById(10L)).thenReturn(true);

        service.delete(10L);

        verify(productRepository).deleteById(10L);
    }

    @Test
    void deleteUnknownProductThrows() {
        assertThrows(ProductNotFoundException.class, () -> service.delete(99L));
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    void updateReplacesAllFields() {
        Category furniture = new Category();
        furniture.setId(2L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
        when(categoryRepository.existsById(2L)).thenReturn(true);
        when(categoryRepository.getReferenceById(2L)).thenReturn(furniture);
        ProductDTO dto = ProductDTO.convert(product());
        dto.setProductIdentifier("MV-001");
        dto.setNome("Mesa");
        dto.setPreco(new BigDecimal("300.00"));
        dto.setDescricao("Mesa de madeira");
        dto.setCategoryId(2L);

        ProductDTO updated = service.update(10L, dto);

        assertEquals(10L, updated.getId());
        assertEquals("MV-001", updated.getProductIdentifier());
        assertEquals("Mesa", updated.getNome());
        assertEquals(new BigDecimal("300.00"), updated.getPreco());
        assertEquals("Mesa de madeira", updated.getDescricao());
        assertEquals(2L, updated.getCategoryId());
    }

    @Test
    void patchChangesOnlyInformedFields() {
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
        ProductPatchDTO dto = new ProductPatchDTO();
        dto.setPreco(new BigDecimal("1999.00"));

        ProductDTO patched = service.patch(10L, dto);

        assertEquals(new BigDecimal("1999.00"), patched.getPreco());
        assertEquals("Smart TV", patched.getNome());
        assertEquals("TV-001", patched.getProductIdentifier());
        assertEquals(1L, patched.getCategoryId());
    }

    @Test
    void patchKeepingOwnIdentifierIsAllowed() {
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        when(productRepository.findByProductIdentifier("TV-001")).thenReturn(Optional.of(product()));
        when(productRepository.save(any(Product.class))).thenAnswer(call -> call.getArgument(0));
        ProductPatchDTO dto = new ProductPatchDTO();
        dto.setProductIdentifier("TV-001");

        assertEquals("TV-001", service.patch(10L, dto).getProductIdentifier());
    }

    @Test
    void updateWithIdentifierOfAnotherProductThrows() {
        Product other = product();
        other.setId(11L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        when(productRepository.findByProductIdentifier("TV-001")).thenReturn(Optional.of(other));

        assertThrows(ProductAlreadyExistsException.class,
                () -> service.update(10L, ProductDTO.convert(product())));
        verify(productRepository, never()).save(any());
    }

    @Test
    void patchWithUnknownCategoryThrows() {
        when(productRepository.findById(10L)).thenReturn(Optional.of(product()));
        ProductPatchDTO dto = new ProductPatchDTO();
        dto.setCategoryId(99L);

        assertThrows(CategoryNotFoundException.class, () -> service.patch(10L, dto));
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateAndPatchUnknownProductThrow() {
        assertThrows(ProductNotFoundException.class, () -> service.update(99L, new ProductDTO()));
        assertThrows(ProductNotFoundException.class, () -> service.patch(99L, new ProductPatchDTO()));
        verify(productRepository, never()).save(any());
    }
}
