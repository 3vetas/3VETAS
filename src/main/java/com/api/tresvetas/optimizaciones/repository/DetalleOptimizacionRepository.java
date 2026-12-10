package com.api.tresvetas.optimizaciones.repository;

import com.api.tresvetas.optimizaciones.entity.DetalleOptimizacion;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos DetalleOptimizacionRepository del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface DetalleOptimizacionRepository extends JpaRepository<DetalleOptimizacion, Integer> {

}