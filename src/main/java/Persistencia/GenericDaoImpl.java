package Persistencia;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones comunes a todos los DAOs. No abre transacciones: eso le toca a la capa
 * de servicios con @Transactional, para que una operación compuesta sea atómica.
 */
public abstract class GenericDaoImpl<T> implements GenericDao<T, Long> {

    @Inject
    protected EntityManager em;

    private final Class<T> clase;

    protected GenericDaoImpl(Class<T> clase) {
        this.clase = clase;
    }

    @Override
    public void save(T entity) { em.persist(entity); }

    @Override
    public Optional<T> findById(Long id) { return Optional.ofNullable(em.find(clase, id)); }

    @Override
    public List<T> findAll() {
        return em.createQuery("SELECT e FROM " + clase.getSimpleName() + " e ORDER BY e.id", clase).getResultList();
    }

    @Override
    public void update(T entity) { em.merge(entity); }

    @Override
    public void delete(T entity) { em.remove(em.contains(entity) ? entity : em.merge(entity)); }

    @Override
    public void deleteById(Long id) { findById(id).ifPresent(this::delete); }

    @Override
    public boolean existsById(Long id) {
        return em.createQuery("SELECT COUNT(e) FROM " + clase.getSimpleName() + " e WHERE e.id = :id", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }
}
