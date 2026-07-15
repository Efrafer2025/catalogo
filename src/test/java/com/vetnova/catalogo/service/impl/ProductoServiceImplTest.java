package com.vetnova.catalogo.service.impl;

import com.vetnova.catalogo.dto.ProductoRequest;
import com.vetnova.catalogo.dto.ProductoResponse;
import com.vetnova.catalogo.exception.ResourceNotFoundException;
import com.vetnova.catalogo.model.Producto;
import com.vetnova.catalogo.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoServiceImpl")
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = Producto.builder()
                .idProducto(1L)
                .nombre("Alimento para gatos")
                .descripcion("Bolsa 3kg")
                .categoria("Alimentos")
                .precio(new BigDecimal("15990"))
                .stock(20)
                .estado(Boolean.TRUE)
                .build();
    }

    @Nested
    @DisplayName("listar()")
    class Listar {

        @Test
        @DisplayName("retorna todos los productos mapeados")
        void listarTodos() {
            when(productoRepository.findAll()).thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.listar();

            assertThat(resultado).hasSize(1);
            assertThat(resultado.get(0).getNombre()).isEqualTo("Alimento para gatos");
            verify(productoRepository).findAll();
        }
    }

    @Nested
    @DisplayName("listarActivos()")
    class ListarActivos {

        @Test
        @DisplayName("delega en findByEstadoTrue")
        void listarActivos() {
            when(productoRepository.findByEstadoTrue()).thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.listarActivos();

            assertThat(resultado).hasSize(1);
            verify(productoRepository).findByEstadoTrue();
        }
    }

    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("retorna el producto cuando existe")
        void encontrado() {
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

            ProductoResponse resultado = productoService.buscarPorId(1L);

            assertThat(resultado.getIdProducto()).isEqualTo(1L);
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException cuando no existe")
        void noEncontrado() {
            when(productoRepository.findById(50L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productoService.buscarPorId(50L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("50");
        }
    }

    @Nested
    @DisplayName("buscar(nombre, categoria)")
    class Buscar {

        @Test
        @DisplayName("busca por nombre y categoria cuando ambos estan presentes")
        void porNombreYCategoria() {
            when(productoRepository
                    .findByNombreContainingIgnoreCaseAndCategoriaIgnoreCaseAndEstadoTrue("gato", "Alimentos"))
                    .thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.buscar("gato", "Alimentos");

            assertThat(resultado).hasSize(1);
            verify(productoRepository)
                    .findByNombreContainingIgnoreCaseAndCategoriaIgnoreCaseAndEstadoTrue("gato", "Alimentos");
        }

        @Test
        @DisplayName("busca solo por nombre cuando la categoria esta vacia")
        void soloPorNombre() {
            when(productoRepository.findByNombreContainingIgnoreCaseAndEstadoTrue("gato"))
                    .thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.buscar("gato", "  ");

            assertThat(resultado).hasSize(1);
            verify(productoRepository).findByNombreContainingIgnoreCaseAndEstadoTrue("gato");
        }

        @Test
        @DisplayName("busca solo por categoria cuando el nombre esta vacio")
        void soloPorCategoria() {
            when(productoRepository.findByCategoriaIgnoreCaseAndEstadoTrue("Alimentos"))
                    .thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.buscar(null, "Alimentos");

            assertThat(resultado).hasSize(1);
            verify(productoRepository).findByCategoriaIgnoreCaseAndEstadoTrue("Alimentos");
        }

        @Test
        @DisplayName("retorna los activos cuando no hay filtros")
        void sinFiltros() {
            when(productoRepository.findByEstadoTrue()).thenReturn(List.of(producto));

            List<ProductoResponse> resultado = productoService.buscar("", null);

            assertThat(resultado).hasSize(1);
            verify(productoRepository).findByEstadoTrue();
        }
    }

    @Nested
    @DisplayName("crear()")
    class Crear {

        @Test
        @DisplayName("crea el producto en estado activo")
        void creaProducto() {
            ProductoRequest request = new ProductoRequest("Correa para perro", "Talla M", "Accesorios",
                    new BigDecimal("9990"), 15);

            when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> {
                Producto p = invocation.getArgument(0);
                p.setIdProducto(5L);
                return p;
            });

            ProductoResponse resultado = productoService.crear(request);

            ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
            verify(productoRepository).save(captor.capture());
            assertThat(captor.getValue().getEstado()).isTrue();
            assertThat(resultado.getIdProducto()).isEqualTo(5L);
            assertThat(resultado.getNombre()).isEqualTo("Correa para perro");
        }
    }

    @Nested
    @DisplayName("actualizar()")
    class Actualizar {

        @Test
        @DisplayName("actualiza los campos del producto existente")
        void actualizaProducto() {
            ProductoRequest request = new ProductoRequest("Nuevo nombre", "Nueva desc", "Nueva cat",
                    new BigDecimal("1000"), 5);
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
            when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ProductoResponse resultado = productoService.actualizar(1L, request);

            assertThat(resultado.getNombre()).isEqualTo("Nuevo nombre");
            assertThat(resultado.getStock()).isEqualTo(5);
        }

        @Test
        @DisplayName("lanza ResourceNotFoundException si el producto no existe")
        void noEncontrado() {
            when(productoRepository.findById(anyLong())).thenReturn(Optional.empty());
            ProductoRequest request = new ProductoRequest("x", "y", "z", BigDecimal.ONE, 1);

            assertThatThrownBy(() -> productoService.actualizar(1L, request))
                    .isInstanceOf(ResourceNotFoundException.class);

            verify(productoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("actualizarStock()")
    class ActualizarStock {

        @Test
        @DisplayName("incrementa el stock correctamente")
        void incrementaStock() {
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
            when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ProductoResponse resultado = productoService.actualizarStock(1L, 10);

            assertThat(resultado.getStock()).isEqualTo(30);
        }

        @Test
        @DisplayName("descuenta stock cuando la cantidad es negativa")
        void descuentaStock() {
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
            when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ProductoResponse resultado = productoService.actualizarStock(1L, -5);

            assertThat(resultado.getStock()).isEqualTo(15);
        }

        @Test
        @DisplayName("lanza IllegalArgumentException si el stock resultante es negativo")
        void stockNegativo() {
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

            assertThatThrownBy(() -> productoService.actualizarStock(1L, -100))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("negativo");

            verify(productoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("desactivar()")
    class Desactivar {

        @Test
        @DisplayName("cambia el estado a false y persiste")
        void desactivaProducto() {
            when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
            when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

            productoService.desactivar(1L);

            assertThat(producto.getEstado()).isFalse();
            verify(productoRepository, times(1)).save(producto);
        }
    }

    @Nested
    @DisplayName("existe()")
    class Existe {

        @Test
        @DisplayName("retorna true solo cuando el producto existe y esta activo")
        void existeTrue() {
            when(productoRepository.existsByIdProductoAndEstadoTrue(1L)).thenReturn(true);

            assertThat(productoService.existe(1L)).isTrue();
        }

        @Test
        @DisplayName("retorna false cuando no existe")
        void existeFalse() {
            when(productoRepository.existsByIdProductoAndEstadoTrue(1L)).thenReturn(false);

            assertThat(productoService.existe(1L)).isFalse();
        }
    }
}
