package Utils.mappers;

import Dtos.ReferenciaDTO;
import Modelo.Encuestador;

public final class EncuestadorMapper {
    private EncuestadorMapper() {}

    public static ReferenciaDTO toReferencia(Encuestador e) {
        return new ReferenciaDTO(e.getId(), e.getNombre() + " " + e.getApellido());
    }
}
