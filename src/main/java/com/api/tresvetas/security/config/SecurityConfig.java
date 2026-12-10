package com.api.tresvetas.security.config;

import com.api.tresvetas.common.factory.ApiResponseFactory;
import com.api.tresvetas.security.handler.JwtAuthenticationEntryPoint;
import com.api.tresvetas.security.model.UserDetailsImpl;
import com.api.tresvetas.security.service.JwtCookieService;
import com.api.tresvetas.security.service.UserDetailsServiceImpl;
import tools.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Describe el SecurityConfig, configuración de security, dentro de la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_AUTH_ENDPOINTS = {
        "/auth/login",
        "/auth/login/verify",
        "/auth/register",
        "/auth/logout",
        "/auth/forgot-password",
        "/auth/reset-password"
    };

    private static final String[] PUBLIC_SYSTEM_ENDPOINTS = {
        "/system/health",
        "/system/info"
    };

    @Bean
    /**
     * Ejecuta la operación securityFilterChain definida por este componente.
     * @param http parámetro de la operación
     * @param corsConfigurationSource parámetro de la operación
     * @param jwtCookieService parámetro de la operación
     * @param jwtAuthenticationEntryPoint parámetro de la operación
     * @param objectMapper parámetro de la operación
     * @param daoAuthenticationProvider parámetro de la operación
     * @param userDetailsService parámetro de la operación
     * @return resultado de la operación
     */
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource,
            JwtCookieService jwtCookieService,
            JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
            ObjectMapper objectMapper,
            DaoAuthenticationProvider daoAuthenticationProvider,
            UserDetailsServiceImpl userDetailsService
    ) throws Exception {

        return http
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource)
                )
                .csrf(csrf -> {
                    CookieCsrfTokenRepository repository =
                            CookieCsrfTokenRepository.withHttpOnlyFalse();

                    repository.setCookiePath("/");

                    csrf.spa().csrfTokenRepository(repository);
                })
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                HttpMethod.POST,
                                PUBLIC_AUTH_ENDPOINTS
                        ).permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                PUBLIC_SYSTEM_ENDPOINTS
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler((request, response, exception) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType("application/json");
                            response.setCharacterEncoding("UTF-8");

                            var apiResponse = ApiResponseFactory.build(
                                    HttpStatus.FORBIDDEN,
                                    "No tienes permisos para realizar esta operación.",
                                    null,
                                    request
                            );

                            objectMapper.writeValue(
                                    response.getOutputStream(),
                                    apiResponse.getBody()
                            );
                        })
                )
                .authenticationProvider(daoAuthenticationProvider)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(request -> {
                            String metodo = request.getMethod();
                            String ruta = request.getServletPath();

                            if (HttpMethod.OPTIONS.matches(metodo)
                                    || (HttpMethod.POST.matches(metodo)
                                    && List.of(PUBLIC_AUTH_ENDPOINTS).contains(ruta))
                                    || (HttpMethod.GET.matches(metodo)
                                    && List.of(PUBLIC_SYSTEM_ENDPOINTS).contains(ruta))
                                    || ruta.startsWith("/v3/api-docs")
                                    || ruta.startsWith("/swagger-ui")
                                    || "/swagger-ui.html".equals(ruta)) {
                                return null;
                            }

                            return jwtCookieService.extractToken(request);
                        })
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(token -> {
                                    UserDetailsImpl userDetails = (UserDetailsImpl)
                                            userDetailsService.loadUserByUsername(
                                                    token.getSubject()
                                            );

                                    if (!userDetails.isEnabled()) {
                                        throw new DisabledException(
                                                "El usuario no está activo."
                                        );
                                    }

                                    Object versionCredenciales = token.getClaims()
                                            .get("version_credenciales");

                                    if (!(versionCredenciales instanceof Number version)
                                            || !Integer.toString(
                                                    userDetails.getVersionCredenciales()
                                            ).equals(version.toString())) {
                                        throw new InvalidBearerTokenException(
                                                "Las credenciales del usuario han cambiado."
                                        );
                                    }

                                    return new JwtAuthenticationToken(
                                            token,
                                            userDetails.getAuthorities()
                                    );
                                })
                        )
                )
                .build();
    }

    @Bean
    /**
     * Ejecuta la operación daoAuthenticationProvider definida por este componente.
     * @param userDetailsService parámetro de la operación
     * @param passwordEncoder parámetro de la operación
     * @return resultado de la operación
     */
    public DaoAuthenticationProvider daoAuthenticationProvider(
            UserDetailsServiceImpl userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    /**
     * Ejecuta la operación authenticationManager definida por este componente.
     * @param configuration parámetro de la operación
     * @return resultado de la operación
     */
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    /**
     * Ejecuta la operación passwordEncoder definida por este componente.
     * @return resultado de la operación
     */
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.security.cors.allowed-origins}")
            List<String> allowedOrigins,
            @Value("${app.security.cors.allow-credentials}")
            boolean allowCredentials
    ) {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowCredentials(allowCredentials);

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "X-XSRF-TOKEN"
                )
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}