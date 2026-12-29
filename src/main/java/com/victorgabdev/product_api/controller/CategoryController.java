package com.victorgabdev.product_api.controller;

import com.victorgabdev.product_api.dto.CategoryDTO;
import com.victorgabdev.product_api.dto.ErrorResponse;
import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.CategoryPatchDTO;
import com.victorgabdev.product_api.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Categorias", description = "Cadastro, consulta, atualização e exclusão de categorias")
@Slf4j
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(summary = "Lista categorias com paginação")
    @ApiResponse(responseCode = "200", description = "Página de categorias")
    @ApiResponse(responseCode = "400", description = "Parâmetro de paginação inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public PageResponse<CategoryDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /categories - page={}, size={}", page, size);
        return service.getAll(page, size);
    }

    @Operation(summary = "Busca categoria por id")
    @ApiResponse(responseCode = "200", description = "Categoria encontrada")
    @ApiResponse(responseCode = "400", description = "Id inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    public CategoryDTO findById(@PathVariable Long id) {
        log.info("GET /categories/{} - busca por id", id);
        return service.findById(id);
    }

    @Operation(summary = "Cadastra uma categoria")
    @ApiResponse(responseCode = "201", description = "Categoria cadastrada")
    @ApiResponse(responseCode = "400", description = "Dados ausentes ou inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDTO save(@Valid @RequestBody CategoryDTO dto) {
        log.info("POST /categories - cadastro de categoria");
        return service.save(dto);
    }

    @Operation(summary = "Atualiza uma categoria (todos os campos)")
    @ApiResponse(responseCode = "200", description = "Categoria atualizada")
    @ApiResponse(responseCode = "400", description = "Id ou dados inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public CategoryDTO update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        log.info("PUT /categories/{} - atualização de categoria", id);
        return service.update(id, dto);
    }

    @Operation(summary = "Atualiza parcialmente uma categoria")
    @ApiResponse(responseCode = "200", description = "Categoria atualizada")
    @ApiResponse(responseCode = "400", description = "Id ou dados inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}")
    public CategoryDTO patch(@PathVariable Long id, @Valid @RequestBody CategoryPatchDTO dto) {
        log.info("PATCH /categories/{} - atualização parcial de categoria", id);
        return service.patch(id, dto);
    }

    @Operation(summary = "Exclui uma categoria sem produtos")
    @ApiResponse(responseCode = "204", description = "Categoria excluída")
    @ApiResponse(responseCode = "400", description = "Id inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Categoria possui produtos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE /categories/{} - exclusão de categoria", id);
        service.delete(id);
    }
}
