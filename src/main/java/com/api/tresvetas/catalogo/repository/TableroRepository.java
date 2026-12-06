package com.api.tresvetas.catalogo.repository;

import com.api.tresvetas.catalogo.entity.Tablero;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Jabier Zurro Aduriz
 */
public interface TableroRepository extends JpaRepository<Tablero, Integer> {

    List<Tablero> findByTipoTableroIdAndAcabadoIdAndGrosorId(
            Integer tipoTableroId,
            Integer acabadoId,
            Integer grosorId
    );

    List<Tablero> findByTipoTableroIdAndAcabadoIdAndGrosorIdAndActivoTrueAndStockActualGreaterThan(
            Integer tipoTableroId,
            Integer acabadoId,
            Integer grosorId,
            Integer stockActual
    );
}