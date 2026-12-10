package com.api.tresvetas.usuarios.dto.patch;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa DTO de actualización parcial UsuarioPatchDTO del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioPatchDTO {

    @NotNull
    private Integer rolId;

}