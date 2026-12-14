package com.api.tresvetas.proyectos.repository;

import com.api.tresvetas.proyectos.entity.Proyecto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos ProyectoRepository del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface ProyectoRepository extends JpaRepository<Proyecto, Integer> {

    List<Proyecto> findByUsuarioEmail(String email);
}