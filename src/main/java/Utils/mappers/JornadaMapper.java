package Utils.mappers;

import Dtos.Jornada.DetailJornadaResponseDTO;
import Dtos.ReferenciaDTO;
import Modelo.Jornada;

public final class JornadaMapper {
    private JornadaMapper() {}

    public static DetailJornadaResponseDTO toDetail(Jornada j) {
        return new DetailJornadaResponseDTO(
                j.getId(),
                new ReferenciaDTO(j.getCampania().getId(), j.getCampania().getNombre()),
                j.getFecha(), j.getHoraInicio(), j.getHoraFin(),
                j.getZonas().stream().map(z -> new ReferenciaDTO(z.getId(), z.getNombre())).toList(),
                j.getEncuestadores().stream().map(EncuestadorMapper::toReferencia).toList(),
                j.getEncuestas().size()
        );
    }
}
