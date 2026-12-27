package com.api.tresvetas.proyectos.dto.patch;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización parcial TableroProyectoPatchDTO del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TableroProyectoPatchDTO {

    private Integer tipoTableroId;

    private Integer acabadoId;

    private Integer grosorId;
}
