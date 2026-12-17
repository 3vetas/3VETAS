package com.api.tresvetas.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.api.tresvetas.optimizaciones.controller.OptimizacionController;
import com.api.tresvetas.optimizaciones.dto.patch.OptimizacionPatchDTO;
import com.api.tresvetas.optimizaciones.service.OptimizacionService;
import com.api.tresvetas.pedidos.service.PedidoService;
import com.api.tresvetas.proyectos.controller.ProyectoController;
import com.api.tresvetas.proyectos.dto.update.ProyectoUpdateDTO;
import com.api.tresvetas.proyectos.service.ProyectoService;
import com.api.tresvetas.usuarios.controller.PersonaController;
import com.api.tresvetas.usuarios.dto.update.PersonaUpdateDTO;
import com.api.tresvetas.usuarios.service.PersonaService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ProductionResourceAuthorizationTest.ConfiguracionPruebas.class)
class ProductionResourceAuthorizationTest {

    private static final Integer PERSONA_ID = 11;
    private static final Integer PROYECTO_ID = 22;
    private static final Integer OPTIMIZACION_ID = 33;
    private static final String EMAIL = "taller@ejemplo.test";

    @Autowired private PersonaController personaController;
    @Autowired private ProyectoController proyectoController;
    @Autowired private OptimizacionController optimizacionController;
    @Autowired private PersonaService personaService;
    @Autowired private ProyectoService proyectoService;
    @Autowired private OptimizacionService optimizacionService;
    @Autowired private PedidoService pedidoService;

    @org.junit.jupiter.api.BeforeEach
    void reiniciarServiciosSimulados() {
        reset(personaService, proyectoService, optimizacionService, pedidoService);
    }

    @AfterEach
    void limpiarAutenticacion() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Permite a PRODUCCION consultar los tres recursos vinculados a pedidos")
    void produccionConsultaRecursosAsociadosAPedidos() {
        // Preparación
        autenticar("PRODUCCION");
        when(pedidoService.tienePedidoParaPersona(PERSONA_ID)).thenReturn(true);
        when(pedidoService.tienePedidoParaProyecto(PROYECTO_ID)).thenReturn(true);
        when(pedidoService.tienePedidoParaOptimizacion(OPTIMIZACION_ID)).thenReturn(true);
        HttpServletRequest request = solicitud();

        // Ejecución
        var persona = personaController.getPersonaById(PERSONA_ID, request);
        var proyecto = proyectoController.getProyectoById(PROYECTO_ID, request);
        var optimizacion = optimizacionController.getOptimizacionById(OPTIMIZACION_ID, request);

        // Comprobación
        assertEquals(200, persona.getStatusCode().value());
        assertEquals(200, proyecto.getStatusCode().value());
        assertEquals(200, optimizacion.getStatusCode().value());
        verify(pedidoService).tienePedidoParaPersona(PERSONA_ID);
        verify(pedidoService).tienePedidoParaProyecto(PROYECTO_ID);
        verify(pedidoService).tienePedidoParaOptimizacion(OPTIMIZACION_ID);
    }

    @Test
    @DisplayName("Deniega a PRODUCCION los recursos que no están vinculados a pedidos")
    void produccionNoConsultaRecursosSinPedido() {
        // Preparación
        autenticar("PRODUCCION");
        when(personaService.isOwner(PERSONA_ID, EMAIL)).thenReturn(false);
        when(proyectoService.isOwner(PROYECTO_ID, EMAIL)).thenReturn(false);
        when(optimizacionService.isOwner(OPTIMIZACION_ID, EMAIL)).thenReturn(false);
        HttpServletRequest request = solicitud();

        // Ejecución y comprobación
        assertThrows(AccessDeniedException.class, () -> personaController.getPersonaById(PERSONA_ID, request));
        assertThrows(AccessDeniedException.class, () -> proyectoController.getProyectoById(PROYECTO_ID, request));
        assertThrows(AccessDeniedException.class, () -> optimizacionController.getOptimizacionById(OPTIMIZACION_ID, request));
    }

    @Test
    @DisplayName("Conserva el acceso de ADMIN y de los propietarios de los recursos")
    void conservaPermisosDeAdministradoresYPropietarios() {
        // Preparación
        HttpServletRequest request = solicitud();
        autenticar("ADMIN");

        // Ejecución y comprobación
        assertEquals(200, personaController.getPersonaById(PERSONA_ID, request).getStatusCode().value());
        assertEquals(200, proyectoController.getProyectoById(PROYECTO_ID, request).getStatusCode().value());
        assertEquals(200, optimizacionController.getOptimizacionById(OPTIMIZACION_ID, request).getStatusCode().value());
        verify(pedidoService, never()).tienePedidoParaPersona(anyInt());
        verify(pedidoService, never()).tienePedidoParaProyecto(anyInt());
        verify(pedidoService, never()).tienePedidoParaOptimizacion(anyInt());

        SecurityContextHolder.clearContext();
        autenticar("USUARIO");
        when(personaService.isOwner(PERSONA_ID, EMAIL)).thenReturn(true);
        when(proyectoService.isOwner(PROYECTO_ID, EMAIL)).thenReturn(true);
        when(optimizacionService.isOwner(OPTIMIZACION_ID, EMAIL)).thenReturn(true);

        // Ejecución y comprobación
        assertEquals(200, personaController.getPersonaById(PERSONA_ID, request).getStatusCode().value());
        assertEquals(200, proyectoController.getProyectoById(PROYECTO_ID, request).getStatusCode().value());
        assertEquals(200, optimizacionController.getOptimizacionById(OPTIMIZACION_ID, request).getStatusCode().value());
    }

    @Test
    @DisplayName("Deniega a PRODUCCION las operaciones de escritura sobre los tres recursos")
    void produccionNoPuedeModificarLosRecursos() {
        // Preparación
        autenticar("PRODUCCION");
        HttpServletRequest request = solicitud();
        PersonaUpdateDTO persona = new PersonaUpdateDTO("Ada", "Lovelace", "600000000", "12345678A");
        ProyectoUpdateDTO proyecto = new ProyectoUpdateDTO("Proyecto ficticio", "Descripción de prueba");
        OptimizacionPatchDTO optimizacion = new OptimizacionPatchDTO(true);

        // Ejecución y comprobación
        assertThrows(AccessDeniedException.class, () -> personaController.updatePersona(PERSONA_ID, persona, request));
        assertThrows(AccessDeniedException.class, () -> proyectoController.update(PROYECTO_ID, proyecto, request));
        assertThrows(AccessDeniedException.class, () -> optimizacionController.patch(OPTIMIZACION_ID, optimizacion, request));
        verify(personaService, never()).update(anyInt(), any());
        verify(proyectoService, never()).update(anyInt(), any());
        verify(optimizacionService, never()).patch(anyInt(), any());
    }

    private void autenticar(String... roles) {
        Collection<GrantedAuthority> authorities = Arrays.stream(roles)
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol))
                .map(authority -> (GrantedAuthority) authority)
                .toList();
        Jwt jwt = Jwt.withTokenValue("token-de-prueba")
                .header("alg", "none")
                .subject(EMAIL)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt, authorities)
        );
    }

    private HttpServletRequest solicitud() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api");
        return request;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class ConfiguracionPruebas {

        @Bean("personaServiceImpl")
        PersonaService personaService() {
            return org.mockito.Mockito.mock(PersonaService.class);
        }

        @Bean("proyectoServiceImpl")
        ProyectoService proyectoService() {
            return org.mockito.Mockito.mock(ProyectoService.class);
        }

        @Bean("optimizacionServiceImpl")
        OptimizacionService optimizacionService() {
            return org.mockito.Mockito.mock(OptimizacionService.class);
        }

        @Bean("pedidoServiceImpl")
        PedidoService pedidoService() {
            return org.mockito.Mockito.mock(PedidoService.class);
        }

        @Bean
        PersonaController personaController(PersonaService personaService) {
            return new PersonaController(personaService);
        }

        @Bean
        ProyectoController proyectoController(ProyectoService proyectoService) {
            return new ProyectoController(proyectoService);
        }

        @Bean
        OptimizacionController optimizacionController(OptimizacionService optimizacionService) {
            return new OptimizacionController(optimizacionService);
        }
    }
}