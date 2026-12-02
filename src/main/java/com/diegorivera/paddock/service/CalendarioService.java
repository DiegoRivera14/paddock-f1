package com.diegorivera.paddock.service;

import com.diegorivera.paddock.model.Carrera;
import com.diegorivera.paddock.model.Circuito;
import com.diegorivera.paddock.model.Resultado;
import com.diegorivera.paddock.repository.CarreraRepository;
import com.diegorivera.paddock.repository.CircuitoRepository;
import com.diegorivera.paddock.repository.ResultadoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Prepara los datos del calendario de la temporada y de la página de cada circuito.
 */
@Service
public class CalendarioService {

    private static final DateTimeFormatter FECHA_CORTA =
            DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.of("es", "ES"));
    private static final DateTimeFormatter FECHA_LARGA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.of("es", "ES"));

    /** Una carrera dentro del calendario. */
    public record CarreraCalendario(int ronda, String nombre, String fecha, String circuitoId,
                                    String circuito, String lugar, String ganador,
                                    String ganadorEscuderia, String color, boolean destacada) {
    }

    /** Lo que pasó en una carrera disputada en un circuito. */
    public record CarreraEnCircuito(int ronda, String nombre, String fecha,
                                    List<ClasificacionService.PuestoPodio> podio,
                                    String pole, String vueltaRapida) {
    }

    /** Todos los datos de la página de un circuito. */
    public record CircuitoDetalle(String id, String nombre, String localidad, String pais,
                                  String coordenadas, String enlaceMapa,
                                  List<CarreraEnCircuito> carreras) {
    }

    private final CarreraRepository carreraRepository;
    private final CircuitoRepository circuitoRepository;
    private final ResultadoRepository resultadoRepository;
    private final int temporada;
    private final int rondaDestacada;

    public CalendarioService(CarreraRepository carreraRepository,
                             CircuitoRepository circuitoRepository,
                             ResultadoRepository resultadoRepository,
                             @Value("${paddock.temporada}") int temporada,
                             @Value("${paddock.demo.ronda:0}") int rondaDestacada) {
        this.carreraRepository = carreraRepository;
        this.circuitoRepository = circuitoRepository;
        this.resultadoRepository = resultadoRepository;
        this.temporada = temporada;
        this.rondaDestacada = rondaDestacada;
    }

    public int temporada() {
        return temporada;
    }

    /** Todas las carreras de la temporada en orden, con el ganador de cada una. */
    @Transactional(readOnly = true)
    public List<CarreraCalendario> calendario() {
        // Ganador de cada carrera: el resultado con posición final 1
        Map<Long, Resultado> ganadores = new HashMap<>();
        for (Resultado r : resultadoRepository.findByCarreraTemporada(temporada)) {
            if (r.getPosicionFinal() != null && r.getPosicionFinal() == 1) {
                ganadores.put(r.getCarrera().getId(), r);
            }
        }

        List<CarreraCalendario> filas = new ArrayList<>();
        for (Carrera c : carreraRepository.findByTemporadaOrderByRonda(temporada)) {
            Circuito circuito = c.getCircuito();
            Resultado ganador = ganadores.get(c.getId());
            filas.add(new CarreraCalendario(c.getRonda(), c.getNombre(), c.getFecha().format(FECHA_CORTA),
                    circuito.getId(), circuito.getNombre(), circuito.getLocalidad() + ", " + circuito.getPais(),
                    ganador == null ? null : ganador.getPiloto().getNombreCompleto(),
                    ganador == null ? null : ClasificacionService.nombreEscuderia(ganador.getEscuderia()),
                    ganador == null ? "#808080" : ClasificacionService.colorEscuderia(ganador.getEscuderia()),
                    c.getRonda() == rondaDestacada));
        }
        return filas;
    }

    /** Detalle de un circuito con las carreras de la temporada que se han corrido en él. */
    @Transactional(readOnly = true)
    public Optional<CircuitoDetalle> circuito(String id) {
        Optional<Circuito> encontrado = circuitoRepository.findById(id);
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        Circuito circuito = encontrado.get();

        List<CarreraEnCircuito> carreras = new ArrayList<>();
        for (Carrera c : carreraRepository.findByCircuitoIdAndTemporadaOrderByRonda(id, temporada)) {
            List<Resultado> resultados = resultadoRepository.findByCarreraIdOrderByPosicionFinal(c.getId());

            List<ClasificacionService.PuestoPodio> podio = resultados.stream()
                    .filter(r -> r.getPosicionFinal() != null && r.getPosicionFinal() <= 3)
                    .sorted(Comparator.comparingInt(Resultado::getPosicionFinal))
                    .map(r -> new ClasificacionService.PuestoPodio(r.getPosicionFinal(),
                            r.getPiloto().getNombreCompleto(),
                            ClasificacionService.nombreEscuderia(r.getEscuderia()),
                            ClasificacionService.colorEscuderia(r.getEscuderia()),
                            r.getPosicionSalida() == 0 ? "pit lane" : r.getPosicionSalida() + "º",
                            ClasificacionService.formatearPuntos(r.getPuntos())))
                    .toList();

            String pole = "–";
            Resultado masRapido = null;
            long mejorTiempo = Long.MAX_VALUE;
            for (Resultado r : resultados) {
                if (r.getPosicionSalida() == 1) {
                    pole = r.getPiloto().getNombreCompleto();
                }
                long tiempo = milisegundos(r.getMejorVuelta());
                if (tiempo < mejorTiempo) {
                    mejorTiempo = tiempo;
                    masRapido = r;
                }
            }
            String vueltaRapida = masRapido == null ? "–"
                    : masRapido.getPiloto().getNombreCompleto() + " (" + masRapido.getMejorVuelta() + ")";

            carreras.add(new CarreraEnCircuito(c.getRonda(), c.getNombre(), c.getFecha().format(FECHA_LARGA),
                    podio, pole, vueltaRapida));
        }

        // Locale.ROOT para que los decimales salgan con punto, como espera la URL del mapa
        String lat = String.format(Locale.ROOT, "%.4f", circuito.getLatitud());
        String lon = String.format(Locale.ROOT, "%.4f", circuito.getLongitud());
        String enlaceMapa = "https://www.openstreetmap.org/?mlat=" + lat + "&mlon=" + lon + "#map=14/" + lat + "/" + lon;

        return Optional.of(new CircuitoDetalle(circuito.getId(), circuito.getNombre(), circuito.getLocalidad(),
                circuito.getPais(), lat + ", " + lon, enlaceMapa, carreras));
    }

    /**
     * Convierte un tiempo de vuelta "1:23.456" en milisegundos para poder compararlo.
     * Si no hay tiempo o no tiene ese formato, devuelve el valor máximo (nunca será la más rápida).
     */
    static long milisegundos(String tiempo) {
        if (tiempo == null || tiempo.isBlank()) {
            return Long.MAX_VALUE;
        }
        try {
            String[] partes = tiempo.split(":");
            double segundos = Double.parseDouble(partes[partes.length - 1]);
            long minutos = partes.length > 1 ? Long.parseLong(partes[0]) : 0;
            return minutos * 60_000 + Math.round(segundos * 1000);
        } catch (NumberFormatException e) {
            return Long.MAX_VALUE;
        }
    }
}
