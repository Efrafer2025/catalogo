package com.vetnova.catalogo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de entrada para crear/actualizar un producto del catalogo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    @Schema(example = "Alimento premium para gato")
    private String nombre;

    @Size(max = 500, message = "La descripcion no puede superar 500 caracteres")
    @Schema(example = "Bolsa de 3 kg")
    private String descripcion;

    @Size(max = 80, message = "La categoria no puede superar 80 caracteres")
    @Schema(example = "Alimentos")
    private String categoria;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = true, message = "El precio no puede ser negativo")
    @Schema(example = "18990.00")
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Stock comercial legado. El stock operativo por sede se gestiona en Bodega.", example = "0")
    private Integer stock;
}
