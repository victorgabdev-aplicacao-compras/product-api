package com.victorgabdev.product_api.dto;

import com.victorgabdev.product_api.model.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Dados de um produto")
public class ProductDTO {

    @Schema(description = "Identificador gerado pelo servidor", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank
    @Schema(description = "Código que identifica o produto", example = "TV-001")
    private String productIdentifier;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Nome do produto", example = "Smart TV 50 polegadas")
    private String nome;

    @NotNull
    @Positive
    @Digits(integer = 8, fraction = 2)
    @Schema(description = "Preço unitário", example = "2499.90")
    private BigDecimal preco;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Descrição do produto", example = "Smart TV 4K com Wi-Fi")
    private String descricao;

    @NotNull
    @Schema(description = "Identificador da categoria do produto", example = "1")
    private Long categoryId;

    public static ProductDTO convert(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setProductIdentifier(product.getProductIdentifier());
        dto.setNome(product.getNome());
        dto.setPreco(product.getPreco());
        dto.setDescricao(product.getDescricao());
        dto.setCategoryId(product.getCategory().getId());
        return dto;
    }
}
