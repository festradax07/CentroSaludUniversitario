package Utils.Session;

import Modelo.Roles;
import jakarta.enterprise.context.RequestScoped;

/** Quién hace el pedido. Lo completa AutenticacionFilter; en los recursos públicos queda vacío. */
@RequestScoped
public class UsuarioActual {
    private Long id;
    private Roles rol;

    public void iniciar(Long id, Roles rol) {
        this.id = id;
        this.rol = rol;
    }

    public Long getId() { return id; }

    public Roles getRol() { return rol; }
}
