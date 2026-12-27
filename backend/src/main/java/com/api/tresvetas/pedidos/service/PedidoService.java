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

    /**
     * Comprueba si una persona está asociada a un pedido existente.
     * @param personaId identificador de la persona
     * @return {@code true} si existe un pedido asociado
     */
    boolean tienePedidoParaPersona(Integer personaId);

    /**
     * Comprueba si un proyecto está asociado a un pedido existente.
     * @param proyectoId identificador del proyecto
     * @return {@code true} si existe un pedido asociado
     */
    boolean tienePedidoParaProyecto(Integer proyectoId);

    /**
     * Comprueba si una optimización forma parte de un pedido existente.
     * @param optimizacionId identificador de la optimización
     * @return {@code true} si existe una línea de pedido para la optimización
     */
    boolean tienePedidoParaOptimizacion(Integer optimizacionId);

    boolean isOwner(Integer id, String email);

    void iniciarProduccionAutomatica();
}