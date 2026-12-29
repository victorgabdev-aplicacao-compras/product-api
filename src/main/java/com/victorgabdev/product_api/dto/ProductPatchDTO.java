package com.victorgabdev.product_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Atualização parcial de produto: campos ausentes ou nulos são mantidos")
public class ProductPatchDTO {

    private static final String NOT_BLANK = "(?s).*\\S.*";
    private static final String NOT_BLANK_MESSAGE = "não deve estar em branco";

    @Pattern(regexp = NOT_BLANK, message = NOT_BLANK_MESSAGE)
    @Schema(description = "Código que identifica o produto", example = "TV-001")
    private String productIdentifier;

    @Pattern(regexp = NOT_BLANK, message = NOT_BLANK_MESSAGE)
    @Size(max = 100)
    @Schema(description = "Nome do produto", example = "Smart TV 50 polegadas")
    private String nome;

    @Positive
    @Digits(integer = 8, fraction = 2)
    @Schema(description = "Preço unitário", example = "2499.90")
    private BigDecimal preco;

    @Pattern(regexp = NOT_BLANK, message = NOT_BLANK_MESSAGE)
    @Size(max = 255)
    @Schema(description = "Descrição do produto", example = "Smart TV 4K com Wi-Fi")
    private String descricao;

    @Schema(description = "Identificador da categoria do produto", example = "1")
    private Long categoryId;
}
