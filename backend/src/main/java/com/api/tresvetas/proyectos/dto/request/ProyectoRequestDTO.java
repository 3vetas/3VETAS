package com.api.tresvetas.proyectos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el DTO de solicitud ProyectoRequestDTO del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProyectoRequestDTO {

    @NotBlank
    @Size(max = 150)
    private String nombre;

    private String descripcion;

    @Valid
    private List<@NotNull TableroProyectoRequestDTO> tableros;
}