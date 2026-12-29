package Persistencia;

import Modelo.EncuestaPersona;
import Modelo.GeoPoint;
import Dtos.Encuesta.FiltroEncuestas;
import Dtos.Encuesta.FiltroEncuestas.Cobertura;
import Utils.Enums.CoberturaSalud;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RequestScoped
public class ConsultaEncuestasDaoImpl implements ConsultaEncuestasDao {

    private static final Set<CoberturaSalud> CON_COBERTURA =
            Set.of(CoberturaSalud.OS, CoberturaSalud.PREPAGA, CoberturaSalud.PAMI);

    @Inject
    private EntityManager em;

    @Override
    public long contarViviendas(FiltroEncuestas f) {
        return viviendas("SELECT COUNT(e) FROM Encuesta e", "", f, Long.class).getSingleResult();
    }

    @Override
    public long contarPersonas(FiltroEncuestas f) {
        return personas("SELECT COUNT(p) FROM EncuestaPersona p JOIN p.encuesta e", "", f, Long.class).getSingleResult();
    }

    @Override
    public List<EncuestaPersona> personas(FiltroEncuestas f, int desde, int cantidad) {
        return personas("SELECT p FROM EncuestaPersona p JOIN FETCH p.encuesta e", " ORDER BY e.jornada.fecha DESC, p.id",
                f, EncuestaPersona.class).setFirstResult(desde).setMaxResults(cantidad).getResultList();
    }

    @Override
    public List<GeoPoint> ubicaciones(FiltroEncuestas f) {
        return viviendas("SELECT e.coordenadas.latitud, e.coordenadas.longitud FROM Encuesta e", "", f, Object[].class)
                .getResultStream()
                .map(o -> o[0] == null || o[1] == null ? null : new GeoPoint((Double) o[0], (Double) o[1]))
                .toList();
    }

    @Override
    public List<Object[]> viviendasPorZona(FiltroEncuestas f) {
        return viviendas("SELECT z.id, z.nombre, COUNT(e) FROM Encuesta e LEFT JOIN e.zona z",
                " GROUP BY z.id, z.nombre", f, Object[].class).getResultList();
    }

    @Override
    public List<Object[]> personasPorZona(FiltroEncuestas f) {
        return personas("SELECT z.id, z.nombre, COUNT(p) FROM EncuestaPersona p JOIN p.encuesta e LEFT JOIN e.zona z",
                " GROUP BY z.id, z.nombre", f, Object[].class).getResultList();
    }

    @Override
    public List<Object[]> viviendasPorAguaPotable(FiltroEncuestas f) {
        return viviendas("SELECT e.aguaPotable, COUNT(e) FROM Encuesta e", " GROUP BY e.aguaPotable", f, Object[].class)
                .getResultList();
    }

    @Override
    public List<Object[]> personasPorEdad(FiltroEncuestas f) { return agruparPersonas("p.edad", "", f); }

    @Override
    public List<Object[]> personasPorGenero(FiltroEncuestas f) { return agruparPersonas("p.genero", "", f); }

    @Override
    public List<Object[]> personasPorCobertura(FiltroEncuestas f) {
        return agruparPersonas("valor", " LEFT JOIN p.coberturaSalud valor", f);
    }

    @Override
    public List<Object[]> personasPorEnfermedad(FiltroEncuestas f) {
        return agruparPersonas("valor", " LEFT JOIN p.enfermedades valor", f);
    }

    private List<Object[]> agruparPersonas(String campo, String join, FiltroEncuestas f) {
        return personas("SELECT " + campo + ", COUNT(p) FROM EncuestaPersona p JOIN p.encuesta e" + join,
                " GROUP BY " + campo, f, Object[].class).getResultList();
    }

    /** Viviendas que cumplen los filtros propios y, si hay filtros de persona, donde vive alguien que los cumple todos. */
    private <T> TypedQuery<T> viviendas(String select, String fin, FiltroEncuestas f, Class<T> tipo) {
        Map<String, Object> parametros = new HashMap<>();
        List<String> condiciones = deVivienda(f, parametros);
        List<String> dePersona = dePersona(f, parametros);
        if (!dePersona.isEmpty()) {
            condiciones.add("EXISTS (SELECT p.id FROM EncuestaPersona p WHERE p.encuesta = e AND "
                    + String.join(" AND ", dePersona) + ")");
        }
        return crear(select, condiciones, fin, parametros, tipo);
    }

    private <T> TypedQuery<T> personas(String select, String fin, FiltroEncuestas f, Class<T> tipo) {
        Map<String, Object> parametros = new HashMap<>();
        List<String> condiciones = deVivienda(f, parametros);
        condiciones.addAll(dePersona(f, parametros));
        return crear(select, condiciones, fin, parametros, tipo);
    }

    /** El texto de la consulta sale solo de este archivo: los valores del usuario van siempre como parámetros. */
    private <T> TypedQuery<T> crear(String select, List<String> condiciones, String fin,
                                    Map<String, Object> parametros, Class<T> tipo) {
        String where = condiciones.isEmpty() ? "" : " WHERE " + String.join(" AND ", condiciones);
        TypedQuery<T> consulta = em.createQuery(select + where + fin, tipo);
        parametros.forEach(consulta::setParameter);
        return consulta;
    }

    private static List<String> deVivienda(FiltroEncuestas f, Map<String, Object> parametros) {
        List<String> c = new ArrayList<>();
        agregar(c, parametros, "e.jornada.campania.id = :campania", "campania", f.campania);
        agregar(c, parametros, "e.jornada.campania.barrio.id = :barrio", "barrio", f.barrio);
        agregar(c, parametros, "e.zona.id = :zona", "zona", f.zona);
        agregar(c, parametros, "e.jornada.fecha >= :desde", "desde", f.desde);
        agregar(c, parametros, "e.jornada.fecha <= :hasta", "hasta", f.hasta);
        agregar(c, parametros, "e.aguaPotable = :aguaPotable", "aguaPotable", f.aguaPotable);
        return c;
    }

    private static List<String> dePersona(FiltroEncuestas f, Map<String, Object> parametros) {
        List<String> c = new ArrayList<>();
        agregar(c, parametros, "p.edad >= :edadMin", "edadMin", f.edadMin);
        agregar(c, parametros, "p.edad <= :edadMax", "edadMax", f.edadMax);
        agregar(c, parametros, "p.genero = :genero", "genero", f.genero);
        agregar(c, parametros, ":enfermedad MEMBER OF p.enfermedades", "enfermedad", f.enfermedad);
        if (f.cobertura != null) {
            String tieneAlguna = "EXISTS (SELECT q.id FROM EncuestaPersona q JOIN q.coberturaSalud cs WHERE q = p AND cs IN :conCobertura)";
            parametros.put("conCobertura", CON_COBERTURA);
            if (f.cobertura == Cobertura.CON) {
                c.add(tieneAlguna);
            } else {
                // Quien no contestó no se cuenta como "sin cobertura".
                c.add("NOT " + tieneAlguna);
                agregar(c, parametros, ":publico MEMBER OF p.coberturaSalud", "publico", CoberturaSalud.PUBLICO);
            }
        }
        return c;
    }

    private static void agregar(List<String> condiciones, Map<String, Object> parametros,
                                String condicion, String nombre, Object valor) {
        if (valor == null) return;
        condiciones.add(condicion);
        parametros.put(nombre, valor);
    }
}
