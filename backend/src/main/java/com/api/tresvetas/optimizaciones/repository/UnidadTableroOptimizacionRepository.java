package com.api.tresvetas.optimizaciones.repository;

import com.api.tresvetas.optimizaciones.entity.UnidadTableroOptimizacion;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos UnidadTableroOptimizacionRepository del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface UnidadTableroOptimizacionRepository extends JpaRepository<UnidadTableroOptimizacion, Integer> {

}