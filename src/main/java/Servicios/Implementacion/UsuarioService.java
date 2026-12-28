package Servicios.Implementacion;

import Dtos.Usuario.*;
import Modelo.Roles;
import Modelo.Usuario;
import Persistencia.OrganizacionSocialDao;
import Persistencia.UsuarioDao;
import Servicios.Negocio.IUsuarioService;
import Utils.Session.PasswordService;
import Utils.mappers.UsuarioMapper;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;
import java.util.Optional;

@RequestScoped
@Transactional
public class UsuarioService implements IUsuarioService {

    @Inject UsuarioDao usuarioDao;
    @Inject OrganizacionSocialDao organizacionDao;
    @Inject
    PasswordService passwordService; // bcrypt (at.favre)

    @Override
    public PageResponse<ListUsuarioResponseDTO> listar(int page, int size, String sort, String q) {
        if (size <= 0) size = 20;
        if (size > 100) size = 100;
        if (page < 0) page = 0;

        int offset = page * size;

        List<ListUsuarioResponseDTO> content = usuarioDao.findPageToListDTO(sort, q, offset, size);
        long total = usuarioDao.count(q);

        return new PageResponse<>(content, total, page, size);
    }

    @Override
    public DetailUsuarioResponseDTO obtener(Long id) {
        Usuario u = usuarioDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        return UsuarioMapper.toDetail(u);
    }

    @Override
    public Long crear(CreateUsuarioRequestDTO dto) {
        // 409 por unicidad
        if (usuarioDao.existsByEmail(dto.email())) {
            throw new WebApplicationException("El email ya está registrado", 409);
        }
        if (usuarioDao.existsByUsername(dto.username())) {
            throw new WebApplicationException("El username ya está registrado", 409);
        }

        if (usuarioDao.existsByDni(dto.dni())) {
            throw new WebApplicationException("Ya hay un usuario con ese DNI", 409);
        }

        Usuario u = UsuarioMapper.fromCreate(dto);
        asignarOrganizacion(u, dto.organizacionSocialId());

        // Defaults seguros por si vinieran nulos
        if (u.getRol() == null) u.setRol(Roles.VISITANTE);
        if (u.isEnabled() == null) u.setEnabled(false);

        // Password requerida y hasheada SIEMPRE en el service
        if (dto.password() == null || dto.password().isBlank()) {
            throw new BadRequestException("Password requerido");
        }
        u.setPassword(passwordService.hash(dto.password().toCharArray()));

        usuarioDao.save(u);
        return u.getId();
    }

    @Override
    public void actualizar(Long id, UpdateUsuarioRequestDTO dto) {
        Usuario u = usuarioDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        // Unicidad si cambian email/username
        if (dto.email() != null && !dto.email().equalsIgnoreCase(u.getEmail())
                && usuarioDao.existsByEmail(dto.email())) {
            throw new WebApplicationException("El email ya está registrado", 409);
        }
        if (dto.username() != null && !dto.username().equalsIgnoreCase(u.getUsername())
                && usuarioDao.existsByUsername(dto.username())) {
            throw new WebApplicationException("El username ya está registrado", 409);
        }

        // Merge parcial (no pisa con nulls)
        if (dto.dni() != null && !dto.dni().equals(u.getDni()) && usuarioDao.existsByDni(dto.dni())) {
            throw new WebApplicationException("Ya hay un usuario con ese DNI", 409);
        }
        UsuarioMapper.merge(dto, u);
        asignarOrganizacion(u, dto.organizacionSocialId());

        // Password opcional: si viene, validar + hash
        if (dto.password() != null && !dto.password().isBlank()) {
            if (dto.password().length() < 8) {
                throw new BadRequestException("La contraseña debe tener al menos 8 caracteres");
            }
            u.setPassword(passwordService.hash(dto.password().toCharArray()));
        }

        usuarioDao.update(u);
    }

    @Override
    public void eliminar(Long id) {
        if (!usuarioDao.existsById(id)) {
            throw new NotFoundException("Usuario no encontrado");
        }
        usuarioDao.deleteById(id);
    }

    // ---- soporte login ----
    @Override
    public Optional<Usuario> buscarPorEmailOUsername(String identity) {
        return usuarioDao.findByIdentity(identity);
    }

    @Override
    public boolean verificarPassword(Usuario u, char[] raw) {
        return passwordService.verify(u.getPassword(), raw);
    }

    /** Solo un REFERENTE representa a una organización, y para él es obligatoria. */
    private void asignarOrganizacion(Usuario u, Long organizacionId) {
        if (u.getRol() != Roles.REFERENTE) {
            u.setOrganizacionSocial(null);
            return;
        }
        if (organizacionId != null) {
            u.setOrganizacionSocial(organizacionDao.findById(organizacionId)
                    .orElseThrow(() -> new BadRequestException("No existe la organización social " + organizacionId)));
        }
        if (u.getOrganizacionSocial() == null) {
            throw new BadRequestException("Un referente necesita una organización social");
        }
    }
}
