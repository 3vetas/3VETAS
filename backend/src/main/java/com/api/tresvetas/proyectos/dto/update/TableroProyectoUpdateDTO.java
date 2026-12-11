package com.api.tresvetas.proyectos.dto.update;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización completa TableroProyectoUpdateDTO del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TableroProyectoUpdateDTO {

    @NotNull
    private Integer tipoTableroId;

    @NotNull
    private Integer acabadoId;

    @NotNull
    private Integer grosorId;
}