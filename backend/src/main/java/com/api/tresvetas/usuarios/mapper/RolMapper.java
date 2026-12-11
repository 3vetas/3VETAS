package com.api.tresvetas.usuarios.mapper;

import com.api.tresvetas.usuarios.dto.response.RolResponseDTO;
import com.api.tresvetas.usuarios.entity.Rol;
import org.mapstruct.Mapper;

/**
 * Representa mapper de conversión entre modelos RolMapper del dominio usuarios. Su comportamiento se define por sus operaciones y relaciones declaradas en esta clase.
 *
 * @author Jabier Zurro Aduriz
 */
@Mapper(componentModel = "spring")
public interface RolMapper {

    RolResponseDTO toResponseDTO(Rol entity);
}