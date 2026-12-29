package Servicios.Negocio;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import Modelo.Zona;
import Persistencia.EncuestaDao;
import Persistencia.ZonaDao;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@RequestScoped
@Transactional
public class ZonaService {
    @Inject
    private ZonaDao zonaDao;
    @Inject
    private EncuestaDao encuestaDao;
    public void crearZona(Zona zona) {
        zonaDao.save(zona);
        reubicarEncuestas(zona.getBarrio().getId(), null);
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
        Long barrioAnterior = buscarZonaPorId(zona.getId()).getBarrio().getId(); // 404 si no existe
        zonaDao.update(zona);
        reubicarEncuestas(barrioAnterior, null);
        Long barrio = zona.getBarrio().getId();
        if (!barrio.equals(barrioAnterior)) reubicarEncuestas(barrio, null);
    }
    public void eliminarZona(Zona zona) {
        reubicarEncuestas(zona.getBarrio().getId(), zona.getId());
        zonaDao.delete(zona);
    }

    /** Las encuestas guardan su zona: si cambia el dibujo hay que recalcularla, o los conteos por zona quedan viejos. */
    private void reubicarEncuestas(Long barrioId, Long zonaExcluida) {
        List<Zona> zonas = zonaDao.findByBarrio(barrioId).stream().filter(z -> !z.getId().equals(zonaExcluida)).toList();
        encuestaDao.findByBarrio(barrioId).forEach(e -> e.setZona(Zona.buscar(zonas, e.getCoordenadas())));
    }
}
