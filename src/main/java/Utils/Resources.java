package Utils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Produce un EntityManager por request: todos los DAOs de un mismo request comparten
 * la misma instancia (y por lo tanto la misma transacción).
 */
@ApplicationScoped
public class Resources {

    private EntityManagerFactory emf;

    @PostConstruct
    void init() {
        // Por defecto vale lo de persistence.xml; estas variables permiten usar otra base (por ejemplo, en Docker).
        Map<String, String> props = new HashMap<>();
        reemplazar(props, "jakarta.persistence.jdbc.url", "DB_URL");
        reemplazar(props, "jakarta.persistence.jdbc.user", "DB_USER");
        reemplazar(props, "jakarta.persistence.jdbc.password", "DB_PASSWORD");
        emf = Persistence.createEntityManagerFactory("UNLP_PU", props);
    }

    private static void reemplazar(Map<String, String> props, String propiedad, String variable) {
        String valor = System.getenv(variable);
        if (valor != null && !valor.isBlank()) props.put(propiedad, valor);
    }

    @Produces
    @RequestScoped
    public EntityManager produceEntityManager() {
        return emf.createEntityManager();
    }

    public void cerrar(@Disposes EntityManager em) {
        if (em.isOpen()) em.close();
    }

    @PreDestroy
    void destroy() {
        if (emf != null && emf.isOpen()) emf.close();
    }
}
