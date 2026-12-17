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

    /**
     * Comprueba si existe un pedido asociado a la persona indicada.
     * @param personaId identificador de la persona
     * @return {@code true} si la persona está asociada a un pedido
     */
    boolean existsByPersona_Id(Integer personaId);

    /**
     * Comprueba si existe un pedido asociado al proyecto indicado.
     * @param proyectoId identificador del proyecto
     * @return {@code true} si el proyecto está asociado a un pedido
     */
    boolean existsByProyecto_Id(Integer proyectoId);

    /**
     * Comprueba si existe un pedido que incluye la optimización indicada.
     * @param optimizacionId identificador de la optimización
     * @return {@code true} si la optimización aparece en una línea de pedido
     */
    boolean existsByLineas_Optimizacion_Id(Integer optimizacionId);

    List<Pedido> findByEstadoAndFechaPedidoLessThanEqual(
            String estado,
            LocalDateTime fechaPedido
    );
}