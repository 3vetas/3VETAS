package com.api.tresvetas.catalogo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describe el entidad persistente Grosor del dominio catalogo y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Entity
@Table(name = "GROSORES")
@Getter
@Setter
@NoArgsConstructor
public class Grosor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Integer id;

    @Column(name = "valor_mm", nullable = false, precision = 12, scale = 4)
    private BigDecimal valorMm;
}