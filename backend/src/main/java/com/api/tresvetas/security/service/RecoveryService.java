package com.api.tresvetas.security.service;

import com.api.tresvetas.usuarios.dto.request.RecuperacionPasswordRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RestablecimientoPasswordRequestDTO;

/**
 * Describe el servicio de aplicación RecoveryService del dominio security y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface RecoveryService {

    void solicitarRecuperacion(RecuperacionPasswordRequestDTO request);

    void restablecerPassword(RestablecimientoPasswordRequestDTO request);
}