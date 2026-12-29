package com.victorgabdev.product_api.service;

import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.ProductDTO;
import com.victorgabdev.product_api.dto.ProductPatchDTO;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.exception.ProductAlreadyExistsException;
import com.victorgabdev.product_api.exception.ProductNotFoundException;
import com.victorgabdev.product_api.model.Product;
import com.victorgabdev.product_api.repository.CategoryRepository;
import com.victorgabdev.product_api.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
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
        ProductDTO product = productRepository.findByProductIdentifier(productIdentifier)
                .map(ProductDTO::convert)
                .orElseThrow(() -> new ProductNotFoundException(productIdentifier));
        log.debug("Produto encontrado pelo código identificador");
        return product;
    }

    @Transactional
    public ProductDTO save(ProductDTO dto) {
        productRepository.findByProductIdentifier(dto.getProductIdentifier()).ifPresent(p -> {
            throw new ProductAlreadyExistsException(dto.getProductIdentifier());
        });
        requireCategory(dto.getCategoryId());
        Product product = Product.convert(dto);
        product.setId(null);
        Product saved = productRepository.save(product);
        log.info("Produto cadastrado: id={}, categoryId={}", saved.getId(), dto.getCategoryId());
        return ProductDTO.convert(saved);
    }

    @Transactional
    public ProductDTO update(Long id, ProductDTO dto) {
        Product product = getOrThrow(id);
        requireUnusedIdentifier(dto.getProductIdentifier(), id);
        product.setProductIdentifier(dto.getProductIdentifier());
        product.setNome(dto.getNome());
        product.setPreco(dto.getPreco());
        product.setDescricao(dto.getDescricao());
        changeCategory(product, dto.getCategoryId());
        Product saved = productRepository.save(product);
        log.info("Produto atualizado: id={}", id);
        return ProductDTO.convert(saved);
    }

    /** Atualização parcial: altera apenas os campos informados (não nulos). */
    @Transactional
    public ProductDTO patch(Long id, ProductPatchDTO dto) {
        Product product = getOrThrow(id);
        if (dto.getProductIdentifier() != null) {
            requireUnusedIdentifier(dto.getProductIdentifier(), id);
            product.setProductIdentifier(dto.getProductIdentifier());
        }
        if (dto.getNome() != null) {
            product.setNome(dto.getNome());
        }
        if (dto.getPreco() != null) {
            product.setPreco(dto.getPreco());
        }
        if (dto.getDescricao() != null) {
            product.setDescricao(dto.getDescricao());
        }
        if (dto.getCategoryId() != null) {
            changeCategory(product, dto.getCategoryId());
        }
        Product saved = productRepository.save(product);
        log.info("Produto atualizado parcialmente: id={}", id);
        return ProductDTO.convert(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
        log.info("Produto excluído: id={}", id);
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    /** O código identificador só pode pertencer ao próprio produto. */
    private void requireUnusedIdentifier(String productIdentifier, Long id) {
        productRepository.findByProductIdentifier(productIdentifier).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ProductAlreadyExistsException(productIdentifier);
            }
        });
    }

    private void changeCategory(Product product, Long categoryId) {
        requireCategory(categoryId);
        product.setCategory(categoryRepository.getReferenceById(categoryId));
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
        log.debug("Página de produtos: page={}, size={}, itens={}, total={}", pageable.getPageNumber(),
                pageable.getPageSize(), result.getNumberOfElements(), result.getTotalElements());
        return new PageResponse<>(
                result.getContent().stream().map(ProductDTO::convert).toList(),
                pageable.getPageNumber(),
                pageable.getPageSize(),
                result.getTotalElements(),
                result.getTotalPages());
    }
}
