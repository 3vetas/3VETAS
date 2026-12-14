package com.api.tresvetas.catalogo.repository;

import com.api.tresvetas.catalogo.entity.Formato;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Describe el repositorio de datos FormatoRepository del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
public interface FormatoRepository extends JpaRepository<Formato, Integer> {

}
