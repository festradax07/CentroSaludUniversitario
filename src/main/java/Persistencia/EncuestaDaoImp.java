package Persistencia;

import jakarta.enterprise.context.RequestScoped;
import Modelo.Encuesta;
import Utils.Enums.AtencionSalud;
import Utils.Enums.TipoVivienda;

import java.util.Date;
import java.util.List;


import java.time.*;
import java.util.*;

@RequestScoped
public class EncuestaDaoImp extends GenericDaoImpl<Encuesta> implements EncuestaDao {

    public EncuestaDaoImp() { super(Encuesta.class); }

    @Override
    public void saveAll(List<Encuesta> entities) {
        entities.forEach(em::persist);
    }

    // -------- Adaptados a tu entidad --------

    @Override
    public List<Encuesta> findByFechaCreacion(Date fecha) {
        // Rango [00:00, 24:00) del día de 'fecha' (zona sistema)
        LocalDate ld = Instant.ofEpochMilli(fecha.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        Date start = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end   = Date.from(ld.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        String jpql = """
            SELECT e
            FROM Encuesta e
            WHERE e.fechaCreacion >= :start
              AND e.fechaCreacion <  :end
            ORDER BY e.fechaCreacion DESC
            """;
        return em.createQuery(jpql, Encuesta.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    @Override
    public List<Encuesta> findByUuidApi(String uuidApi) {
        // Asegurate de que 'uuidApi' existe en tu Entity Encuesta
        String jpql = "SELECT e FROM Encuesta e WHERE e.uuidApi = :uuidApi";
        return em.createQuery(jpql, Encuesta.class)
                .setParameter("uuidApi", uuidApi)
                .getResultList();
    }

    @Override
    public List<Encuesta> findByTipoVivienda(TipoVivienda tipoVivienda) {
        String jpql = "SELECT e FROM Encuesta e WHERE e.tipoVivienda = :tipo";
        return em.createQuery(jpql, Encuesta.class)
                .setParameter("tipo", tipoVivienda)
                .getResultList();
    }

    @Override
    public Long countByAccesoAgua(Boolean accesoAgua) {
        String jpql = "SELECT COUNT(e) FROM Encuesta e WHERE e.accesoAgua = :v";
        return em.createQuery(jpql, Long.class)
                .setParameter("v", accesoAgua)
                .getSingleResult();
    }

    @Override
    public Long countByAguaPotable(Boolean aguaPotable) {
        String jpql = "SELECT COUNT(e) FROM Encuesta e WHERE e.aguaPotable = :v";
        return em.createQuery(jpql, Long.class)
                .setParameter("v", aguaPotable)
                .getSingleResult();
    }

    // Reemplazo de countByAccesoSalud(Boolean) por set membership real:
    @Override
    public Long countByAccesoSalud(AtencionSalud tipo) {
        String jpql = "SELECT COUNT(e) FROM Encuesta e WHERE :t MEMBER OF e.atencionSalud";
        return em.createQuery(jpql, Long.class)
                .setParameter("t", tipo)
                .getSingleResult();
    }

    @Override
    public Set<String> findUuidsExistentes(Collection<String> uuids) {
        if (uuids.isEmpty()) return new HashSet<>();
        return new HashSet<>(em.createQuery("SELECT e.uuidApi FROM Encuesta e WHERE e.uuidApi IN :uuids", String.class)
                .setParameter("uuids", uuids).getResultList());
    }

    @Override
    public List<Encuesta> findByBarrio(Long barrioId) {
        return em.createQuery("SELECT e FROM Encuesta e WHERE e.jornada.campania.barrio.id = :id", Encuesta.class)
                .setParameter("id", barrioId).getResultList();
    }
}
