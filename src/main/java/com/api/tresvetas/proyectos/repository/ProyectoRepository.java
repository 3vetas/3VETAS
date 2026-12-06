package com.api.tresvetas.proyectos.repository;

import com.api.tresvetas.proyectos.entity.Proyecto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Jabier Zurro Aduriz
 */
public interface ProyectoRepository extends JpaRepository<Proyecto, Integer> {

    List<Proyecto> findByUsuarioEmail(String email);
}