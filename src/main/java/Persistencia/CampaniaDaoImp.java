package Persistencia;

import jakarta.enterprise.context.RequestScoped;
import Dtos.Campania.ListCampaniaResponseDTO;
import Modelo.Campania;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.TypedQuery;

@RequestScoped
public class CampaniaDaoImp extends GenericDaoImpl<Campania> implements CampaniaDao {

    public CampaniaDaoImp() { super(Campania.class); }

    @Override
    public List<ListCampaniaResponseDTO> findPageToListDTO(String sort, String q, int offset, int size) {
        // Lista blanca: el ORDER BY no admite parámetros y nunca se arma con lo que manda el cliente.
        String orderBy = switch (sort) {
            case "nombre"        -> "c.nombre";
            case "fechaInicio"   -> "c.fechaInicio";
            case "fechaFin"      -> "c.fechaFin";
            case "barrioNombre"  -> "b.nombre";
            case "organizacion"  -> "o.nombre";
            default              -> "c.fechaInicio DESC";
        };
        String jpql = """
            SELECT new Dtos.Campania.ListCampaniaResponseDTO(
                c.id, c.nombre,
                (CASE WHEN :hoy BETWEEN c.fechaInicio AND c.fechaFin THEN true ELSE false END),
                c.fechaInicio, c.fechaFin,
                SIZE(c.jornadas),
                (SELECT COUNT(e) FROM Encuesta e WHERE e.jornada.campania.id = c.id),
                SIZE(c.encuestadores),
                b.nombre, o.nombre)
            FROM Campania c
            LEFT JOIN c.barrio b
            LEFT JOIN c.organizacionSocial o
            WHERE (:q IS NULL OR :q = '' OR
                   LOWER(c.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
                   LOWER(b.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
                   LOWER(o.nombre) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY\s""" + orderBy;
        return em.createQuery(jpql, ListCampaniaResponseDTO.class)
                .setParameter("hoy", LocalDate.now())
                .setParameter("q", q)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }

    public Long count(String q) {
        String jpql = """
      SELECT COUNT(c)
      FROM Campania c
      LEFT JOIN c.barrio b
      LEFT JOIN c.organizacionSocial o
      WHERE (:q IS NULL OR :q = '' OR
             LOWER(c.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
             LOWER(b.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
             LOWER(o.nombre) LIKE LOWER(CONCAT('%', :q, '%')))
    """;
        return em.createQuery(jpql, Long.class)
                .setParameter("q", q)
                .getSingleResult();
    }

    @Override
    public List<Campania> findActiveCampaigns(LocalDate date) {
        // Considera campañas abiertas (fechaFin NULL) como activas
        String jpql = """
            SELECT c
            FROM Campania c
            WHERE c.fechaInicio <= :d
              AND (c.fechaFin IS NULL OR :d <= c.fechaFin)
            """;
        TypedQuery<Campania> query = em.createQuery(jpql, Campania.class);
        query.setParameter("d", date);
        return query.getResultList();
    }

    @Override
    public List<Campania> findByName(String partialName) {
        String jpql = """
            SELECT c
            FROM Campania c
            WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :name, '%'))
            """;
        return em.createQuery(jpql, Campania.class)
                .setParameter("name", partialName)
                .getResultList();
    }

    @Override
    public List<Campania> findByOrganization(Long organizationId) {
        // Ajustado a c.organizacion (no organizacionSocial)
        String jpql = "SELECT c FROM Campania c WHERE c.organizacionSocial.id = :orgId";
        return em.createQuery(jpql, Campania.class)
                .setParameter("orgId", organizationId)
                .getResultList();
    }

    @Override
    public List<Campania> findByNeighborhood(Long neighborhoodId) {
        // Adaptado al modelo: Campania -> Zona -> Barrio
        // Si tu Campania tiene ManyToOne Zona (c.zona), filtramos por BARRIO:
        String jpql = """
            SELECT c
            FROM Campania c
            WHERE c.barrio.id = :barrioId
            """;
        return em.createQuery(jpql, Campania.class)
                .setParameter("barrioId", neighborhoodId)
                .getResultList();
    }

    @Override
    public List<Campania> findWithSurveyors() {
        // Mantengo la consulta tal cual si existe la relación c.encuestadores
        // (si no existe en tu Entity, quitá este método o ajustalo al modelo real)
        String jpql = "SELECT DISTINCT c FROM Campania c JOIN c.encuestadores e";
        return em.createQuery(jpql, Campania.class).getResultList();
    }

    @Override
    public Long countCampaigns() {
        String jpql = "SELECT COUNT(c) FROM Campania c";
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

}

