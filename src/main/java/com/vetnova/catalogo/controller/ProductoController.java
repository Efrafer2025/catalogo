package com.vetnova.catalogo.controller;

import com.vetnova.catalogo.dto.ProductoRequest;
import com.vetnova.catalogo.dto.ProductoResponse;
import com.vetnova.catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

/**
 * Modulo Catalogo — casos de uso: "Ver lista de productos" y "Buscar producto" (actor Cliente).
 * Este API tambien es consumido por el microservicio Bodega (Esteban) para validar
 * productos existentes, y puede ser consumido por el microservicio de Ventas/Pagos
 * (Benjamin) para obtener precio y disponibilidad de un producto.
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Validated
@Tag(name = "Productos", description = "Gestion y consulta del catalogo de VetNova")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar productos", description = "Permite listar todos los productos o solamente los activos.")
    public ResponseEntity<List<ProductoResponse>> listar(
            @RequestParam(required = false, defaultValue = "false") boolean soloActivos) {
        return ResponseEntity.ok(soloActivos ? productoService.listarActivos() : productoService.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto activo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto inexistente o inactivo", content = @Content)
    })
    public ResponseEntity<ProductoResponse> buscarPorId(
            @Parameter(example = "1") @PathVariable @Positive Long id) {
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    // Caso de uso "Buscar producto": GET /api/productos/buscar?nombre=&categoria=
    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos activos por nombre y categoria")
    public ResponseEntity<List<ProductoResponse>> buscar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(productoService.buscar(nombre, categoria));
    }

    @GetMapping("/{id}/existe")
    @Operation(summary = "Verificar si un producto existe y esta activo")
    public ResponseEntity<Map<String, Boolean>> existe(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(Map.of("existe", productoService.existe(id)));
    }

    @PostMapping
    @Operation(summary = "Crear un producto")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable @Positive Long id,
                                                         @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Actualizar stock comercial legado", description = "Para inventario operativo por sede use el microservicio Bodega.", deprecated = true)
    public ResponseEntity<ProductoResponse> actualizarStock(@PathVariable @Positive Long id,
                                                              @RequestParam Integer cantidad) {
        return ResponseEntity.ok(productoService.actualizarStock(id, cantidad));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar logicamente un producto")
    public ResponseEntity<Void> desactivar(@PathVariable @Positive Long id) {
        productoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivar")
    @Operation(summary = "Reactivar un producto")
    public ResponseEntity<ProductoResponse> reactivar(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(productoService.reactivar(id));
    }
}
