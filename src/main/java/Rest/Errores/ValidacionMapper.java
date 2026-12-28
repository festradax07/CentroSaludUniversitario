package Rest.Errores;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

/** Va aparte de ErrorMapper porque Jersey trae su propio mapper de validación, y gana el tipo más específico. */
@Provider
public class ValidacionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        return ErrorMapper.error(400, ex.getConstraintViolations().stream()
                .map(ValidacionMapper::describir).sorted().collect(Collectors.joining("; ")));
    }

    private static String describir(ConstraintViolation<?> v) {
        String ruta = v.getPropertyPath().toString();
        return ruta.substring(ruta.lastIndexOf('.') + 1) + ": " + v.getMessage();
    }
}
