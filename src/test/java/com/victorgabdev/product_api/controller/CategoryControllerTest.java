package com.victorgabdev.product_api.controller;

import com.victorgabdev.product_api.dto.CategoryDTO;
import com.victorgabdev.product_api.dto.PageResponse;
import com.victorgabdev.product_api.exception.CategoryInUseException;
import com.victorgabdev.product_api.exception.CategoryNotFoundException;
import com.victorgabdev.product_api.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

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

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService service;

    private CategoryDTO category() {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(1L);
        dto.setNome("Eletrônico");
        return dto;
    }

    @Test
    void getAllReturnsPage() throws Exception {
        when(service.getAll(0, 10)).thenReturn(new PageResponse<>(List.of(category()), 0, 10, 1, 1));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Eletrônico"));
    }

    @Test
    void findByIdReturnsCategory() throws Exception {
        when(service.findById(1L)).thenReturn(category());

        mockMvc.perform(get("/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findByUnknownIdReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new CategoryNotFoundException(99L));

        mockMvc.perform(get("/categories/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByInvalidIdReturns400() throws Exception {
        mockMvc.perform(get("/categories/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveReturns201() throws Exception {
        when(service.save(any())).thenReturn(category());

        mockMvc.perform(post("/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Eletrônico\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void saveWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isNoContent());
        verify(service).delete(1L);
    }

    @Test
    void deleteUnknownReturns404() throws Exception {
        doThrow(new CategoryNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/categories/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCategoryWithProductsReturns409() throws Exception {
        doThrow(new CategoryInUseException(1L)).when(service).delete(1L);

        mockMvc.perform(delete("/categories/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void putReturns200() throws Exception {
        when(service.update(eq(1L), any())).thenReturn(category());

        mockMvc.perform(put("/categories/1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":"Eletrônico"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void putWithMissingFieldsReturns400() throws Exception {
        mockMvc.perform(put("/categories/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void patchReturns200() throws Exception {
        when(service.patch(eq(1L), any())).thenReturn(category());

        mockMvc.perform(patch("/categories/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void patchWithBlankNameReturns400() throws Exception {
        mockMvc.perform(patch("/categories/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  \"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void putAndPatchUnknownReturn404() throws Exception {
        when(service.update(eq(99L), any())).thenThrow(new CategoryNotFoundException(99L));
        when(service.patch(eq(99L), any())).thenThrow(new CategoryNotFoundException(99L));

        mockMvc.perform(put("/categories/99").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":"Eletrônico"}"""))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/categories/99").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());
    }
}
