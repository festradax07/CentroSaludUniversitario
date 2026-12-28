package Persistencia;

import Modelo.Zona;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.TypedQuery;

import java.util.List;

@RequestScoped
public class ZonaDaoImpl extends GenericDaoImpl<Zona> implements ZonaDao{

    public ZonaDaoImpl() { super(Zona.class); }

    @Override
    public List<Zona> findByNombre(String name) {
        String jpql = "SELECT z FROM Zona z WHERE LOWER(z.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))";
        TypedQuery<Zona> query = em.createQuery(jpql, Zona.class);
        query.setParameter("nombre", name);
        return query.getResultList();
    }

}
