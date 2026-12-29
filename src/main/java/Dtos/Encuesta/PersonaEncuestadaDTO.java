package Dtos.Encuesta;

import Utils.Enums.CoberturaSalud;
import Utils.Enums.Enfermedad;
import Utils.Enums.Genero;

import java.time.LocalDate;
import java.util.Set;

/** Fila de la tabla de encuestas. No lleva coordenadas ni identificadores de la vivienda. */
public record PersonaEncuestadaDTO(LocalDate fecha, String zona, Integer edad, Genero genero,
                                   Set<CoberturaSalud> cobertura, Set<Enfermedad> enfermedades, Boolean aguaPotable) {}
