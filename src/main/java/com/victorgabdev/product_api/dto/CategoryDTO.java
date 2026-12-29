package com.victorgabdev.product_api.dto;

import com.victorgabdev.product_api.model.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Dados de uma categoria de produtos")
public class CategoryDTO {

    @Schema(description = "Identificador gerado pelo servidor", accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Schema(description = "Nome da categoria", example = "Eletrônico")
    private String nome;

    public static CategoryDTO convert(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setNome(category.getNome());
        return dto;
    }
}
