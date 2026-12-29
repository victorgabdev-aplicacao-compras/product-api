package com.victorgabdev.product_api.controller;

import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.dto.ProductDTO;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.exception.ProductAlreadyExistsException;
import com.victorgabdev.product_api.exception.ProductNotFoundException;
import com.victorgabdev.product_api.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final String VALID_BODY = """
            {"productIdentifier":"TV-001","nome":"Smart TV","preco":2499.90,
             "descricao":"Smart TV 4K","categoryId":1}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    private ProductDTO product() {
        ProductDTO dto = new ProductDTO();
        dto.setId(10L);
        dto.setProductIdentifier("TV-001");
        dto.setNome("Smart TV");
        dto.setPreco(new BigDecimal("2499.90"));
        dto.setDescricao("Smart TV 4K");
        dto.setCategoryId(1L);
        return dto;
    }

    private PageResponse<ProductDTO> page() {
        return new PageResponse<>(List.of(product()), 0, 10, 1, 1);
    }

    @Test
    void getAllUsesDefaultPagination() throws Exception {
        when(service.getAll(0, 10)).thenReturn(page());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].productIdentifier").value("TV-001"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getAllWithInvalidPageReturns400() throws Exception {
        mockMvc.perform(get("/products?page=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O parâmetro 'page' é inválido"));
    }

    @Test
    void getByCategoryReturnsPage() throws Exception {
        when(service.getProductByCategoryId(1L, 2, 5)).thenReturn(page());

        mockMvc.perform(get("/products/category/1?page=2&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].categoryId").value(1));
    }

    @Test
    void getByUnknownCategoryReturns404() throws Exception {
        when(service.getProductByCategoryId(99L, 0, 10)).thenThrow(new CategoryNotFoundException(99L));

        mockMvc.perform(get("/products/category/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByIdentifierReturnsProduct() throws Exception {
        when(service.findByProductIdentifier("TV-001")).thenReturn(product());

        mockMvc.perform(get("/products/TV-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void findByUnknownIdentifierReturns404() throws Exception {
        when(service.findByProductIdentifier("X")).thenThrow(new ProductNotFoundException("X"));

        mockMvc.perform(get("/products/X"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/products/X"));
    }

    @Test
    void saveReturns201() throws Exception {
        when(service.save(any())).thenReturn(product());

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void saveWithMissingFieldsReturns400() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("productIdentifier")))
                .andExpect(jsonPath("$.message", containsString("categoryId")));
        verifyNoInteractions(service);
    }

    @Test
    void saveWithMalformedBodyReturns400() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveWithUnknownCategoryReturns404() throws Exception {
        when(service.save(any())).thenThrow(new CategoryNotFoundException(1L));

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void saveWithDuplicateIdentifierReturns409() throws Exception {
        when(service.save(any())).thenThrow(new ProductAlreadyExistsException("TV-001"));

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/products/10"))
                .andExpect(status().isNoContent());
        verify(service).delete(10L);
    }

    @Test
    void deleteUnknownReturns404() throws Exception {
        doThrow(new ProductNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteWithInvalidIdReturns400() throws Exception {
        mockMvc.perform(delete("/products/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void putReturns200() throws Exception {
        when(service.update(eq(10L), any())).thenReturn(product());

        mockMvc.perform(put("/products/10").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void putWithMissingFieldsReturns400() throws Exception {
        mockMvc.perform(put("/products/10").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void patchReturns200() throws Exception {
        when(service.patch(eq(10L), any())).thenReturn(product());

        mockMvc.perform(patch("/products/10").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void patchWithBlankNameReturns400() throws Exception {
        mockMvc.perform(patch("/products/10").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void putAndPatchUnknownReturn404() throws Exception {
        when(service.update(eq(99L), any())).thenThrow(new ProductNotFoundException(99L));
        when(service.patch(eq(99L), any())).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(put("/products/99").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/products/99").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putAndPatchWithDuplicateIdentifierReturn409() throws Exception {
        when(service.update(eq(10L), any())).thenThrow(new ProductAlreadyExistsException("TV-001"));
        when(service.patch(eq(10L), any())).thenThrow(new ProductAlreadyExistsException("TV-001"));

        mockMvc.perform(put("/products/10").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/products/10").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isConflict());
    }

    @Test
    void patchWithNegativePriceReturns400() throws Exception {
        mockMvc.perform(patch("/products/10").contentType(MediaType.APPLICATION_JSON).content("{\"preco\":-1}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
