package Servicios.Implementacion;

import Dtos.Usuario.*;
import Modelo.Usuario;
import Persistencia.UsuarioDao;
import Utils.Session.JwtService;
import Utils.Session.PasswordService;
import Utils.Session.UsuarioActual;
import Utils.mappers.UsuarioMapper;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;

@RequestScoped
@Transactional
public class AuthService {

    /** Hash cualquiera, para tardar lo mismo exista o no el usuario y no revelar cuáles existen. */
    private static final String HASH_FALSO = "$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW";

    @Inject
    private UsuarioDao usuarioDao;
    @Inject
    private PasswordService passwordService;
    @Inject
    private JwtService jwtService;
    @Inject
    private UsuarioActual usuarioActual;

    public LoginResponse login(LoginRequestDTO dto) {
        Usuario u = usuarioDao.findByIdentity(dto.identity()).orElse(null);
        boolean correcta = passwordService.verify(u == null ? HASH_FALSO : u.getPassword(), dto.password().toCharArray());
        if (u == null || !correcta) {
            throw new WebApplicationException("Usuario o contraseña incorrectos", 401);
        }
        if (!Boolean.TRUE.equals(u.isEnabled())) {
            throw new WebApplicationException("Tu cuenta todavía no está habilitada", 403);
        }
        return new LoginResponse(jwtService.emitirAccess(u.getId()), jwtService.segundosDeValidez(),
                "Bearer", UsuarioMapper.toDetail(u));
    }

    /** Valida el token y consulta la base, así deshabilitar a alguien o cambiarle el rol rige desde el próximo pedido. */
    public void autenticar(String token) {
        Usuario u;
        try {
            u = usuarioDao.findById(Long.valueOf(jwtService.verificar(token).getSubject())).orElse(null);
        } catch (JWTVerificationException | NumberFormatException e) {
            throw new WebApplicationException("La sesión venció o no es válida", 401);
        }
        if (u == null || !Boolean.TRUE.equals(u.isEnabled())) {
            throw new WebApplicationException("La cuenta no está habilitada", 401);
        }
        usuarioActual.iniciar(u.getId(), u.getRol());
    }

    public DetailUsuarioResponseDTO yo() {
        return UsuarioMapper.toDetail(actual());
    }

    public void cambiarPassword(PasswordChangeRequestDTO dto) {
        Usuario u = actual();
        if (!passwordService.verify(u.getPassword(), dto.oldPassword().toCharArray())) {
            throw new BadRequestException("La contraseña actual no es correcta");
        }
        u.setPassword(passwordService.hash(dto.newPassword().toCharArray()));
    }

    private Usuario actual() {
        return usuarioDao.findById(usuarioActual.getId()).orElseThrow();
    }
}
