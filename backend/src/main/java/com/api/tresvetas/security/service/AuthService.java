package com.api.tresvetas.security.service;

import com.api.tresvetas.usuarios.dto.request.LoginRequestDTO;
import com.api.tresvetas.usuarios.dto.request.LoginVerificacionRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RegistroRequestDTO;
import com.api.tresvetas.usuarios.dto.response.LoginResponseDTO;
import com.api.tresvetas.usuarios.dto.response.UsuarioResponseDTO;

/**
 * Describe el servicio de aplicación AuthService del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface AuthService {

    UsuarioResponseDTO register(RegistroRequestDTO request);

    LoginResponseDTO login(LoginRequestDTO request);

    ResultadoVerificacion verificarLogin(LoginVerificacionRequestDTO request);

    record ResultadoVerificacion(
            UsuarioResponseDTO usuario,
            int versionCredenciales
    ) {
    }
}