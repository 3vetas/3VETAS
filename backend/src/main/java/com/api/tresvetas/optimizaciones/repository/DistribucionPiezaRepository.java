package com.api.tresvetas.optimizaciones.repository;

import com.api.tresvetas.optimizaciones.entity.DistribucionPieza;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos DistribucionPiezaRepository del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface DistribucionPiezaRepository extends JpaRepository<DistribucionPieza, Integer> {

}