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
        // Por defecto vale lo de persistence.xml; DB_URL permite apuntar a otra base (por ejemplo, en Docker).
        Map<String, String> props = new HashMap<>();
        String url = System.getenv("DB_URL");
        if (url != null && !url.isBlank()) {
            props.put("jakarta.persistence.jdbc.url", url);
        }
        emf = Persistence.createEntityManagerFactory("UNLP_PU", props);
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
