package Dtos;

/** Referencia mínima a otra entidad, para no serializar el objeto completo. */
public record ReferenciaDTO(Long id, String nombre) {}
