package Servicios.Implementacion;

import Dtos.Usuario.*;
import Modelo.Roles;
import Modelo.Usuario;
import Persistencia.OrganizacionSocialDao;
import Persistencia.UsuarioDao;
import Servicios.Negocio.IUsuarioService;
import Utils.Session.PasswordService;
import Utils.Session.UsuarioActual;
import Utils.mappers.UsuarioMapper;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@RequestScoped
@Transactional
public class UsuarioService implements IUsuarioService {

    @Inject UsuarioDao usuarioDao;
    @Inject OrganizacionSocialDao organizacionDao;
    @Inject UsuarioActual usuarioActual;
    @Inject
    PasswordService passwordService; // bcrypt (at.favre)

    @Override
    public PageResponse<ListUsuarioResponseDTO> listar(int page, int size, String sort, String q, Boolean habilitado) {
        if (size <= 0) size = 20;
        if (size > 100) size = 100;
        if (page < 0) page = 0;

        int offset = page * size;

        List<ListUsuarioResponseDTO> content = usuarioDao.findPageToListDTO(sort, q, habilitado, offset, size);
        long total = usuarioDao.count(q, habilitado);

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
        Usuario u = UsuarioMapper.fromCreate(dto);
        asignarOrganizacion(u, dto.organizacionSocialId());
        return guardarNuevo(u, dto.password());
    }

    private Long guardarNuevo(Usuario u, String password) {
        if (usuarioDao.existsByEmail(u.getEmail())) {
            throw new WebApplicationException("El email ya está registrado", 409);
        }
        if (usuarioDao.existsByUsername(u.getUsername())) {
            throw new WebApplicationException("El username ya está registrado", 409);
        }
        if (usuarioDao.existsByDni(u.getDni())) {
            throw new WebApplicationException("Ya hay un usuario con ese DNI", 409);
        }
        u.setPassword(passwordService.hash(password.toCharArray()));
        usuarioDao.save(u);
        return u.getId();
    }

    @Override
    public void actualizar(Long id, UpdateUsuarioRequestDTO dto) {
        Usuario u = usuarioDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        if (Boolean.FALSE.equals(dto.enabled()) || (dto.rol() != null && !dto.rol().equals(u.getRol().name()))) {
            impedirSobreSiMismo(id);
        }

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
        impedirSobreSiMismo(id);
        if (!usuarioDao.existsById(id)) {
            throw new NotFoundException("Usuario no encontrado");
        }
        usuarioDao.deleteById(id);
    }

    @Override
    public void registrar(RegistroRequestDTO dto) {
        // La organización de un referente la completa el administrador: sin ella no se lo puede habilitar.
        guardarNuevo(UsuarioMapper.fromRegistro(dto), dto.password());
    }

    /** Evita que un administrador se quede afuera del sistema por error. */
    private void impedirSobreSiMismo(Long id) {
        if (id.equals(usuarioActual.getId())) {
            throw new WebApplicationException("No podés deshabilitar, eliminar ni cambiar el rol de tu propia cuenta", 409);
        }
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
