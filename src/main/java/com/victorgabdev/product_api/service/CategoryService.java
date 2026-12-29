package com.victorgabdev.product_api.service;

import com.victorgabdev.product_api.dto.CategoryDTO;
import com.victorgabdev.product_api.dto.CategoryPatchDTO;
import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.exception.CategoryInUseException;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.model.Category;
import com.victorgabdev.product_api.repository.CategoryRepository;
import com.victorgabdev.product_api.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class CategoryService {

    public static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CategoryDTO> getAll(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        Page<Category> result = categoryRepository.findAll(PageRequest.of(safePage, safeSize, Sort.by("id")));
        log.debug("Página de categorias: page={}, size={}, itens={}, total={}", safePage, safeSize,
                result.getNumberOfElements(), result.getTotalElements());
        return new PageResponse<>(
                result.getContent().stream().map(CategoryDTO::convert).toList(),
                safePage,
                safeSize,
                result.getTotalElements(),
                result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public CategoryDTO findById(Long id) {
        Category category = getOrThrow(id);
        log.debug("Categoria encontrada: id={}", id);
        return CategoryDTO.convert(category);
    }

    @Transactional
    public CategoryDTO save(CategoryDTO dto) {
        Category category = Category.convert(dto);
        category.setId(null);
        Category saved = categoryRepository.save(category);
        log.info("Categoria cadastrada: id={}", saved.getId());
        return CategoryDTO.convert(saved);
    }

    @Transactional
    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category category = getOrThrow(id);
        category.setNome(dto.getNome());
        Category saved = categoryRepository.save(category);
        log.info("Categoria atualizada: id={}", id);
        return CategoryDTO.convert(saved);
    }

    /** Atualização parcial: altera apenas os campos informados (não nulos). */
    @Transactional
    public CategoryDTO patch(Long id, CategoryPatchDTO dto) {
        Category category = getOrThrow(id);
        if (dto.getNome() != null) {
            category.setNome(dto.getNome());
        }
        Category saved = categoryRepository.save(category);
        log.info("Categoria atualizada parcialmente: id={}", id);
        return CategoryDTO.convert(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new CategoryInUseException(id);
        }
        categoryRepository.deleteById(id);
        log.info("Categoria excluída: id={}", id);
    }

    private Category getOrThrow(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }
}
