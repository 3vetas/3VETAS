package com.api.tresvetas.optimizaciones.service;

import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.optimizaciones.entity.DistribucionPieza;
import com.api.tresvetas.optimizaciones.entity.UnidadTableroOptimizacion;
import com.api.tresvetas.proyectos.entity.Pieza;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Describe el servicio de aplicación DistribuidorPiezas del dominio optimizaciones y su papel en la API.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
public class DistribuidorPiezas {

    private static final BigDecimal GROSOR_SIERRA_MM = BigDecimal.valueOf(4);

    boolean colocarConRotacion(DistribucionPieza distribucion,
            UnidadTableroOptimizacion unidad, Tablero tablero) {
        Pieza pieza = distribucion.getPieza();
        BigDecimal ancho = pieza.getAnchoMm();
        BigDecimal alto = pieza.getAltoMm();
        BigDecimal anchoTablero = tablero.getFormato().getAnchoMm();
        BigDecimal altoTablero = tablero.getFormato().getAltoMm();
        boolean preferirRotada = Boolean.TRUE.equals(pieza.getRotacionPermitida())
                && alto.compareTo(ancho) > 0;
        for (boolean rotada : new boolean[]{preferirRotada, !preferirRotada}) {
            if (rotada && !Boolean.TRUE.equals(pieza.getRotacionPermitida())) {
                continue;
            }
            distribucion.setAnchoFinalMm(rotada ? alto : ancho);
            distribucion.setAltoFinalMm(rotada ? ancho : alto);
            distribucion.setRotada(rotada);
            if (colocarPieza(distribucion, unidad, anchoTablero, altoTablero)) {
                return true;
            }
        }
        return false;
    }

    List<DistribucionPieza> prepararPiezas(
            List<Pieza> piezas,
            BigDecimal anchoTablero,
            BigDecimal altoTablero
    ) {
        List<DistribucionPieza> distribuciones = new ArrayList<>();

        for (Pieza pieza : piezas) {
            BigDecimal ancho = pieza.getAnchoMm();
            BigDecimal alto = pieza.getAltoMm();

            boolean cabeOriginal = cabe(
                    ancho, alto, anchoTablero, altoTablero
            );

            boolean cabeRotada = Boolean.TRUE.equals(
                    pieza.getRotacionPermitida()
            ) && cabe(alto, ancho, anchoTablero, altoTablero);

            if (!cabeOriginal && !cabeRotada) {
                return null;
            }

            boolean rotada = cabeRotada
                    && (!cabeOriginal || alto.compareTo(ancho) > 0);

            for (int i = 1; i <= pieza.getCantidad(); i++) {
                DistribucionPieza distribucion = new DistribucionPieza();

                distribucion.setPieza(pieza);
                distribucion.setNumeroUnidad(i);
                distribucion.setAnchoFinalMm(rotada ? alto : ancho);
                distribucion.setAltoFinalMm(rotada ? ancho : alto);
                distribucion.setRotada(rotada);

                distribuciones.add(distribucion);
            }
        }

        distribuciones.sort(
                Comparator.comparing(
                        DistribucionPieza::getAltoFinalMm
                ).reversed().thenComparing(
                        DistribucionPieza::getAnchoFinalMm,
                        Comparator.reverseOrder()
                )
        );

        return distribuciones;
    }

    boolean colocarPieza(
            DistribucionPieza pieza,
            UnidadTableroOptimizacion unidad,
            BigDecimal anchoTablero,
            BigDecimal altoTablero
    ) {
        List<DistribucionPieza> distribuciones = unidad.getDistribuciones();

        BigDecimal ancho = pieza.getAnchoFinalMm();
        BigDecimal alto = pieza.getAltoFinalMm();

        List<BigDecimal> filas = distribuciones.stream()
                .map(DistribucionPieza::getPosicionYmm)
                .distinct()
                .sorted()
                .toList();

        for (BigDecimal y : filas) {
            List<DistribucionPieza> fila = distribuciones.stream()
                    .filter(distribucion ->
                            distribucion.getPosicionYmm().compareTo(y) == 0)
                    .toList();

            BigDecimal altoFila = fila.stream()
                    .map(DistribucionPieza::getAltoFinalMm)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);

            BigDecimal x = fila.stream()
                    .map(distribucion -> distribucion.getPosicionXmm()
                            .add(distribucion.getAnchoFinalMm()))
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO)
                    .add(GROSOR_SIERRA_MM);

            if (alto.compareTo(altoFila) <= 0
                    && x.add(ancho).compareTo(anchoTablero) <= 0
                    && y.add(alto).compareTo(altoTablero) <= 0) {

                asignarPosicion(pieza, unidad, x, y);

                return true;
            }
        }

        BigDecimal y = distribuciones.isEmpty()
                ? BigDecimal.ZERO
                : distribuciones.stream()
                        .map(distribucion -> distribucion.getPosicionYmm()
                                .add(distribucion.getAltoFinalMm()))
                        .max(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO)
                        .add(GROSOR_SIERRA_MM);

        if (ancho.compareTo(anchoTablero) <= 0
                && y.add(alto).compareTo(altoTablero) <= 0) {

            asignarPosicion(pieza, unidad, BigDecimal.ZERO, y);

            return true;
        }

        return false;
    }

    private void asignarPosicion(
            DistribucionPieza pieza,
            UnidadTableroOptimizacion unidad,
            BigDecimal x,
            BigDecimal y
    ) {
        pieza.setUnidadTablero(unidad);
        pieza.setPosicionXmm(x);
        pieza.setPosicionYmm(y);
        pieza.setOrdenDibujo(unidad.getDistribuciones().size() + 1);

        unidad.getDistribuciones().add(pieza);
    }

    private boolean cabe(
            BigDecimal ancho,
            BigDecimal alto,
            BigDecimal anchoTablero,
            BigDecimal altoTablero
    ) {
        return ancho.compareTo(anchoTablero) <= 0
                && alto.compareTo(altoTablero) <= 0;
    }
}