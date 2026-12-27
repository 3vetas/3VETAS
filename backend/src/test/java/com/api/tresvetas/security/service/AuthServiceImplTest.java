package com.api.tresvetas.security.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.api.tresvetas.security.model.UserDetailsImpl;
import com.api.tresvetas.usuarios.dto.request.LoginRequestDTO;
import com.api.tresvetas.usuarios.dto.request.PersonaRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RegistroRequestDTO;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.entity.Rol;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import com.api.tresvetas.usuarios.repository.RolRepository;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PersonaRepository personaRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private GestorVerificacionLogin gestorVerificacionLogin;
    @InjectMocks private AuthServiceImpl servicio;

    @Test
    @DisplayName("Registra un usuario con el rol USUARIO y sus datos personales")
    void registerCreaUsuarioYPersona() {
        // Arrange
        PersonaRequestDTO datos = new PersonaRequestDTO("Ada", "Lovelace", "600000000", "12345678A");
        RegistroRequestDTO solicitud = new RegistroRequestDTO("ada@ejemplo.test", "clave-ficticia-123", datos);
        Rol rol = new Rol();
        rol.setId(3);
        rol.setNombre("USUARIO");
        when(usuarioRepository.findByEmail(solicitud.getEmail())).thenReturn(Optional.empty());
        when(rolRepository.findByNombre("USUARIO")).thenReturn(Optional.of(rol));
        when(passwordEncoder.encode(solicitud.getPassword())).thenReturn("hash-ficticio");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario usuario = invocacion.getArgument(0);
            usuario.setId(7);
            return usuario;
        });
        when(personaRepository.save(any(Persona.class))).thenAnswer(invocacion -> {
            Persona persona = invocacion.getArgument(0);
            persona.setId(8);
            return persona;
        });

        // Act
        var resultado = servicio.register(solicitud);

        // Assert
        assertEquals("ada@ejemplo.test", resultado.email());
        assertEquals("USUARIO", resultado.rol().nombre());
        assertEquals("Ada", resultado.persona().nombre());
    }

    @Test
    @DisplayName("Rechaza registrar un correo electrónico ya existente")
    void registerRechazaCorreoDuplicado() {
        // Arrange
        RegistroRequestDTO solicitud = new RegistroRequestDTO("ada@ejemplo.test", "clave-ficticia-123", new PersonaRequestDTO("Ada", "Lovelace", null, null));
        when(usuarioRepository.findByEmail(solicitud.getEmail())).thenReturn(Optional.of(new Usuario()));

        // Act & Assert
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.register(solicitud));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(rolRepository, never()).findByNombre(any());
    }

    @Test
    @DisplayName("Solicita el código de verificación después de autenticar las credenciales")
    void loginSolicitaVerificacionEnDosPasos() {
        // Arrange
        LoginRequestDTO solicitud = new LoginRequestDTO("ada@ejemplo.test", "clave-ficticia-123");
        UserDetailsImpl principal = org.mockito.Mockito.mock(UserDetailsImpl.class);
        org.springframework.security.core.Authentication autenticacion = org.mockito.Mockito.mock(org.springframework.security.core.Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(autenticacion);
        when(autenticacion.getPrincipal()).thenReturn(principal);
        when(principal.getUsername()).thenReturn("ada@ejemplo.test");
        when(principal.getVersionCredenciales()).thenReturn(2);

        // Act
        var resultado = servicio.login(solicitud);

        // Assert
        assertEquals(true, resultado.requiereVerificacion());
        verify(gestorVerificacionLogin).enviarCodigo("ada@ejemplo.test", 2);
    }

    @Test
    @DisplayName("Rechaza las credenciales incorrectas")
    void loginRechazaCredencialesIncorrectas() {
        // Arrange
        LoginRequestDTO solicitud = new LoginRequestDTO("ada@ejemplo.test", "incorrecta");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Credenciales inválidas"));

        // Act & Assert
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.login(solicitud));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verify(gestorVerificacionLogin, never()).enviarCodigo(any(), anyInt());
    }
}