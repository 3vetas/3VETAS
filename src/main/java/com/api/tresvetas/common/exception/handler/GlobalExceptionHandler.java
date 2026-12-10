package com.api.tresvetas.common.exception.handler;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Describe el componente GlobalExceptionHandler del dominio common y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    /**
     * Ejecuta la operación handleNotFound definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleNotFound(
            NotFoundException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                null,
                request
        );
    }

    @ExceptionHandler(ConflictException.class)
    /**
     * Ejecuta la operación handleConflict definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleConflict(
            ConflictException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                null,
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    /**
     * Ejecuta la operación handleDataIntegrityViolation definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.CONFLICT,
                "La operación no se puede realizar porque incumple una restricción de integridad de los datos.",
                null,
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    /**
     * Ejecuta la operación handleValidation definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                )
        );

        return ApiResponseFactory.build(
                HttpStatus.BAD_REQUEST,
                "Error de validación de los datos de entrada.",
                errors,
                request
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    /**
     * Ejecuta la operación handleHttpMessageNotReadable definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es válido. Comprueba el formato JSON y los tipos de datos.",
                null,
                request
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    /**
     * Ejecuta la operación handleMethodNotSupported definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        ResponseEntity<ApiResponse<Void>> response = ApiResponseFactory.build(
                HttpStatus.METHOD_NOT_ALLOWED,
                "El método HTTP utilizado no está permitido para esta ruta.",
                null,
                request
        );

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(ex.getHeaders())
                .body(response.getBody());
    }

    @ExceptionHandler(AccessDeniedException.class)
    /**
     * Ejecuta la operación handleAccessDenied definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                HttpStatus.FORBIDDEN,
                "No tienes permisos para realizar esta operación.",
                null,
                request
        );
    }

    @ExceptionHandler(Exception.class)
    /**
     * Ejecuta la operación handleGeneric definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleGeneric(
            Exception ex,
            HttpServletRequest request
    ) {
        if (ex instanceof ErrorResponse errorResponse) {
            ResponseEntity<ApiResponse<Void>> response = ApiResponseFactory.build(
                    errorResponse.getStatusCode(),
                    "No se ha podido procesar la solicitud HTTP.",
                    null,
                    request
            );

            return ResponseEntity.status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(response.getBody());
        }

        log.error(
                "Error inesperado al procesar la solicitud {}",
                request.getRequestURI(),
                ex
        );

        return ApiResponseFactory.build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Se ha producido un error inesperado.",
                null,
                request
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    /**
     * Ejecuta la operación handleResponseStatus definida por este componente.
     * @param ex parámetro de la operación
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(
            ResponseStatusException ex,
            HttpServletRequest request
    ) {
        return ApiResponseFactory.build(
                ex.getStatusCode(),
                ex.getReason() != null
                        ? ex.getReason()
                        : "No se ha podido procesar la solicitud HTTP.",
                null,
                request
        );
    }
}