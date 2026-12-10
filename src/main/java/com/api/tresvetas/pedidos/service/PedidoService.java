package com.api.tresvetas.pedidos.service;

import com.api.tresvetas.pedidos.dto.patch.PedidoPatchDTO;
import com.api.tresvetas.pedidos.dto.request.PedidoRequestDTO;
import com.api.tresvetas.pedidos.dto.response.PedidoResponseDTO;
import com.api.tresvetas.pedidos.dto.update.PedidoUpdateDTO;
import java.util.List;

/**
 * Describe el servicio de aplicación PedidoService del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface PedidoService {

    List<PedidoResponseDTO> getAllPedidos();

    List<PedidoResponseDTO> getPedidosByUsuario(String email);

    PedidoResponseDTO getPedidoById(Integer id);

    PedidoResponseDTO create(String email, PedidoRequestDTO dto);

    PedidoResponseDTO update(Integer id, String email, PedidoUpdateDTO dto);

    PedidoResponseDTO patch(Integer id, String email, PedidoPatchDTO dto);

    boolean isOwner(Integer id, String email);

    void iniciarProduccionAutomatica();
}