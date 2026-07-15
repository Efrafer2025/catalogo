package com.vetnova.catalogo.service.impl;

import com.vetnova.catalogo.dto.ProductoRequest;
import com.vetnova.catalogo.dto.ProductoResponse;
import com.vetnova.catalogo.exception.ResourceNotFoundException;
import com.vetnova.catalogo.model.Producto;
import com.vetnova.catalogo.repository.ProductoRepository;
import com.vetnova.catalogo.service.ProductoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream()
                .map(ProductoResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos() {
        return productoRepository.findByEstadoTrue().stream()
                .map(ProductoResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse buscarPorId(Long id) {
        Producto producto = obtenerProducto(id);
        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new ResourceNotFoundException("Producto activo no encontrado con id " + id);
        }
        return ProductoResponse.fromEntity(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String nombre, String categoria) {
        List<Producto> resultado;
        boolean tieneNombre = nombre != null && !nombre.isBlank();
        boolean tieneCategoria = categoria != null && !categoria.isBlank();

        if (tieneNombre && tieneCategoria) {
            resultado = productoRepository
                    .findByNombreContainingIgnoreCaseAndCategoriaIgnoreCaseAndEstadoTrue(nombre, categoria);
        } else if (tieneNombre) {
            resultado = productoRepository.findByNombreContainingIgnoreCaseAndEstadoTrue(nombre);
        } else if (tieneCategoria) {
            resultado = productoRepository.findByCategoriaIgnoreCaseAndEstadoTrue(categoria);
        } else {
            resultado = productoRepository.findByEstadoTrue();
        }
        return resultado.stream().map(ProductoResponse::fromEntity).toList();
    }

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = Producto.builder()
                .nombre(request.getNombre().trim())
                .descripcion(request.getDescripcion())
                .categoria(request.getCategoria())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .estado(Boolean.TRUE)
                .build();
        Producto guardado = productoRepository.save(producto);
        log.info("Producto creado idProducto={} categoria={}", guardado.getIdProducto(), guardado.getCategoria());
        return ProductoResponse.fromEntity(guardado);
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = obtenerProducto(id);
        producto.setNombre(request.getNombre().trim());
        producto.setDescripcion(request.getDescripcion());
        producto.setCategoria(request.getCategoria());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        Producto guardado = productoRepository.save(producto);
        log.info("Producto actualizado idProducto={}", id);
        return ProductoResponse.fromEntity(guardado);
    }

    @Override
    public ProductoResponse actualizarStock(Long id, Integer cantidad) {
        Producto producto = obtenerProducto(id);
        int nuevoStock = producto.getStock() + cantidad;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("El stock resultante no puede ser negativo");
        }
        producto.setStock(nuevoStock);
        return ProductoResponse.fromEntity(productoRepository.save(producto));
    }

    @Override
    public void desactivar(Long id) {
        Producto producto = obtenerProducto(id);
        producto.setEstado(Boolean.FALSE);
        productoRepository.save(producto);
        log.info("Producto desactivado idProducto={}", id);
    }

    @Override
    public ProductoResponse reactivar(Long id) {
        Producto producto = obtenerProducto(id);
        producto.setEstado(Boolean.TRUE);
        Producto guardado = productoRepository.save(producto);
        log.info("Producto reactivado idProducto={}", id);
        return ProductoResponse.fromEntity(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(Long id) {
        return productoRepository.existsByIdProductoAndEstadoTrue(id);
    }

    private Producto obtenerProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }
}
