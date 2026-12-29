package Persistencia;

import Modelo.Jornada;
import jakarta.enterprise.context.RequestScoped;

import java.time.LocalDate;
import java.util.List;

@RequestScoped
public class JornadaDaoImp extends GenericDaoImpl<Jornada> implements JornadaDao {

    public JornadaDaoImp() { super(Jornada.class); }

    @Override
    public List<Jornada> findByDate(LocalDate fecha) {
        return em.createQuery("SELECT j FROM Jornada j WHERE j.fecha = :fecha", Jornada.class)
                .setParameter("fecha", fecha).getResultList();
    }

    @Override
    public List<Jornada> findByCampania(Long campaniaId) {
        return em.createQuery("SELECT j FROM Jornada j WHERE j.campania.id = :id ORDER BY j.fecha", Jornada.class)
                .setParameter("id", campaniaId).getResultList();
    }
}
