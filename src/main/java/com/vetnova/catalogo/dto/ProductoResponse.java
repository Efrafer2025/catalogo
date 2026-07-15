package com.vetnova.catalogo.dto;

import com.vetnova.catalogo.model.Producto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de salida. Es el contrato publico que consumen otros microservicios
 * (ej: Bodega valida un idProducto contra este mismo objeto vía REST).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoResponse {

    @Schema(example = "1")
    private Long idProducto;
    @Schema(example = "Alimento premium para gato")
    private String nombre;
    private String descripcion;
    private String categoria;
    @Schema(example = "18990.00")
    private BigDecimal precio;
    @Schema(description = "Stock comercial legado; Bodega es la fuente de stock operativo por sede.", example = "0")
    private Integer stock;
    @Schema(example = "true")
    private Boolean estado;

    public static ProductoResponse fromEntity(Producto producto) {
        return ProductoResponse.builder()
                .idProducto(producto.getIdProducto())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .categoria(producto.getCategoria())
                .precio(producto.getPrecio())
                .stock(producto.getStock())
                .estado(producto.getEstado())
                .build();
    }
}
