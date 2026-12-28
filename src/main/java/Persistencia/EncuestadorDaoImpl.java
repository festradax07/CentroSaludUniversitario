package Persistencia;

import jakarta.enterprise.context.RequestScoped;
import Modelo.Encuestador;

import java.util.List;

@RequestScoped
public class EncuestadorDaoImpl extends GenericDaoImpl<Encuestador> implements EncuestadorDao{

    public EncuestadorDaoImpl() { super(Encuestador.class); }

    @Override
    public boolean existsByDni(Long dni, Long exceptoId) {
        return em.createQuery("SELECT COUNT(e) FROM Encuestador e WHERE e.dni = :dni AND (:id IS NULL OR e.id <> :id)", Long.class)
                .setParameter("dni", dni).setParameter("id", exceptoId).getSingleResult() > 0;
    }

}
