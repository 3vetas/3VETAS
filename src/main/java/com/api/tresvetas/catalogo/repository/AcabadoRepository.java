package com.api.tresvetas.catalogo.repository;

import com.api.tresvetas.catalogo.entity.Acabado;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos AcabadoRepository del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface AcabadoRepository extends JpaRepository<Acabado, Integer> {

}