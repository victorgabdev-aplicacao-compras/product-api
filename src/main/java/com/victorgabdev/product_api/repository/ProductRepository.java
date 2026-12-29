package com.victorgabdev.product_api.repository;

import com.victorgabdev.product_api.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select p from Product p where p.category.id = :categoryId")
    Page<Product> getProductByCategory(@Param("categoryId") Long categoryId, Pageable pageable);

    Optional<Product> findByProductIdentifier(String productIdentifier);

    boolean existsByCategoryId(Long categoryId);
}
