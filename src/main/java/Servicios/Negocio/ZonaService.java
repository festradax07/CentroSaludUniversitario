package Servicios.Negocio;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import Modelo.Zona;
import Persistencia.ZonaDao;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@RequestScoped
@Transactional
public class ZonaService {
    @Inject
    private ZonaDao zonaDao;
    public void crearZona(Zona zona) {
        zonaDao.save(zona);
    }
    public Zona buscarZonaPorId(Long id) {
        return zonaDao.findById(id).orElseThrow(() -> new NotFoundException("Zona no encontrada"));
    }
    public List<Zona> buscarZonasPorNombre(String nombre) {
        return zonaDao.findByNombre(nombre);
    }
    public List<Zona> listarZonas() {
        return zonaDao.findAll();
    }
    public void actualizarZona(Zona zona) {
        buscarZonaPorId(zona.getId()); // 404 si no existe
        zonaDao.update(zona);
    }
    public void eliminarZonaPorId(Long id) {
        zonaDao.deleteById(id);
    }
    public void eliminarZona(Zona zona) {
        zonaDao.delete(zona);
    }

}
