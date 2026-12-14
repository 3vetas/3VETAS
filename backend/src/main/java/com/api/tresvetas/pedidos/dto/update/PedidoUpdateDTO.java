package com.api.tresvetas.pedidos.dto.update;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización completa PedidoUpdateDTO del dominio pedidos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoUpdateDTO {

    @NotNull(message = "La dirección de envío es obligatoria")
    private Integer direccionEnvioId;

    @NotNull(message = "La dirección de facturación es obligatoria")
    private Integer direccionFacturacionId;

    @NotEmpty(message = "El pedido debe contener al menos una optimización")
    private List<@NotNull Integer> optimizacionesIds;
}
