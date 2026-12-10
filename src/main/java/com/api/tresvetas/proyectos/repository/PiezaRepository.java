package com.api.tresvetas.proyectos.repository;

import com.api.tresvetas.proyectos.entity.Pieza;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos PiezaRepository del dominio proyectos y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface PiezaRepository extends JpaRepository<Pieza, Integer> {
}
