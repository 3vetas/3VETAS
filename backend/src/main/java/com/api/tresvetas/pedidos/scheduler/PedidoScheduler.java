package com.api.tresvetas.pedidos.scheduler;

import com.api.tresvetas.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Describe el componente PedidoScheduler del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class PedidoScheduler {

    private final PedidoService pedidoService;

    @Scheduled(fixedDelay = 60000)
    /**
     * Ejecuta la operación iniciarProduccionAutomatica definida por este componente.
     */
    public void iniciarProduccionAutomatica() {
        pedidoService.iniciarProduccionAutomatica();
    }
}