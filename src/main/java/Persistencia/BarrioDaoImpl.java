package Persistencia;

import jakarta.enterprise.context.RequestScoped;
import Modelo.Barrio;
import jakarta.persistence.TypedQuery;

import java.util.List;

@RequestScoped
public class BarrioDaoImpl extends GenericDaoImpl<Barrio> implements BarrioDao{

    public BarrioDaoImpl() { super(Barrio.class); }

    @Override
    public List<Barrio> findByName(String partialName) {
        String jpql = "SELECT b FROM Barrio b WHERE LOWER(b.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))";
        TypedQuery<Barrio> query = em.createQuery(jpql, Barrio.class);
        query.setParameter("nombre", partialName);
        return query.getResultList();
    }

    @Override
    public Long countNeighborhoods() {
        String jpql = "SELECT COUNT(b) FROM Barrio b";
        return em.createQuery(jpql, Long.class).getSingleResult();
    }

}
