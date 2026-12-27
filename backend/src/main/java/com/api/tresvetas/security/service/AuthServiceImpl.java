package com.api.tresvetas.security.service;

import com.api.tresvetas.security.model.UserDetailsImpl;
import com.api.tresvetas.usuarios.dto.request.LoginRequestDTO;
import com.api.tresvetas.usuarios.dto.request.LoginVerificacionRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RegistroRequestDTO;
import com.api.tresvetas.usuarios.dto.response.LoginResponseDTO;
import com.api.tresvetas.usuarios.dto.response.PersonaResponseDTO;
import com.api.tresvetas.usuarios.dto.response.RolResponseDTO;
import com.api.tresvetas.usuarios.dto.response.UsuarioResponseDTO;
import com.api.tresvetas.usuarios.entity.Persona;
import com.api.tresvetas.usuarios.entity.Rol;
import com.api.tresvetas.usuarios.entity.Usuario;
import com.api.tresvetas.usuarios.repository.PersonaRepository;
import com.api.tresvetas.usuarios.repository.RolRepository;
import com.api.tresvetas.usuarios.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Describe el servicio de aplicación AuthServiceImpl del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final GestorVerificacionLogin gestorVerificacionLogin;

    @Override
    @Transactional
    /**
     * Ejecuta la operación register definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public UsuarioResponseDTO register(RegistroRequestDTO request) {

        if (usuarioRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con ese correo electrónico."
            );
        }
        
        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar los 72 bytes."
            );
        }

        Rol rol = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se ha encontrado el rol USUARIO."
                ));

        Usuario usuario = new Usuario();
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(rol);
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);

        Persona persona = new Persona();
        persona.setUsuario(usuario);
        persona.setNombre(request.getPersona().getNombre());
        persona.setApellidos(request.getPersona().getApellidos());
        persona.setTelefono(request.getPersona().getTelefono());
        persona.setDni(request.getPersona().getDni());

        persona = personaRepository.save(persona);

        return toResponseDTO(usuario, persona);
    }

    @Override
    /**
     * Ejecuta la operación login definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public LoginResponseDTO login(LoginRequestDTO request) {

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas.",
                    exception
            );
        }

        UserDetailsImpl userDetails =
                (UserDetailsImpl) authentication.getPrincipal();

        gestorVerificacionLogin.enviarCodigo(
                userDetails.getUsername(),
                userDetails.getVersionCredenciales()
        );

        return new LoginResponseDTO(true);
    }

    @Override
    @Transactional(readOnly = true)
    /**
     * Ejecuta la operación verificarLogin definida por este componente.
     * @param request parámetro de la operación
     * @return resultado de la operación
     */
    public ResultadoVerificacion verificarLogin(
            LoginVerificacionRequestDTO request
    ) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Código de verificación no válido."
                ));

        int versionCredenciales = gestorVerificacionLogin.verificarCodigo(
                usuario.getEmail(),
                request.getCodigo(),
                usuario.getVersionCredenciales()
        );

        Persona persona = personaRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se han encontrado los datos personales del usuario."
                ));

        return new ResultadoVerificacion(
                toResponseDTO(usuario, persona),
                versionCredenciales
        );
    }

    private UsuarioResponseDTO toResponseDTO(
            Usuario usuario,
            Persona persona
    ) {
        Rol rol = usuario.getRol();

        RolResponseDTO rolResponse = new RolResponseDTO(
                rol.getId(),
                rol.getNombre()
        );

        PersonaResponseDTO personaResponse = new PersonaResponseDTO(
                persona.getId(),
                persona.getNombre(),
                persona.getApellidos(),
                persona.getTelefono(),
                persona.getDni()
        );

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getEmail(),
                rolResponse,
                usuario.getActivo(),
                personaResponse
        );
    }
}