package com.victorgabdev.product_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Atualização parcial de categoria: campos ausentes ou nulos são mantidos")
public class CategoryPatchDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "não deve estar em branco")
    @Size(max = 100)
    @Schema(description = "Nome da categoria", example = "Eletrônico")
    private String nome;
}
