package Utils.Session;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.*;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.*;
import java.util.*;

@ApplicationScoped
public class JwtService {
    private Algorithm alg;
    private JWTVerifier verifier;
    private String issuer;
    private long accessMinutes;

    @PostConstruct void init() {
        String secret = System.getenv("JWT_SECRET");
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("Falta la variable de entorno JWT_SECRET, de al menos 32 caracteres");
        }
        issuer = Optional.ofNullable(System.getenv("JWT_ISSUER")).orElse("salud-api");
        accessMinutes = Optional.ofNullable(System.getenv("JWT_ACCESS_MINUTES"))
                .map(Long::parseLong).orElse(480L);
        alg = Algorithm.HMAC256(secret);
        verifier = JWT.require(alg).withIssuer(issuer).build();
    }

    /** El token solo identifica al usuario: el rol y si está habilitado se leen de la base en cada pedido. */
    public String emitirAccess(Long userId) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(issuer)
                .withSubject(String.valueOf(userId))
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(Duration.ofMinutes(accessMinutes))))
                .sign(alg);
    }

    public long segundosDeValidez() { return accessMinutes * 60; }

    public DecodedJWT verificar(String token) { return verifier.verify(token); }
}
