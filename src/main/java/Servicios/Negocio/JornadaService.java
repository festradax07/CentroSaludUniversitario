package Servicios.Negocio;

import Dtos.Jornada.DetailJornadaResponseDTO;
import Dtos.Jornada.JornadaRequestDTO;
import Modelo.Campania;
import Modelo.Encuestador;
import Modelo.Encuesta;
import Modelo.Jornada;
import Modelo.Zona;
import Persistencia.CampaniaDao;
import Persistencia.EncuestadorDao;
import Persistencia.JornadaDao;
import Persistencia.ZonaDao;
import Utils.mappers.JornadaMapper;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RequestScoped
@Transactional
public class JornadaService {

    @Inject
    private JornadaDao jornadaDao;
    @Inject
    private CampaniaDao campaniaDao;
    @Inject
    private ZonaDao zonaDao;
    @Inject
    private EncuestadorDao encuestadorDao;

    /** @param campaniaId si es null, lista las jornadas de todas las campañas */
    public List<DetailJornadaResponseDTO> listar(Long campaniaId) {
        List<Jornada> jornadas = campaniaId == null ? jornadaDao.findAll() : jornadaDao.findByCampania(campaniaId);
        return jornadas.stream().map(JornadaMapper::toDetail).toList();
    }

    public DetailJornadaResponseDTO obtener(Long id) {
        return JornadaMapper.toDetail(buscar(id));
    }

    public Long crear(JornadaRequestDTO dto) {
        Jornada jornada = new Jornada();
        Campania campania = campaniaDao.findById(dto.campaniaId())
                .orElseThrow(() -> new BadRequestException("No existe la campaña " + dto.campaniaId()));
        aplicar(dto, jornada, campania);
        campania.addJornada(jornada);
        jornadaDao.save(jornada);
        return jornada.getId();
    }

    public void actualizar(Long id, JornadaRequestDTO dto) {
        Jornada jornada = buscar(id);
        if (!jornada.getCampania().getId().equals(dto.campaniaId())) {
            throw new WebApplicationException("Una jornada no puede cambiar de campaña", 409);
        }
        aplicar(dto, jornada, jornada.getCampania());
    }

    public void eliminar(Long id) {
        Jornada jornada = buscar(id);
        if (!jornada.getEncuestas().isEmpty()) {
            throw new WebApplicationException("La jornada tiene encuestas cargadas y no se puede eliminar", 409);
        }
        // Se saca de la campaña; orphanRemoval se encarga de borrarla.
        jornada.getCampania().getJornadas().remove(jornada);
    }

    /** Encuesta es el lado dueño: addEncuesta setea la FK y el cascade persiste la encuesta y sus personas. */
    public void agregarEncuesta(Long jornadaId, Encuesta encuesta) {
        buscar(jornadaId).addEncuesta(encuesta);
    }

    private Jornada buscar(Long id) {
        return jornadaDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Jornada no encontrada con id " + id));
    }

    private void aplicar(JornadaRequestDTO dto, Jornada j, Campania campania) {
        if (dto.fecha().isBefore(campania.getFechaInicio()) || dto.fecha().isAfter(campania.getFechaFin())) {
            throw new BadRequestException("La fecha de la jornada está fuera del período de la campaña");
        }
        if (dto.horaFin().compareTo(dto.horaInicio()) <= 0) {
            throw new BadRequestException("La hora de fin debe ser posterior a la de inicio");
        }
        j.setFecha(dto.fecha());
        j.setHoraInicio(dto.horaInicio());
        j.setHoraFin(dto.horaFin());

        if (dto.zonaIds() != null) {
            Set<Zona> zonas = new LinkedHashSet<>();
            for (Long id : dto.zonaIds()) {
                zonas.add(zonaDao.findById(id)
                        .filter(z -> z.getBarrio().getId().equals(campania.getBarrio().getId()))
                        .orElseThrow(() -> new BadRequestException("La zona " + id + " no es del barrio de la campaña")));
            }
            j.setZonas(zonas);
        }
        if (dto.encuestadorIds() != null) {
            Set<Encuestador> encuestadores = new LinkedHashSet<>();
            for (Long id : dto.encuestadorIds()) {
                encuestadores.add(campania.getEncuestadores().stream()
                        .filter(e -> e.getId().equals(id)).findFirst()
                        .orElseThrow(() -> new BadRequestException("El encuestador " + id + " no participa de la campaña")));
            }
            j.setEncuestadores(encuestadores);
        }
    }
}
