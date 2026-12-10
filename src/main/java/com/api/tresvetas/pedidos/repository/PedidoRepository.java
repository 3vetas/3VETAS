package com.api.tresvetas.pedidos.repository;

import com.api.tresvetas.pedidos.entity.Pedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Describe el repositorio de datos PedidoRepository del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByPersonaUsuarioEmail(String email);

    List<Pedido> findByEstadoAndFechaPedidoLessThanEqual(
            String estado,
            LocalDateTime fechaPedido
    );
}