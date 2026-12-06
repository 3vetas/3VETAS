package com.api.tresvetas.pedidos.repository;

import com.api.tresvetas.pedidos.entity.Pedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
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