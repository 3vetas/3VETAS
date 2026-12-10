package com.api.tresvetas.optimizaciones.repository;

import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos OptimizacionRepository del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface OptimizacionRepository extends JpaRepository<Optimizacion, Integer> {

    List<Optimizacion> findByTableroProyectoId(Integer tableroProyectoId);
}