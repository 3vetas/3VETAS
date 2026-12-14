package com.api.tresvetas.optimizaciones.service;

import com.api.tresvetas.catalogo.entity.Tablero;
import com.api.tresvetas.optimizaciones.entity.DetalleOptimizacion;
import com.api.tresvetas.optimizaciones.entity.DistribucionPieza;
import com.api.tresvetas.optimizaciones.entity.Optimizacion;
import com.api.tresvetas.optimizaciones.entity.UnidadTableroOptimizacion;
import com.api.tresvetas.optimizaciones.mapper.OptimizacionMapper;
import com.api.tresvetas.proyectos.entity.Pieza;
import com.api.tresvetas.proyectos.entity.TableroProyecto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Calcula alternativas de distribución de piezas en tableros disponibles y selecciona las alternativas resultantes según su aprovechamiento y coste.
 *
 * @author Jabier Zurro Aduriz
 */
@Component
@RequiredArgsConstructor
public class CalculadorOptimizacion {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final int MAX_ALTERNATIVAS = 3;

    private final OptimizacionMapper optimizacionMapper;
    private final DistribuidorPiezas distribuidorPiezas;

    /**
     * Ejecuta la operación calcularAlternativas definida por este componente.
     * @param tableroProyecto parámetro de la operación
     * @param tableros parámetro de la operación
     * @return resultado de la operación
     */
    public List<Optimizacion> calcularAlternativas(
        TableroProyecto tableroProyecto,
        List<Tablero> tableros
    ) {
        if (tableroProyecto.getPiezas().isEmpty()) {
            return List.of();
        }

        List<Optimizacion> alternativas = new ArrayList<>();

        for (Tablero tablero : tableros) {
            Optimizacion alternativa = calcularOptimizacion(
                    tableroProyecto,
                    tablero
            );

            if (alternativa != null) {
                alternativas.add(alternativa);
            }
        }

        BigDecimal menorCosteIndividual = alternativas.stream()
                .map(Optimizacion::getCosteEstimado)
                .min(BigDecimal::compareTo)
                .orElse(null);

        BigDecimal mayorAprovechamientoIndividual = alternativas.stream()
                .map(Optimizacion::getPorcentajeAprovechamiento)
                .max(BigDecimal::compareTo)
                .orElse(null);

        if (tableros.size() > 1) {
            Comparator<Tablero> porSuperficie = Comparator.comparing(
                    this::calcularSuperficieTablero);
            Comparator<Tablero> porPrecio = Comparator.comparing(
                    Tablero::getPrecioTablero);

            for (Comparator<Tablero> criterio : List.of(
                    porSuperficie.thenComparing(porPrecio),
                    porPrecio.thenComparing(porSuperficie),
                    porSuperficie.reversed().thenComparing(porPrecio))) {
                Optimizacion mixta = calcularMixta(tableroProyecto,
                        tableros.stream().sorted(criterio
                                .thenComparing(Tablero::getId)).toList());

                if (mixta != null && (
                        menorCosteIndividual == null
                        || mixta.getCosteEstimado()
                                .compareTo(menorCosteIndividual) < 0
                        || mixta.getPorcentajeAprovechamiento()
                                .compareTo(mayorAprovechamientoIndividual) > 0)) {
                    alternativas.add(mixta);
                }
            }
        }

        Map<Map<Integer, Integer>, Optimizacion> unicas = new LinkedHashMap<>();
        for (Optimizacion alternativa : alternativas) {
            Map<Integer, Integer> cantidades = new TreeMap<>();
            for (DetalleOptimizacion detalle : alternativa.getDetalles()) {
                cantidades.put(detalle.getTablero().getId(), detalle.getCantidad());
            }
            unicas.putIfAbsent(cantidades, alternativa);
        }

        return unicas.isEmpty() ? List.of()
                : seleccionarAlternativas(new ArrayList<>(unicas.values()));
    }

    private BigDecimal calcularSuperficieTablero(Tablero tablero) {
        return tablero.getFormato().getAnchoMm()
                .multiply(tablero.getFormato().getAltoMm());
    }

    private Optimizacion calcularMixta(
            TableroProyecto tableroProyecto, List<Tablero> tableros
    ) {
        List<DistribucionPieza> pendientes = new ArrayList<>();
        for (Pieza pieza : tableroProyecto.getPiezas()) {
            for (int i = 1; i <= pieza.getCantidad(); i++) {
                DistribucionPieza distribucion = new DistribucionPieza();
                distribucion.setPieza(pieza);
                distribucion.setNumeroUnidad(i);
                pendientes.add(distribucion);
            }
        }

        pendientes.sort(Comparator.comparing(
                (DistribucionPieza d) -> d.getPieza().getAnchoMm()
                        .multiply(d.getPieza().getAltoMm())).reversed()
                .thenComparing(d -> d.getPieza().getId())
                .thenComparing(DistribucionPieza::getNumeroUnidad));

        Map<Tablero, List<UnidadTableroOptimizacion>> unidades =
                new LinkedHashMap<>();

        for (DistribucionPieza pieza : pendientes) {
            boolean colocada = false;
            for (Tablero tablero : tableros) {
                for (UnidadTableroOptimizacion unidad : unidades.getOrDefault(
                        tablero, List.of())) {
                    if (distribuidorPiezas.colocarConRotacion(pieza, unidad, tablero)) {
                        colocada = true;
                        break;
                    }
                }
                if (colocada) {
                    break;
                }
            }

            if (!colocada) {
                for (Tablero tablero : tableros) {
                    List<UnidadTableroOptimizacion> existentes =
                            unidades.computeIfAbsent(tablero, t -> new ArrayList<>());
                    if (existentes.size() >= tablero.getStockActual()) {
                        continue;
                    }
                    UnidadTableroOptimizacion unidad = new UnidadTableroOptimizacion();
                    unidad.setNumeroTablero(existentes.size() + 1);
                    if (distribuidorPiezas.colocarConRotacion(pieza, unidad, tablero)) {
                        existentes.add(unidad);
                        colocada = true;
                        break;
                    }
                }
            }
            if (!colocada) {
                return null;
            }
        }

        unidades.values().removeIf(List::isEmpty);
        if (unidades.size() < 2) {
            return null;
        }

        BigDecimal superficieTotal = BigDecimal.ZERO;
        BigDecimal coste = BigDecimal.ZERO;
        List<DetalleOptimizacion> detalles = new ArrayList<>();
        for (var entrada : unidades.entrySet()) {
            Tablero tablero = entrada.getKey();
            BigDecimal cantidad = BigDecimal.valueOf(entrada.getValue().size());
            BigDecimal subtotal = tablero.getPrecioTablero().multiply(cantidad)
                    .setScale(2, RoundingMode.HALF_UP);
            superficieTotal = superficieTotal.add(
                    calcularSuperficieTablero(tablero).multiply(cantidad));
            coste = coste.add(subtotal);
            DetalleOptimizacion detalle = new DetalleOptimizacion();
            detalle.setTablero(tablero);
            detalle.setCantidad(entrada.getValue().size());
            detalle.setPrecio(subtotal);
            for (UnidadTableroOptimizacion unidad : entrada.getValue()) {
                unidad.setDetalleOptimizacion(detalle);
                detalle.getUnidades().add(unidad);
            }
            detalles.add(detalle);
        }

        BigDecimal utilizada = calcularSuperficieUtilizada(tableroProyecto.getPiezas());
        Optimizacion optimizacion = optimizacionMapper.toEntity(
                tableroProyecto, "Combinación de referencias", utilizada,
                superficieTotal.subtract(utilizada),
                utilizada.multiply(CIEN).divide(superficieTotal, 2, RoundingMode.HALF_UP),
                coste);
        for (DetalleOptimizacion detalle : detalles) {
            detalle.setOptimizacion(optimizacion);
            optimizacion.getDetalles().add(detalle);
        }
        return optimizacion;
    }

    private Optimizacion calcularOptimizacion(
            TableroProyecto tableroProyecto,
            Tablero tablero
    ) {
        BigDecimal anchoTablero = tablero.getFormato().getAnchoMm();
        BigDecimal altoTablero = tablero.getFormato().getAltoMm();

        List<DistribucionPieza> piezas = distribuidorPiezas.prepararPiezas(
                tableroProyecto.getPiezas(),
                anchoTablero,
                altoTablero
        );

        if (piezas == null) {
            return null;
        }

        List<UnidadTableroOptimizacion> unidades = new ArrayList<>();

        for (DistribucionPieza pieza : piezas) {
            boolean colocada = false;

            for (UnidadTableroOptimizacion unidad : unidades) {
                if (distribuidorPiezas.colocarPieza(
                        pieza,
                        unidad,
                        anchoTablero,
                        altoTablero
                )) {
                    colocada = true;
                    break;
                }
            }

            if (!colocada) {
                if (unidades.size() >= tablero.getStockActual()) {
                    return null;
                }

                UnidadTableroOptimizacion unidad =
                        new UnidadTableroOptimizacion();

                unidad.setNumeroTablero(unidades.size() + 1);

                if (!distribuidorPiezas.colocarPieza(
                        pieza,
                        unidad,
                        anchoTablero,
                        altoTablero
                )) {
                    return null;
                }

                unidades.add(unidad);
            }
        }

        BigDecimal cantidad = BigDecimal.valueOf(unidades.size());

        BigDecimal superficieUtilizada = calcularSuperficieUtilizada(
                tableroProyecto.getPiezas()
        );

        BigDecimal superficieTotal = anchoTablero
                .multiply(altoTablero)
                .multiply(cantidad);

        BigDecimal superficieDesperdiciada = superficieTotal
                .subtract(superficieUtilizada);

        BigDecimal porcentajeAprovechamiento = superficieUtilizada
                .multiply(CIEN)
                .divide(superficieTotal, 2, RoundingMode.HALF_UP);

        BigDecimal costeEstimado = tablero.getPrecioTablero()
                .multiply(cantidad)
                .setScale(2, RoundingMode.HALF_UP);

        Optimizacion optimizacion = optimizacionMapper.toEntity(
                tableroProyecto,
                tablero.getReferencia(),
                superficieUtilizada,
                superficieDesperdiciada,
                porcentajeAprovechamiento,
                costeEstimado
        );

        DetalleOptimizacion detalle = new DetalleOptimizacion();

        detalle.setOptimizacion(optimizacion);
        detalle.setTablero(tablero);
        detalle.setCantidad(unidades.size());
        detalle.setPrecio(costeEstimado);

        for (UnidadTableroOptimizacion unidad : unidades) {
            unidad.setDetalleOptimizacion(detalle);
            detalle.getUnidades().add(unidad);
        }

        optimizacion.getDetalles().add(detalle);

        return optimizacion;
    }

    private BigDecimal calcularSuperficieUtilizada(List<Pieza> piezas) {
        return piezas.stream()
                .map(pieza -> pieza.getAnchoMm()
                        .multiply(pieza.getAltoMm())
                        .multiply(BigDecimal.valueOf(pieza.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Optimizacion> seleccionarAlternativas(
        List<Optimizacion> alternativas
    ) {
        alternativas.sort(
                Comparator.comparing(
                        Optimizacion::getPorcentajeAprovechamiento
                ).reversed().thenComparing(
                        Optimizacion::getCosteEstimado
                )
        );

        List<Optimizacion> resultado = new ArrayList<>();

        Optimizacion mayorAprovechamiento = alternativas.getFirst();

        resultado.add(mayorAprovechamiento);

        Optimizacion masEconomica = alternativas.stream()
                .min(
                        Comparator.comparing(
                                Optimizacion::getCosteEstimado
                        ).thenComparing(
                                Optimizacion::getPorcentajeAprovechamiento,
                                Comparator.reverseOrder()
                        )
                )
                .orElseThrow();

        if (!resultado.contains(masEconomica)) {
            resultado.add(masEconomica);
        }

        for (Optimizacion alternativa : alternativas) {
            if (resultado.size() >= MAX_ALTERNATIVAS) {
                break;
            }

            if (!resultado.contains(alternativa)) {
                resultado.add(alternativa);
            }
        }

        resultado.sort(Comparator.comparing(
                Optimizacion::getPorcentajeAprovechamiento).reversed()
                .thenComparing(Optimizacion::getCosteEstimado));

        for (int i = 0; i < resultado.size(); i++) {
            Optimizacion alternativa = resultado.get(i);

            String nombre = alternativa.getDetalles().size() > 1
                    ? "Combinación de referencias " + (i + 1)
                    : alternativa.getNombreOpcion();

            if (alternativa == mayorAprovechamiento) {
                nombre += " - Recomendada - Mayor aprovechamiento";
            }

            if (alternativa == masEconomica) {
                nombre += " - Más económica";
            }

            if (alternativa != mayorAprovechamiento
                    && alternativa != masEconomica) {
                nombre += " - Alternativa adicional";
            }

            alternativa.setNombreOpcion(nombre);
        }

        return resultado;
    }
}