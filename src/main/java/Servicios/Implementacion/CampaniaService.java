package Servicios.Implementacion;

import Dtos.Campania.CampaniaRequestDTO;
import Dtos.Campania.DetailCampaniaResponseDTO;
import Dtos.Campania.ListCampaniaResponseDTO;
import Dtos.Usuario.PageResponse;
import Modelo.Campania;
import Modelo.Encuestador;
import Persistencia.BarrioDao;
import Persistencia.CampaniaDao;
import Persistencia.EncuestadorDao;
import Persistencia.OrganizacionSocialDao;
import Utils.mappers.CampaniaMapper;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RequestScoped
@Transactional
public class CampaniaService {

    @Inject
    private CampaniaDao campaniaDao;
    @Inject
    private BarrioDao barrioDao;
    @Inject
    private OrganizacionSocialDao organizacionDao;
    @Inject
    private EncuestadorDao encuestadorDao;

    public PageResponse<ListCampaniaResponseDTO> listar(int page, int size, String sort, String q) {
        if (size <= 0) size = 20;
        if (size > 100) size = 100;
        if (page < 0) page = 0;
        return new PageResponse<>(campaniaDao.findPageToListDTO(sort, q, page * size, size),
                campaniaDao.count(q), page, size);
    }

    public DetailCampaniaResponseDTO obtener(Long id) {
        return CampaniaMapper.toDetail(buscar(id));
    }

    public Long crear(CampaniaRequestDTO dto) {
        Campania campania = new Campania();
        aplicar(dto, campania);
        campaniaDao.save(campania);
        return campania.getId();
    }

    public void actualizar(Long id, CampaniaRequestDTO dto) {
        aplicar(dto, buscar(id));
    }

    /** Las jornadas se van con la campaña, pero solo si no tienen encuestas: esos datos no se recuperan. */
    public void eliminar(Long id) {
        Campania campania = buscar(id);
        if (campania.getJornadas().stream().anyMatch(j -> !j.getEncuestas().isEmpty())) {
            throw new WebApplicationException("La campaña tiene encuestas cargadas y no se puede eliminar", 409);
        }
        campaniaDao.delete(campania);
    }

    public List<Campania> buscarCampaniasActivas(LocalDate fecha) { return campaniaDao.findActiveCampaigns(fecha); }

    public List<Campania> buscarPorOrganizacion(Long id) { return campaniaDao.findByOrganization(id); }

    public List<Campania> buscarPorBarrio(Long id) { return campaniaDao.findByNeighborhood(id); }

    private Campania buscar(Long id) {
        return campaniaDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Campaña no encontrada con id " + id));
    }

    private void aplicar(CampaniaRequestDTO dto, Campania c) {
        if (dto.fechaFin().isBefore(dto.fechaInicio())) {
            throw new BadRequestException("La fecha de fin no puede ser anterior a la de inicio");
        }
        if (c.getJornadas().stream().anyMatch(j ->
                j.getFecha().isBefore(dto.fechaInicio()) || j.getFecha().isAfter(dto.fechaFin()))) {
            throw new WebApplicationException("Hay jornadas fuera del nuevo rango de fechas", 409);
        }
        boolean cambiaBarrio = c.getBarrio() != null && !c.getBarrio().getId().equals(dto.barrioId());
        if (cambiaBarrio && c.getJornadas().stream().anyMatch(j -> !j.getZonas().isEmpty())) {
            throw new WebApplicationException("Hay jornadas con zonas del barrio actual", 409);
        }
        c.setNombre(dto.nombre());
        c.setFechaInicio(dto.fechaInicio());
        c.setFechaFin(dto.fechaFin());
        c.setBarrio(barrioDao.findById(dto.barrioId())
                .orElseThrow(() -> new BadRequestException("No existe el barrio " + dto.barrioId())));
        c.setOrganizacionSocial(dto.organizacionSocialId() == null ? null
                : organizacionDao.findById(dto.organizacionSocialId()).orElseThrow(() ->
                new BadRequestException("No existe la organización social " + dto.organizacionSocialId())));
        if (dto.encuestadorIds() != null) {
            Set<Encuestador> nuevos = new LinkedHashSet<>();
            for (Long id : dto.encuestadorIds()) {
                nuevos.add(encuestadorDao.findById(id)
                        .orElseThrow(() -> new BadRequestException("No existe el encuestador " + id)));
            }
            if (c.getJornadas().stream().anyMatch(j -> !nuevos.containsAll(j.getEncuestadores()))) {
                throw new WebApplicationException("Hay jornadas con encuestadores que quedarían fuera de la campaña", 409);
            }
            c.setEncuestadores(nuevos);
        }
    }
}
