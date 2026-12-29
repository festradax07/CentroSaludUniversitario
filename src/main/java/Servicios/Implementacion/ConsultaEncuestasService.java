package Servicios.Implementacion;

import Dtos.Encuesta.EstadisticasDTO;
import Dtos.Encuesta.EstadisticasDTO.Conteo;
import Dtos.Encuesta.EstadisticasDTO.PorZona;
import Dtos.Encuesta.MapaEncuestasDTO;
import Dtos.Encuesta.MapaEncuestasDTO.Celda;
import Dtos.Encuesta.PersonaEncuestadaDTO;
import Dtos.Usuario.PageResponse;
import Modelo.Encuesta;
import Modelo.GeoPoint;
import Persistencia.ConsultaEncuestasDao;
import Dtos.Encuesta.FiltroEncuestas;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Lo que ve el Personal de Salud: tabla, mapa y gráficos con los mismos filtros. Solo lee. */
@RequestScoped
public class ConsultaEncuestasService {

    /** Celdas por grado: 1000 da celdas de 0,001 grados, unos 111 x 91 metros en La Plata (cerca de una manzana). */
    private static final int CELDAS_POR_GRADO = 1000;

    @Inject
    private ConsultaEncuestasDao dao;

    public PageResponse<PersonaEncuestadaDTO> personas(FiltroEncuestas f, int page, int size) {
        page = Math.max(page, 0);
        size = Math.min(size <= 0 ? 20 : size, 100);
        List<PersonaEncuestadaDTO> filas = dao.personas(f, page * size, size).stream().map(p -> {
            Encuesta e = p.getEncuesta();
            return new PersonaEncuestadaDTO(e.getJornada().getFecha(), e.getZona() == null ? null : e.getZona().getNombre(),
                    p.getEdad(), p.getGenero(), Set.copyOf(p.getCoberturaSalud()), Set.copyOf(p.getEnfermedades()),
                    e.getAguaPotable());
        }).toList();
        return new PageResponse<>(filas, dao.contarPersonas(f), page, size);
    }

    public MapaEncuestasDTO mapa(FiltroEncuestas f) {
        Map<List<Long>, Long> porCelda = new HashMap<>();
        long sinUbicacion = 0;
        for (GeoPoint p : dao.ubicaciones(f)) {
            if (p == null) {
                sinUbicacion++;
            } else {
                porCelda.merge(List.of(celda(p.getLatitud()), celda(p.getLongitud())), 1L, Long::sum);
            }
        }
        List<Celda> celdas = porCelda.entrySet().stream().map(c -> new Celda(
                (double) c.getKey().get(0) / CELDAS_POR_GRADO, (double) c.getKey().get(1) / CELDAS_POR_GRADO, c.getValue()))
                // Con un orden propio, la respuesta no revela el orden de carga.
                .sorted(Comparator.comparingDouble(Celda::latitud).thenComparingDouble(Celda::longitud)).toList();
        return new MapaEncuestasDTO(1.0 / CELDAS_POR_GRADO, celdas, sinUbicacion);
    }

    public EstadisticasDTO estadisticas(FiltroEncuestas f) {
        return new EstadisticasDTO(dao.contarViviendas(f), dao.contarPersonas(f), porZona(f),
                conteos(dao.viviendasPorAguaPotable(f)), porEdad(dao.personasPorEdad(f)),
                conteos(dao.personasPorGenero(f)), conteos(dao.personasPorCobertura(f)),
                conteos(dao.personasPorEnfermedad(f)));
    }

    private List<PorZona> porZona(FiltroEncuestas f) {
        Map<Object, Long> personas = new HashMap<>(); // Collectors.toMap no serviría: hay una clave null
        dao.personasPorZona(f).forEach(o -> personas.put(o[0], (Long) o[2]));
        return dao.viviendasPorZona(f).stream()
                .map(o -> new PorZona((Long) o[0], (String) o[1], (Long) o[2], personas.getOrDefault(o[0], 0L)))
                .sorted(Comparator.comparingLong(PorZona::personas).reversed()).toList();
    }

    private static List<Conteo> conteos(List<Object[]> filas) {
        return filas.stream().map(o -> new Conteo(o[0] == null ? null : o[0].toString(), (Long) o[1]))
                .sorted(Comparator.comparingLong(Conteo::cantidad).reversed()).toList();
    }

    /** Los grupos salen siempre todos y en orden, aunque alguno quede en cero. */
    private static List<Conteo> porEdad(List<Object[]> filas) {
        Map<String, Long> grupos = new LinkedHashMap<>();
        for (String g : List.of("0 a 14", "15 a 24", "25 a 44", "45 a 64", "65 o más")) grupos.put(g, 0L);
        long sinDato = 0;
        for (Object[] o : filas) {
            if (o[0] == null) sinDato += (Long) o[1];
            else grupos.merge(grupoDeEdad((Integer) o[0]), (Long) o[1], Long::sum);
        }
        List<Conteo> r = new ArrayList<>(grupos.entrySet().stream()
                .map(g -> new Conteo(g.getKey(), g.getValue())).toList());
        if (sinDato > 0) r.add(new Conteo(null, sinDato));
        return r;
    }

    private static String grupoDeEdad(int edad) {
        if (edad < 15) return "0 a 14";
        if (edad < 25) return "15 a 24";
        if (edad < 45) return "25 a 44";
        if (edad < 65) return "45 a 64";
        return "65 o más";
    }

    private static long celda(double grados) { return (long) Math.floor(grados * CELDAS_POR_GRADO); }
}
