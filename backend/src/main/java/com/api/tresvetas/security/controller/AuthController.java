package com.api.tresvetas.security.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.api.tresvetas.common.dto.ApiResponse;
import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.security.service.AuthService;
import com.api.tresvetas.security.service.JwtCookieService;
import com.api.tresvetas.security.service.JwtService;
import com.api.tresvetas.security.service.RecoveryService;
import com.api.tresvetas.usuarios.dto.request.LoginRequestDTO;
import com.api.tresvetas.usuarios.dto.request.LoginVerificacionRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RecuperacionPasswordRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RegistroRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RestablecimientoPasswordRequestDTO;
import com.api.tresvetas.usuarios.dto.response.LoginResponseDTO;
import com.api.tresvetas.usuarios.dto.response.UsuarioResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Describe el controlador REST AuthController del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Tag(name = "Autenticación", description = "Registro, autenticación en dos pasos y recuperación de contraseña.")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final JwtCookieService jwtCookieService;
    private final RecoveryService recoveryService;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            JwtCookieService jwtCookieService,
            RecoveryService recoveryService
    ) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.jwtCookieService = jwtCookieService;
        this.recoveryService = recoveryService;
    }

    @Operation(summary = "Registrar una cuenta", description = "Ruta: /register. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/register")
    /**
     * Ejecuta la operación register definida por este componente.
     * @param request parámetro de la operación
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> register(
            @Valid @RequestBody RegistroRequestDTO request,
            HttpServletRequest httpRequest
    ) {
        UsuarioResponseDTO resultado = authService.register(request);

        return ApiResponseFactory.build(
                HttpStatus.CREATED,
                "Usuario registrado correctamente.",
                resultado,
                httpRequest
        );
    }

    @Operation(summary = "Iniciar sesión y solicitar el código de verificación", description = "Ruta: /login. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticación no válida o requerida", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/login")
    /**
     * Ejecuta la operación login definida por este componente.
     * @param request parámetro de la operación
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request,
            HttpServletRequest httpRequest
    ) {
        LoginResponseDTO resultado = authService.login(request);

        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Código de verificación enviado al correo electrónico.",
                resultado,
                httpRequest
        );
    }

    @Operation(summary = "Completar la verificación de inicio de sesión", description = "Ruta: /login/verify. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Autenticación no válida o requerida", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/login/verify")
    /**
     * Ejecuta la operación verificarLogin definida por este componente.
     * @param request parámetro de la operación
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<UsuarioResponseDTO>> verificarLogin(
            @Valid @RequestBody LoginVerificacionRequestDTO request,
            HttpServletRequest httpRequest
    ) {
        AuthService.ResultadoVerificacion resultado =
                authService.verificarLogin(request);

        String token = jwtService.generateToken(
                resultado.usuario().email(),
                resultado.versionCredenciales()
        );

        ResponseCookie cookie =
                jwtCookieService.createAuthenticationCookie(token);

        ResponseEntity<ApiResponse<UsuarioResponseDTO>> respuesta =
                ApiResponseFactory.build(
                        HttpStatus.OK,
                        "Inicio de sesión completado correctamente.",
                        resultado.usuario(),
                        httpRequest
                );

        return ResponseEntity.status(respuesta.getStatusCode())
                .headers(respuesta.getHeaders())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(respuesta.getBody());
    }

    @Operation(summary = "Solicitar la recuperación de contraseña", description = "Ruta: /forgot-password. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/forgot-password")
    /**
     * Ejecuta la operación solicitarRecuperacion definida por este componente.
     * @param request parámetro de la operación
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> solicitarRecuperacion(
            @Valid @RequestBody RecuperacionPasswordRequestDTO request,
            HttpServletRequest httpRequest
    ) {
        recoveryService.solicitarRecuperacion(request);

        return ApiResponseFactory.build(
                HttpStatus.OK,
                "Si el correo electrónico está registrado, recibirás un código de recuperación.",
                null,
                httpRequest
        );
    }

    @Operation(summary = "Restablecer la contraseña", description = "Ruta: /reset-password. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/reset-password")
    /**
     * Ejecuta la operación restablecerPassword definida por este componente.
     * @param request parámetro de la operación
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> restablecerPassword(
            @Valid @RequestBody RestablecimientoPasswordRequestDTO request,
            HttpServletRequest httpRequest
    ) {
        recoveryService.restablecerPassword(request);

        ResponseCookie cookie =
                jwtCookieService.createExpiredAuthenticationCookie();

        ResponseEntity<ApiResponse<Void>> respuesta =
                ApiResponseFactory.build(
                        HttpStatus.OK,
                        "Contraseña restablecida correctamente.",
                        null,
                        httpRequest
                );

        return ResponseEntity.status(respuesta.getStatusCode())
                .headers(respuesta.getHeaders())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(respuesta.getBody());
    }

    @Operation(summary = "Cerrar la sesión", description = "Ruta: /logout. Las solicitudes de modificación requieren el token CSRF en X-XSRF-TOKEN.", parameters = @Parameter(name = "X-XSRF-TOKEN", in = ParameterIn.HEADER, required = true, description = "Token CSRF de la cookie XSRF-TOKEN"))
    @ApiResponses({@io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operación completada correctamente", useReturnTypeSchema = true), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cuerpo ausente, JSON no válido o errores de validación", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado o token CSRF ausente o no válido", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflicto con el estado o los datos existentes", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class))), @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error inesperado", content = @Content(schema = @Schema(implementation = com.api.tresvetas.common.dto.ApiResponse.class)))})
    @PostMapping("/logout")
    /**
     * Ejecuta la operación logout definida por este componente.
     * @param httpRequest parámetro de la operación
     * @return resultado de la operación
     */
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest httpRequest
    ) {
        ResponseCookie cookie =
                jwtCookieService.createExpiredAuthenticationCookie();

        ResponseEntity<ApiResponse<Void>> respuesta =
                ApiResponseFactory.build(
                        HttpStatus.OK,
                        "Sesión cerrada correctamente.",
                        null,
                        httpRequest
                );

        return ResponseEntity.status(respuesta.getStatusCode())
                .headers(respuesta.getHeaders())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(respuesta.getBody());
    }
}