package Servicios.Negocio;

import Dtos.Usuario.*;


public interface IUsuarioService {
    PageResponse<ListUsuarioResponseDTO> listar(int page, int size, String sort, String q, Boolean habilitado);
    DetailUsuarioResponseDTO obtener(Long id);                 // lanza 404 si no existe
    Long crear(CreateUsuarioRequestDTO dto);                  // lanza 409 si duplica
    void actualizar(Long id, UpdateUsuarioRequestDTO dto);

    void eliminar(Long id);                            // idempotente o 404, a elección

    void registrar(RegistroRequestDTO dto);                    // alta pública: queda deshabilitado
}

