package com.victorgabdev.product_api.service;

import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.ProductDTO;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.exception.ProductAlreadyExistsException;
import com.victorgabdev.product_api.exception.ProductNotFoundException;
import com.victorgabdev.product_api.model.Product;
import com.victorgabdev.product_api.repository.CategoryRepository;
import com.victorgabdev.product_api.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    public static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> getAll(int page, int size) {
        Pageable pageable = pageable(page, size);
        return toPageResponse(productRepository.findAll(pageable), pageable);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDTO> getProductByCategoryId(Long categoryId, int page, int size) {
        requireCategory(categoryId);
        Pageable pageable = pageable(page, size);
        return toPageResponse(productRepository.getProductByCategory(categoryId, pageable), pageable);
    }

    @Transactional(readOnly = true)
    public ProductDTO findByProductIdentifier(String productIdentifier) {
        return productRepository.findByProductIdentifier(productIdentifier)
                .map(ProductDTO::convert)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
    }

    @Transactional
    public ProductDTO save(ProductDTO dto) {
        productRepository.findByProductIdentifier(dto.getProductIdentifier()).ifPresent(p -> {
            throw new ProductAlreadyExistsException(dto.getProductIdentifier());
        });
        requireCategory(dto.getCategoryId());
        Product product = Product.convert(dto);
        product.setId(null);
        return ProductDTO.convert(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    private void requireCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }
    }

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by("id"));
    }

    private PageResponse<ProductDTO> toPageResponse(Page<Product> result, Pageable pageable) {
        return new PageResponse<>(
                result.getContent().stream().map(ProductDTO::convert).toList(),
                pageable.getPageNumber(),
                pageable.getPageSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }
}
