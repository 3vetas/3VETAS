package com.api.tresvetas.optimizaciones.dto.patch;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización parcial OptimizacionPatchDTO del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OptimizacionPatchDTO {

    private Boolean seleccionada;
}
