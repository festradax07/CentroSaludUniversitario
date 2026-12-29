package Utils;

import Modelo.Roles;
import Modelo.Usuario;
import Persistencia.UsuarioDao;
import Utils.Session.PasswordService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.context.control.RequestContextController;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Si no hay ningún administrador, crea uno al arrancar con ADMIN_USERNAME, ADMIN_EMAIL y ADMIN_PASSWORD.
 * Sin esto nadie podría entrar por primera vez, porque los usuarios los habilita un administrador.
 */
@ApplicationScoped
public class AdminInicial {

    private static final Logger LOG = Logger.getLogger(AdminInicial.class.getName());

    @Inject
    private RequestContextController contexto;
    @Inject
    private EntityManager em;
    @Inject
    private UsuarioDao usuarioDao;
    @Inject
    private PasswordService passwordService;

    public void alIniciar(@Observes @Initialized(ApplicationScoped.class) Object evento) {
        if (System.getenv("JWT_SECRET") == null) {
            LOG.severe("Falta la variable de entorno JWT_SECRET: nadie va a poder iniciar sesión");
        }
        boolean activado = contexto.activate(); // al arrancar no hay request, y el EntityManager es @RequestScoped
        try {
            if (usuarioDao.existsByRol(Roles.ADMIN)) return;
            String password = System.getenv("ADMIN_PASSWORD");
            if (password == null || password.length() < 8) {
                LOG.warning("No hay administradores. Definí ADMIN_PASSWORD (8 caracteres o más) y reiniciá para crear uno");
                return;
            }
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setApellido("CSU");
            admin.setUsername(System.getenv().getOrDefault("ADMIN_USERNAME", "admin"));
            admin.setEmail(System.getenv().getOrDefault("ADMIN_EMAIL", "admin@csu.local"));
            admin.setPassword(passwordService.hash(password.toCharArray()));
            admin.setRol(Roles.ADMIN);
            admin.setEnabled(true);
            em.getTransaction().begin();
            usuarioDao.save(admin);
            em.getTransaction().commit();
            LOG.info("Se creó el administrador inicial: " + admin.getUsername());
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "No se pudo verificar o crear el administrador inicial", e);
        } finally {
            if (activado) contexto.deactivate();
        }
    }
}
