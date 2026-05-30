package com.example.productos.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.productos.dto.ProductRequest;
import com.example.productos.dto.ProductResponse;
import com.example.productos.exceptions.DuplicateResourceException;
import com.example.productos.exceptions.ResourceNotFoundException;
import com.example.productos.models.Producto;
import com.example.productos.repositories.ProductoRepository;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto producto;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Teclado");
        producto.setDescripcion("Teclado Mecánico");
        producto.setPrecio(50000L);
        producto.setStock(10);

        request = new ProductRequest("Teclado", "Teclado Mecánico", 50000L, 10);
    }

    @Test
    void testListarTodos() {
        when(productoRepository.findAll()).thenReturn(Collections.singletonList(producto));
        List<ProductResponse> resultado = productoService.listarTodos();
        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
    }

    @Test
    void testBuscarPorId_Exitoso() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        ProductResponse resultado = productoService.buscarPorId(1L);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void testGuardar_Exitoso() {
        when(productoRepository.existsByNombre(anyString())).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        ProductResponse resultado = productoService.guardar(request);
        assertNotNull(resultado);
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    void testActualizar_Exitoso() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);

        ProductResponse resultado = productoService.actualizar(1L, request);
        assertNotNull(resultado);
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    void testEliminar_Exitoso() {
        when(productoRepository.existsById(1L)).thenReturn(true);
        assertDoesNotThrow(() -> productoService.eliminar(1L));
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void testGuardar_NombreDuplicado_LanzaExcepcion() {
        when(productoRepository.existsByNombre(anyString())).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> productoService.guardar(request));
    }

    @Test
    void testDescontarStock_Exitoso() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        productoService.descontarStock(1L, 5);
        assertEquals(5, producto.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void testDescontarStock_Insuficiente_LanzaExcepcion() {
        producto.setStock(5);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        assertThrows(DuplicateResourceException.class,
                () -> productoService.descontarStock(1L, 10));
    }

    @Test
    void testActualizar_ProductoNoEncontrado_LanzaExcepcion() {
        when(productoRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> productoService.actualizar(1L, request));
    }

    @Test
    void testEliminar_ProductoNoEncontrado_LanzaExcepcion() {
        when(productoRepository.existsById(anyLong())).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> productoService.eliminar(99L));
    }
}
