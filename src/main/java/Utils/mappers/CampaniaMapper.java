package Utils.mappers;

import Dtos.Campania.DetailCampaniaResponseDTO;
import Dtos.ReferenciaDTO;
import Modelo.Campania;
import Modelo.OrganizacionSocial;

public final class CampaniaMapper {
    private CampaniaMapper() {}

    public static DetailCampaniaResponseDTO toDetail(Campania c) {
        OrganizacionSocial org = c.getOrganizacionSocial();
        return new DetailCampaniaResponseDTO(
                c.getId(), c.getNombre(), c.isActiva(), c.getFechaInicio(), c.getFechaFin(),
                new ReferenciaDTO(c.getBarrio().getId(), c.getBarrio().getNombre()),
                org == null ? null : new ReferenciaDTO(org.getId(), org.getNombre()),
                c.getEncuestadores().stream().map(EncuestadorMapper::toReferencia).toList(),
                c.getJornadas().stream().map(JornadaMapper::toDetail).toList()
        );
    }
}
