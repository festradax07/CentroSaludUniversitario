package Persistencia;

import Dtos.Usuario.ListUsuarioResponseDTO;
import Modelo.Usuario;
import Utils.mappers.UsuarioMapper;
import jakarta.enterprise.context.RequestScoped;

import java.util.List;
import java.util.Optional;

@RequestScoped
public class UsuarioDaoImpl extends GenericDaoImpl<Usuario> implements UsuarioDao {

    public UsuarioDaoImpl() { super(Usuario.class); }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        List<Usuario> r = em.createQuery("SELECT u FROM Usuario u WHERE u.username = :x", Usuario.class)
                .setParameter("x", username)
                .setMaxResults(1)
                .getResultList();
        return r.stream().findFirst();
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        List<Usuario> r = em.createQuery("SELECT u FROM Usuario u WHERE u.email = :x", Usuario.class)
                .setParameter("x", email)
                .setMaxResults(1)
                .getResultList();
        return r.stream().findFirst();
    }

    @Override
    public Optional<Usuario> findByDni(Long dni) {
        List<Usuario> r = em.createQuery("SELECT u FROM Usuario u WHERE u.dni = :x", Usuario.class)
                .setParameter("x", dni)
                .setMaxResults(1)
                .getResultList();
        return r.stream().findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        Long c = em.createQuery("SELECT COUNT(u.id) FROM Usuario u WHERE u.username = :x", Long.class)
                .setParameter("x", username)
                .getSingleResult();
        return c > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        Long c = em.createQuery("SELECT COUNT(u.id) FROM Usuario u WHERE u.email = :x", Long.class)
                .setParameter("x", email)
                .getSingleResult();
        return c > 0;
    }

    @Override
    public boolean existsByDni(Long dni) {
        Long c = em.createQuery("SELECT COUNT(u.id) FROM Usuario u WHERE u.dni = :x", Long.class)
                .setParameter("x", dni)
                .getSingleResult();
        return c > 0;
    }

    @Override
    public Optional<Usuario> findByIdentity(String identity) {
        // intenta email, si no username
        Optional<Usuario> byEmail = findByEmail(identity);
        return byEmail.isPresent() ? byEmail : findByUsername(identity);
    }

    @Override
    public void habilitarUsuario(Long id) {
        em.createQuery("UPDATE Usuario u SET u.enabled = true WHERE u.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }

    @Override
    public void deshabilitarUsuario(Long id) {
        em.createQuery("UPDATE Usuario u SET u.enabled = false WHERE u.id = :id")
                .setParameter("id", id)
                .executeUpdate();
    }

    @Override
    public List<ListUsuarioResponseDTO> findPageToListDTO(String sort, String q, int offset, int size) {
        // Lista blanca: el ORDER BY no admite parámetros y nunca se arma con lo que manda el cliente.
        String orderBy = switch (sort) {
            case "username" -> "u.username";
            case "email" -> "u.email";
            default -> "u.id";
        };
        String jpql = """
            SELECT u FROM Usuario u
            WHERE (:q IS NULL OR :q = '' OR
                   LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%')) OR
                   LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY\s""" + orderBy;
        return em.createQuery(jpql, Usuario.class)
                .setParameter("q", q)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList().stream().map(UsuarioMapper::toList).toList();
    }

    @Override
    public long count(String q) {
        Long c = em.createQuery("""
            SELECT COUNT(u.id)
            FROM Usuario u
            WHERE (:q IS NULL OR :q = '' OR
                   LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%')) OR
                   LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')))
        """, Long.class)
                .setParameter("q", q)
                .getSingleResult();
        return c;
    }

}

