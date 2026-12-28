package Rest.Errores;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Todos los errores de la API salen como JSON: {"error": "..."}. */
@Provider
public class ErrorMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(ErrorMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof WebApplicationException w) {
                return error(w.getResponse().getStatus(), w.getMessage());
            }
            if (t instanceof org.hibernate.exception.ConstraintViolationException) {
                LOG.log(Level.WARNING, "Restricción de la base de datos", ex);
                return error(409, "Los datos están repetidos o en uso por otro registro");
            }
            if (t instanceof ProcessingException) {
                return error(400, "El cuerpo del pedido no es un JSON válido o tiene un dato con formato incorrecto");
            }
            if (t instanceof org.hibernate.PropertyValueException p) {
                return error(400, "Falta un dato obligatorio: " + p.getPropertyName());
            }
        }
        // El detalle va al log y no al cliente.
        LOG.log(Level.SEVERE, "Error no controlado", ex);
        return error(500, "Error interno del servidor");
    }

    static Response error(int status, String mensaje) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(Map.of("error", mensaje == null ? "" : mensaje)).build();
    }
}
