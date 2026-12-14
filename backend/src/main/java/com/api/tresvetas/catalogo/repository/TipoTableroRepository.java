package com.api.tresvetas.catalogo.repository;

import com.api.tresvetas.catalogo.entity.TipoTablero;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos TipoTableroRepository del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface TipoTableroRepository extends JpaRepository<TipoTablero, Integer> {

}