package com.victorgabdev.product_api.controller;

import com.victorgabdev.product_api.dto.ErrorResponse;
import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.ProductDTO;
import com.victorgabdev.product_api.dto.ProductPatchDTO;
import com.victorgabdev.product_api.service.ProductService;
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

@Tag(name = "Produtos", description = "Cadastro, consulta, atualização e exclusão de produtos")
@Slf4j
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @Operation(summary = "Lista produtos com paginação")
    @ApiResponse(responseCode = "200", description = "Página de produtos")
    @ApiResponse(responseCode = "400", description = "Parâmetro de paginação inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping
    public PageResponse<ProductDTO> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /products - page={}, size={}", page, size);
        return service.getAll(page, size);
    }

    @Operation(summary = "Lista os produtos de uma categoria com paginação")
    @ApiResponse(responseCode = "200", description = "Página de produtos (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Categoria ou parâmetro de paginação inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/category/{categoryId}")
    public PageResponse<ProductDTO> getProductByCategoryId(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /products/category/{} - page={}, size={}", categoryId, page, size);
        return service.getProductByCategoryId(categoryId, page, size);
    }

    @Operation(summary = "Busca produto pelo código identificador")
    @ApiResponse(responseCode = "200", description = "Produto encontrado")
    @ApiResponse(responseCode = "404", description = "Produto não encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{productIdentifier}")
    public ProductDTO findByProductIdentifier(@PathVariable String productIdentifier) {
        log.info("GET /products/{} - busca por código identificador", sanitize(productIdentifier));
        return service.findByProductIdentifier(productIdentifier);
    }

    @Operation(summary = "Cadastra um produto")
    @ApiResponse(responseCode = "201", description = "Produto cadastrado")
    @ApiResponse(responseCode = "400", description = "Dados ausentes ou inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Código identificador já cadastrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDTO save(@Valid @RequestBody ProductDTO dto) {
        log.info("POST /products - cadastro de produto");
        return service.save(dto);
    }

    @Operation(summary = "Atualiza um produto (todos os campos)")
    @ApiResponse(responseCode = "200", description = "Produto atualizado")
    @ApiResponse(responseCode = "400", description = "Id ou dados inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Produto ou categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Código identificador já usado por outro produto",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping("/{id}")
    public ProductDTO update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        log.info("PUT /products/{} - atualização de produto", id);
        return service.update(id, dto);
    }

    @Operation(summary = "Atualiza parcialmente um produto")
    @ApiResponse(responseCode = "200", description = "Produto atualizado")
    @ApiResponse(responseCode = "400", description = "Id ou dados inválidos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Produto ou categoria não encontrada",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Código identificador já usado por outro produto",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping("/{id}")
    public ProductDTO patch(@PathVariable Long id, @Valid @RequestBody ProductPatchDTO dto) {
        log.info("PATCH /products/{} - atualização parcial de produto", id);
        return service.patch(id, dto);
    }

    @Operation(summary = "Exclui um produto pelo id")
    @ApiResponse(responseCode = "204", description = "Produto excluído")
    @ApiResponse(responseCode = "400", description = "Id inválido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Produto não encontrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        log.info("DELETE /products/{} - exclusão de produto", id);
        service.delete(id);
    }

    /** Remove quebras de linha de valores vindos do cliente (evita log forjado). */
    private static String sanitize(String value) {
        return value.replaceAll("[\\r\\n]", "_");
    }
}
