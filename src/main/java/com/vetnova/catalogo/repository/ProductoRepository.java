package com.vetnova.catalogo.repository;

import com.vetnova.catalogo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByEstadoTrue();

    List<Producto> findByNombreContainingIgnoreCaseAndEstadoTrue(String nombre);

    List<Producto> findByCategoriaIgnoreCaseAndEstadoTrue(String categoria);

    List<Producto> findByNombreContainingIgnoreCaseAndCategoriaIgnoreCaseAndEstadoTrue(String nombre, String categoria);

    boolean existsByIdProductoAndEstadoTrue(Long idProducto);
}
