package com.example.productos.controllers;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.example.productos.dto.ProductRequest;
import com.example.productos.dto.ProductResponse;

import com.example.productos.services.ProductoService;
import com.example.productos.exceptions.GlobalExceptionHandler;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    @BeforeEach
    void setUp() {
        productoController = new ProductoController(productoService);
        mockMvc = MockMvcBuilders.standaloneSetup(productoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter()).build();
    }

    @Test
    void testCrear_Exitoso() throws Exception {
        ProductRequest request = new ProductRequest("Teclado", "Teclado Mecánico", 80L, 20);
        ProductResponse response = new ProductResponse(1L, "Teclado", "Teclado Mecánico", 80L, 20);

        when(productoService.guardar(any(ProductRequest.class))).thenReturn(response);

        String json =
                "{\"nombre\":\"Teclado\",\"descripcion\":\"Teclado Mecánico\",\"precio\":80,\"stock\":20}";

        mockMvc.perform(
                post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void testEliminar_Exitoso() throws Exception {
        mockMvc.perform(delete("/api/productos/1")).andExpect(status().isNoContent());
        verify(productoService, times(1)).eliminar(1L);
    }

    // ... otros tests ajustados de igual forma (sin .param("rol", ...))
}
