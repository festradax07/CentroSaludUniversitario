package Servicios.Implementacion;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.inject.Inject;
import Modelo.Encuestador;
import Persistencia.EncuestadorDao;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@RequestScoped
@Transactional
public class EncuestadorService {

    @Inject
    private EncuestadorDao encuestadorDao;

    public void crearEncuestador(Encuestador encuestador) {
        validarDni(encuestador);
        encuestadorDao.save(encuestador);
    }

    public Encuestador buscarEncuestadorPorId(Long id) {
        return encuestadorDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Encuestador no encontrado"));
    }

    public List<Encuestador> listarEncuestadores() {
        return encuestadorDao.findAll();
    }

    public void actualizarEncuestador(Encuestador encuestador) {
        buscarEncuestadorPorId(encuestador.getId()); // 404 si no existe
        validarDni(encuestador);
        encuestadorDao.update(encuestador);
    }

    public void eliminarEncuestador(Encuestador encuestador) {
        encuestadorDao.delete(encuestador);
    }

    /** El DNI es único entre encuestadores, no entre todas las personas: alguien puede ser también usuario. */
    private void validarDni(Encuestador e) {
        if (e.getDni() != null && encuestadorDao.existsByDni(e.getDni(), e.getId())) {
            throw new WebApplicationException("Ya hay un encuestador con ese DNI", 409);
        }
    }
}
