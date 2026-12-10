
package com.api.tresvetas.catalogo.repository;

import com.api.tresvetas.catalogo.entity.MovimientoStock;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos MovimientoStockRepository del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Integer> {

}
