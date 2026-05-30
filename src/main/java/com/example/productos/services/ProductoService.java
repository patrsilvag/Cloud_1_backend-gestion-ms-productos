package com.example.productos.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import com.example.productos.dto.ProductRequest;
import com.example.productos.dto.ProductResponse;
import com.example.productos.exceptions.DuplicateResourceException;
import com.example.productos.exceptions.ResourceNotFoundException;
import com.example.productos.models.Producto;
import com.example.productos.repositories.ProductoRepository;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Validated
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<ProductResponse> listarTodos() {
        return productoRepository.findAll().stream().map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse buscarPorId(@NonNull Long id) {
        return productoRepository.findById(id).map(this::convertToResponse).orElseThrow(
                () -> new ResourceNotFoundException("Producto no encontrado con el ID: " + id));
    }

    @Transactional
    public ProductResponse guardar(@Valid ProductRequest request) {
        if (productoRepository.existsByNombre(request.getNombre())) {
            throw new DuplicateResourceException(
                    "El producto '" + request.getNombre() + "' ya existe.");
        }
        Producto producto = new Producto();
        actualizarEntidad(producto, request);

        // ✅ CORRECCIÓN: Al asignar explícitamente a una variable de tipo Producto (no genérico),
        // eliminas la advertencia de 'unchecked conversion'.
        Producto guardado = (Producto) productoRepository.save(producto);

        return convertToResponse(guardado);
    }

    @Transactional
    public ProductResponse actualizar(@NonNull Long id, @Valid ProductRequest detalles) {
        return productoRepository.findById(id).map(producto -> {
            actualizarEntidad(producto, detalles);
            // ✅ CORRECCIÓN: Igual aquí, aseguramos el tipo explícito
            Producto actualizado = (Producto) productoRepository.save(producto);
            return convertToResponse(actualizado);
        }).orElseThrow(
                () -> new ResourceNotFoundException("Producto no encontrado con el ID: " + id));
    }

    @Transactional
    public void eliminar(@NonNull Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("ID " + id + " no existe");
        }
        productoRepository.deleteById(id);
    }

    @Transactional
    public void descontarStock(@NonNull Long id, Integer cantidad) {
        Producto producto = productoRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto no encontrado con el ID: " + id));

        if (producto.getStock() < cantidad) {
            throw new DuplicateResourceException("Stock insuficiente");
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }

    // Método privado asegurando que recibe una entidad válida
    private ProductResponse convertToResponse(@NonNull Producto entity) {
        return new ProductResponse(entity.getId(), entity.getNombre(), entity.getDescripcion(),
                entity.getPrecio(), entity.getStock());
    }

    private void actualizarEntidad(@NonNull Producto entity, @NonNull ProductRequest request) {
        entity.setNombre(request.getNombre());
        entity.setDescripcion(request.getDescripcion());
        entity.setPrecio(request.getPrecio());
        entity.setStock(request.getStock());
    }
}
