package com.vetnova.catalogo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vetnova.catalogo.dto.ProductoRequest;
import com.vetnova.catalogo.dto.ProductoResponse;
import com.vetnova.catalogo.exception.GlobalExceptionHandler;
import com.vetnova.catalogo.exception.ResourceNotFoundException;
import com.vetnova.catalogo.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoController")
class ProductoControllerTest {

    @Mock
    private ProductoService productoService;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private ProductoResponse productoResponse;

    @BeforeEach
    void setUp() {
        ProductoController controller = new ProductoController(productoService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        productoResponse = ProductoResponse.builder()
                .idProducto(1L)
                .nombre("Alimento para gatos")
                .descripcion("Bolsa 3kg")
                .categoria("Alimentos")
                .precio(new BigDecimal("15990"))
                .stock(20)
                .estado(true)
                .build();
    }

    @Test
    @DisplayName("GET /api/productos lista todos por defecto")
    void listarTodos() throws Exception {
        when(productoService.listar()).thenReturn(List.of(productoResponse));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProducto").value(1));

        verify(productoService).listar();
    }

    @Test
    @DisplayName("GET /api/productos?soloActivos=true delega en listarActivos")
    void listarActivos() throws Exception {
        when(productoService.listarActivos()).thenReturn(List.of(productoResponse));

        mockMvc.perform(get("/api/productos").param("soloActivos", "true"))
                .andExpect(status().isOk());

        verify(productoService).listarActivos();
    }

    @Test
    @DisplayName("GET /api/productos/{id} retorna el producto")
    void buscarPorId() throws Exception {
        when(productoService.buscarPorId(1L)).thenReturn(productoResponse);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Alimento para gatos"));
    }

    @Test
    @DisplayName("GET /api/productos/{id} retorna 404 si no existe")
    void buscarPorIdNoEncontrado() throws Exception {
        when(productoService.buscarPorId(404L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado con id 404"));

        mockMvc.perform(get("/api/productos/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado con id 404"));
    }

    @Test
    @DisplayName("GET /api/productos/buscar delega parametros al servicio")
    void buscar() throws Exception {
        when(productoService.buscar("gato", "Alimentos")).thenReturn(List.of(productoResponse));

        mockMvc.perform(get("/api/productos/buscar")
                        .param("nombre", "gato")
                        .param("categoria", "Alimentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("Alimentos"));

        verify(productoService).buscar("gato", "Alimentos");
    }

    @Test
    @DisplayName("GET /api/productos/{id}/existe retorna el flag")
    void existe() throws Exception {
        when(productoService.existe(1L)).thenReturn(true);

        mockMvc.perform(get("/api/productos/1/existe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.existe").value(true));
    }

    @Test
    @DisplayName("POST /api/productos crea y retorna 201")
    void crear() throws Exception {
        ProductoRequest request = new ProductoRequest("Correa", "desc", "Accesorios",
                new BigDecimal("9990"), 15);
        when(productoService.crear(any(ProductoRequest.class))).thenReturn(productoResponse);

        mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/productos retorna 400 cuando el precio es invalido")
    void crearInvalido() throws Exception {
        ProductoRequest request = new ProductoRequest("Correa", "desc", "Accesorios",
                new BigDecimal("-1"), 15);

        mockMvc.perform(post("/api/productos")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/productos/{id} actualiza")
    void actualizar() throws Exception {
        ProductoRequest request = new ProductoRequest("Nuevo", "desc", "cat", new BigDecimal("1000"), 5);
        when(productoService.actualizar(eq(1L), any(ProductoRequest.class))).thenReturn(productoResponse);

        mockMvc.perform(put("/api/productos/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/productos/{id}/stock actualiza el stock")
    void actualizarStock() throws Exception {
        when(productoService.actualizarStock(eq(1L), anyInt())).thenReturn(productoResponse);

        mockMvc.perform(patch("/api/productos/1/stock").param("cantidad", "5"))
                .andExpect(status().isOk());

        verify(productoService).actualizarStock(1L, 5);
    }

    @Test
    @DisplayName("PATCH /api/productos/{id}/stock retorna 400 cuando el stock queda negativo")
    void actualizarStockInvalido() throws Exception {
        when(productoService.actualizarStock(eq(1L), anyInt()))
                .thenThrow(new IllegalArgumentException("El stock resultante no puede ser negativo"));

        mockMvc.perform(patch("/api/productos/1/stock").param("cantidad", "-1000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} desactiva y retorna 204")
    void desactivar() throws Exception {
        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());

        verify(productoService).desactivar(1L);
    }
}
