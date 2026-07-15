package com.vetnova.catalogo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler (catalogo)")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Mock
    private HttpServletRequest request;

    @Test
    @DisplayName("maneja ResourceNotFoundException retornando 404")
    void handleNotFound() {
        when(request.getRequestURI()).thenReturn("/api/productos/404");
        ResourceNotFoundException ex = new ResourceNotFoundException("Producto no encontrado con id 404");

        ResponseEntity<ApiError> response = handler.handleNotFound(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Producto no encontrado con id 404");
        assertThat(response.getBody().getPath()).isEqualTo("/api/productos/404");
    }

    @Test
    @DisplayName("maneja IllegalArgumentException retornando 400")
    void handleIllegalArgument() {
        when(request.getRequestURI()).thenReturn("/api/productos/1/stock");
        IllegalArgumentException ex = new IllegalArgumentException("El stock resultante no puede ser negativo");

        ResponseEntity<ApiError> response = handler.handleIllegalArgument(ex, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("El stock resultante no puede ser negativo");
    }

    @Test
    @DisplayName("maneja MethodArgumentNotValidException agrupando errores por campo")
    void handleValidation() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("productoRequest", "precio", "El precio no puede ser negativo");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<Map<String, String>> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("precio", "El precio no puede ser negativo");
    }
}
