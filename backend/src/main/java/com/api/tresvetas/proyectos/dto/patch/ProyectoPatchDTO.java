package com.api.tresvetas.proyectos.dto.patch;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de actualización parcial ProyectoPatchDTO del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProyectoPatchDTO {

    @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío ni contener únicamente espacios")
    @Size(max = 150)
    private String nombre;

    private String descripcion;
}