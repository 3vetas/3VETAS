package com.api.tresvetas.pedidos.service;

import com.api.tresvetas.catalogo.entity.Formato;
import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.common.exception.base.ConflictException;
import com.api.tresvetas.common.exception.base.NotFoundException;
import com.api.tresvetas.optimizaciones.entity.DetalleOptimizacion;
import com.api.tresvetas.optimizaciones.entity.DistribucionPieza;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.optimizaciones.repository.OptimizacionRepository;
import com.api.tresvetas.proyectos.entity.Proyecto;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Valida que las optimizaciones seleccionadas pertenezcan al proyecto y que sus distribuciones de piezas respeten compatibilidad, dimensiones y separación de corte.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class ValidadorPedido {

    private static final BigDecimal GROSOR_SIERRA_MM = BigDecimal.valueOf(4);

    private final OptimizacionRepository optimizacionRepository;

    /**
     * Ejecuta la operación obtenerOptimizaciones definida por este componente.
     * @param proyecto parámetro de la operación
     * @param ids parámetro de la operación
     * @return resultado de la operación
     */
    public List<Optimizacion> obtenerOptimizaciones(
            Proyecto proyecto, List<Integer> ids) {

        Set<Integer> grupos = new HashSet<>();
        List<Optimizacion> optimizaciones = new ArrayList<>();

        for (Integer id : ids) {
            Optimizacion optimizacion = optimizacionRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException(
                            "Optimización no encontrada: " + id));

            if (!optimizacion.getTableroProyecto().getProyecto()
                    .getId().equals(proyecto.getId())) {

                throw new ConflictException(
                        "La optimización no pertenece al proyecto");
            }

            if (!grupos.add(optimizacion.getTableroProyecto().getId())) {
                throw new ConflictException(
                        "Solo se permite una optimización por grupo");
            }

            optimizaciones.add(optimizacion);
        }

        if (grupos.size() != proyecto.getTableros().size()
                || grupos.isEmpty()) {

            throw new ConflictException(
                    "Debe seleccionarse una optimización por cada grupo");
        }

        return optimizaciones;
    }

    /**
     * Ejecuta la operación comprobarOptimizaciones definida por este componente.
     * @param optimizaciones parámetro de la operación
     * @return resultado de la operación
     */
    public String comprobarOptimizaciones(
            List<Optimizacion> optimizaciones) {

        for (Optimizacion optimizacion : optimizaciones) {
            String incidencia = comprobarOptimizacion(optimizacion);

            if (incidencia != null) {
                return incidencia;
            }
        }

        return null;
    }

    private String comprobarOptimizacion(Optimizacion optimizacion) {
        if (optimizacion.getDetalles().isEmpty()) {
            return "La optimización " + optimizacion.getId()
                    + " no contiene tableros";
        }

        TableroProyecto grupo = optimizacion.getTableroProyecto();

        Map<Integer, Set<Integer>> unidadesPieza = new HashMap<>();

        for (DetalleOptimizacion detalle : optimizacion.getDetalles()) {
            String incidencia = comprobarDetalle(
                    detalle, grupo, unidadesPieza);

            if (incidencia != null) {
                return incidencia;
            }
        }

        for (var pieza : grupo.getPiezas()) {
            int cantidad = unidadesPieza
                    .getOrDefault(pieza.getId(), Set.of()).size();

            if (cantidad != pieza.getCantidad()) {
                return "La distribución no contiene todas las piezas requeridas";
            }
        }

        return null;
    }

    private String comprobarDetalle(
            DetalleOptimizacion detalle,
            TableroProyecto grupo,
            Map<Integer, Set<Integer>> unidadesPieza) {

        if (detalle.getCantidad() <= 0
                || detalle.getUnidades().size() != detalle.getCantidad()) {

            return "Cantidad de tableros incorrecta";
        }

        Tablero tablero = detalle.getTablero();

        if (!esCompatible(tablero, grupo)) {
            return "El tablero " + tablero.getReferencia()
                    + " no es compatible con el grupo";
        }

        Set<Integer> numerosTablero = new HashSet<>();

        for (var unidad : detalle.getUnidades()) {
            Integer numero = unidad.getNumeroTablero();

            if (numero == null
                    || numero < 1
                    || numero > detalle.getCantidad()
                    || !numerosTablero.add(numero)) {

                return "La numeración de los tableros es incorrecta";
            }

            List<DistribucionPieza> distribuciones =
                    unidad.getDistribuciones();

            if (distribuciones.isEmpty()) {
                return "Existe un tablero sin distribución de piezas";
            }

            for (DistribucionPieza distribucion : distribuciones) {
                String incidencia = comprobarDistribucion(
                        distribucion, grupo, tablero.getFormato(),
                        unidadesPieza);

                if (incidencia != null) {
                    return incidencia;
                }
            }

            if (!respetanSeparacion(distribuciones)) {
                return "La distribución contiene piezas solapadas "
                        + "o sin separación suficiente para el corte";
            }
        }

        return null;
    }

    private String comprobarDistribucion(
            DistribucionPieza distribucion,
            TableroProyecto grupo,
            Formato formato,
            Map<Integer, Set<Integer>> unidadesPieza) {

        var pieza = distribucion.getPieza();

        if (!pieza.getTableroProyecto().getId().equals(grupo.getId())) {
            return "La distribución contiene piezas ajenas al grupo";
        }

        boolean rotada = Boolean.TRUE.equals(distribucion.getRotada());

        if (rotada && !Boolean.TRUE.equals(pieza.getRotacionPermitida())) {
            return "La rotación de una pieza no está permitida";
        }

        BigDecimal ancho = rotada
                ? pieza.getAltoMm() : pieza.getAnchoMm();

        BigDecimal alto = rotada
                ? pieza.getAnchoMm() : pieza.getAltoMm();

        if (ancho.signum() <= 0
                || alto.signum() <= 0
                || ancho.compareTo(distribucion.getAnchoFinalMm()) != 0
                || alto.compareTo(distribucion.getAltoFinalMm()) != 0) {

            return "Las dimensiones de una pieza son incorrectas";
        }

        if (distribucion.getPosicionXmm().signum() < 0
                || distribucion.getPosicionYmm().signum() < 0
                || distribucion.getPosicionXmm().add(ancho)
                        .compareTo(formato.getAnchoMm()) > 0
                || distribucion.getPosicionYmm().add(alto)
                        .compareTo(formato.getAltoMm()) > 0) {

            return "Una pieza excede las dimensiones del tablero";
        }

        Integer numero = distribucion.getNumeroUnidad();

        if (numero == null
                || numero < 1
                || numero > pieza.getCantidad()) {

            return "La numeración de las unidades de pieza es incorrecta";
        }

        Set<Integer> numeros = unidadesPieza.computeIfAbsent(
                pieza.getId(), id -> new HashSet<>());

        if (!numeros.add(numero)) {
            return "La distribución contiene unidades de pieza duplicadas";
        }

        return null;
    }

    private boolean esCompatible(
            Tablero tablero, TableroProyecto grupo) {

        return tablero.getTipoTablero().getId()
                .equals(grupo.getTipoTablero().getId())
                && tablero.getAcabado().getId()
                        .equals(grupo.getAcabado().getId())
                && tablero.getGrosor().getId()
                        .equals(grupo.getGrosor().getId());
    }

    private boolean respetanSeparacion(
            List<DistribucionPieza> distribuciones) {

        for (int i = 0; i < distribuciones.size(); i++) {
            for (int j = i + 1; j < distribuciones.size(); j++) {
                if (!estanSeparadas(
                        distribuciones.get(i), distribuciones.get(j))) {

                    return false;
                }
            }
        }

        return true;
    }

    private boolean estanSeparadas(
            DistribucionPieza primera, DistribucionPieza segunda) {

        BigDecimal derechaPrimera = primera.getPosicionXmm()
                .add(primera.getAnchoFinalMm())
                .add(GROSOR_SIERRA_MM);

        BigDecimal derechaSegunda = segunda.getPosicionXmm()
                .add(segunda.getAnchoFinalMm())
                .add(GROSOR_SIERRA_MM);

        BigDecimal inferiorPrimera = primera.getPosicionYmm()
                .add(primera.getAltoFinalMm())
                .add(GROSOR_SIERRA_MM);

        BigDecimal inferiorSegunda = segunda.getPosicionYmm()
                .add(segunda.getAltoFinalMm())
                .add(GROSOR_SIERRA_MM);

        return derechaPrimera.compareTo(segunda.getPosicionXmm()) <= 0
                || derechaSegunda.compareTo(primera.getPosicionXmm()) <= 0
                || inferiorPrimera.compareTo(segunda.getPosicionYmm()) <= 0
                || inferiorSegunda.compareTo(primera.getPosicionYmm()) <= 0;
    }
}