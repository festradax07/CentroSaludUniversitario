package Servicios.Implementacion;

import Dtos.Encuesta.ResultadoImportacionDTO;
import Modelo.Campania;
import Modelo.Encuesta;
import Modelo.Jornada;
import Modelo.Zona;
import Persistencia.CampaniaDao;
import Persistencia.EncuestaDao;
import Persistencia.ZonaDao;
import Utils.ETL.ExtractorEncuesta;
import Utils.ETL.ExtractorEncuestaPersonas;
import Utils.ETL.TransformerEncuesta;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Importa los CSV de Epicollect sobre una campaña. Todo va en una transacción: si algo falla, no queda nada a medias. */
@RequestScoped
@Transactional
public class ImportacionService {

    /** Epicollect exporta en UTC: una encuesta de las 21:01 figura con la fecha del día siguiente. */
    private static final ZoneId ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    @Inject
    private CampaniaDao campaniaDao;
    @Inject
    private EncuestaDao encuestaDao;
    @Inject
    private ZonaDao zonaDao;

    public ResultadoImportacionDTO importar(Long campaniaId, InputStream viviendas, InputStream personas) {
        Campania campania = campaniaDao.findById(campaniaId)
                .orElseThrow(() -> new NotFoundException("Campaña no encontrada con id " + campaniaId));

        List<Encuesta> leidas;
        List<Encuesta> validas;
        try {
            leidas = new ExtractorEncuesta().extract(viviendas);
            validas = new TransformerEncuesta(new ExtractorEncuestaPersonas().extract(personas)).transform(leidas);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(e.getMessage(), e);
        }

        Set<String> vistas = encuestaDao.findUuidsExistentes(validas.stream().map(Encuesta::getUuidApi).toList());
        List<Zona> zonas = zonaDao.findByBarrio(campania.getBarrio().getId());
        Map<LocalDate, Integer> sinJornada = new TreeMap<>();
        int importadas = 0, personasImportadas = 0, repetidas = 0, sinZona = 0;

        for (Encuesta encuesta : validas) {
            if (vistas.contains(encuesta.getUuidApi())) {
                repetidas++;
                continue;
            }
            LocalDateTime momento = LocalDateTime.ofInstant(encuesta.getFechaCreacion().toInstant(), ARGENTINA);
            Jornada jornada = buscarJornada(campania, momento);
            if (jornada == null) {
                sinJornada.merge(momento.toLocalDate(), 1, Integer::sum);
                continue;
            }
            vistas.add(encuesta.getUuidApi());
            encuesta.setZona(zonas.stream().filter(z -> z.contiene(encuesta.getCoordenadas())).findFirst().orElse(null));
            if (encuesta.getZona() == null) sinZona++;
            jornada.addEncuesta(encuesta); // setea la FK; el cascade guarda la encuesta y sus personas
            importadas++;
            personasImportadas += encuesta.getPersonas().size();
        }
        return new ResultadoImportacionDTO(leidas.size(), importadas, personasImportadas,
                leidas.size() - validas.size(), repetidas, sinZona,
                sinJornada.entrySet().stream()
                        .map(e -> new ResultadoImportacionDTO.SinJornada(e.getKey(), e.getValue())).toList());
    }

    /** La jornada de ese día. Si hay varias, decide el horario; si no alcanza para decidir, devuelve null. */
    private static Jornada buscarJornada(Campania campania, LocalDateTime momento) {
        List<Jornada> delDia = campania.getJornadas().stream()
                .filter(j -> j.getFecha().equals(momento.toLocalDate())).toList();
        if (delDia.size() <= 1) return delDia.isEmpty() ? null : delDia.get(0);
        String hora = momento.format(HORA);
        List<Jornada> enHorario = delDia.stream()
                .filter(j -> hora.compareTo(j.getHoraInicio()) >= 0 && hora.compareTo(j.getHoraFin()) < 0).toList();
        return enHorario.size() == 1 ? enHorario.get(0) : null;
    }
}
