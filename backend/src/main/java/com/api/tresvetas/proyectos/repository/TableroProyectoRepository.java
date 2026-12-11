package com.api.tresvetas.proyectos.repository;

import com.api.tresvetas.proyectos.entity.TableroProyecto;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos TableroProyectoRepository del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface TableroProyectoRepository extends JpaRepository<TableroProyecto, Integer> {
}
