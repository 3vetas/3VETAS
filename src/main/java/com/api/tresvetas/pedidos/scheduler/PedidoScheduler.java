package com.api.tresvetas.pedidos.scheduler;

import com.api.tresvetas.pedidos.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class PedidoScheduler {

    private final PedidoService pedidoService;

    @Scheduled(fixedDelay = 60000)
    public void iniciarProduccionAutomatica() {
        pedidoService.iniciarProduccionAutomatica();
    }
}