package com.api.tresvetas.security.service;

import com.api.tresvetas.usuarios.dto.request.RecuperacionPasswordRequestDTO;
import com.api.tresvetas.usuarios.dto.request.RestablecimientoPasswordRequestDTO;

/**
 *
 * @author Jabier Zurro Aduriz
 */
public interface RecoveryService {

    void solicitarRecuperacion(RecuperacionPasswordRequestDTO request);

    void restablecerPassword(RestablecimientoPasswordRequestDTO request);
}