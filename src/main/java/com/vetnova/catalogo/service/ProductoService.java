package com.vetnova.catalogo.service;

import com.vetnova.catalogo.dto.ProductoRequest;
import com.vetnova.catalogo.dto.ProductoResponse;

import java.util.List;

public interface ProductoService {

    List<ProductoResponse> listar();

    List<ProductoResponse> listarActivos();

    ProductoResponse buscarPorId(Long id);

    List<ProductoResponse> buscar(String nombre, String categoria);

    ProductoResponse crear(ProductoRequest request);

    ProductoResponse actualizar(Long id, ProductoRequest request);

    ProductoResponse actualizarStock(Long id, Integer cantidad);

    void desactivar(Long id);

    ProductoResponse reactivar(Long id);

    boolean existe(Long id);
}
