package com.api.tresvetas.usuarios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa DTO de entrada para solicitudes PersonaRequestDTO del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonaRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 150, message = "Los apellidos no pueden superar los 150 caracteres")
    private String apellidos;

    @Size(max = 25, message = "El teléfono no puede superar los 25 caracteres")
    private String telefono;

    @Size(max = 20, message = "El DNI no puede superar los 20 caracteres")
    private String dni;
}
