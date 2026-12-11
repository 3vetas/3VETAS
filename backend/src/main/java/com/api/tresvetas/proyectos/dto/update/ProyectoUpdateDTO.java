package com.api.tresvetas.proyectos.dto.update;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización completa ProyectoUpdateDTO del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProyectoUpdateDTO {

    @NotBlank
    @Size(max = 150)
    private String nombre;

    private String descripcion;
}