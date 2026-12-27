package com.api.tresvetas.security.handler;

import com.api.tresvetas.common.factory.ApiResponseFactory;
import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/**
 * Describe el componente JwtAuthenticationEntryPoint del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    /**
     * Ejecuta la operación commence definida por este componente.
     * @param request parámetro de la operación
     * @param response parámetro de la operación
     * @param authException parámetro de la operación
     */
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        var apiResponse = ApiResponseFactory.build(
                HttpStatus.UNAUTHORIZED,
                "No se ha podido autenticar la solicitud.",
                null,
                request
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                apiResponse.getBody()
        );
    }
}