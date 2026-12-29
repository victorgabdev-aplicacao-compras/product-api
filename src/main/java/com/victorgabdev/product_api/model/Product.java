package com.victorgabdev.product_api.model;

import com.victorgabdev.product_api.dto.ProductDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_identifier", nullable = false, unique = true)
    private String productIdentifier;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private String descricao;

    // Fora do toString para não disparar o carregamento lazy da categoria
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public static Product convert(ProductDTO dto) {
        // Só o id é preenchido: basta para gravar a chave estrangeira category_id
        Category category = new Category();
        category.setId(dto.getCategoryId());

        Product product = new Product();
        product.setId(dto.getId());
        product.setProductIdentifier(dto.getProductIdentifier());
        product.setNome(dto.getNome());
        product.setPreco(dto.getPreco());
        product.setDescricao(dto.getDescricao());
        product.setCategory(category);
        return product;
    }
}
