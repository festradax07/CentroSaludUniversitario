package Rest;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.function.Function;

/**
 * Convierte fechas y enums de los @QueryParam. Jersey no sabe leer LocalDate, y para los enums usaría su
 * método fromString, que en este proyecto espera la descripción del CSV ("Hipertensión") y no HIPERTENSION.
 */
@Provider
public class FiltroParamConverter implements ParamConverterProvider {

    @Override
    public <T> ParamConverter<T> getConverter(Class<T> tipo, Type generico, Annotation[] anotaciones) {
        if (tipo == LocalDate.class) {
            return convertir(v -> tipo.cast(LocalDate.parse(v)), "la fecha tiene que ser yyyy-MM-dd");
        }
        if (tipo.isEnum()) {
            return convertir(v -> Arrays.stream(tipo.getEnumConstants())
                    .filter(c -> ((Enum<?>) c).name().equals(v)).findFirst().orElseThrow(),
                    "se esperaba uno de " + Arrays.toString(tipo.getEnumConstants()));
        }
        return null;
    }

    private static <T> ParamConverter<T> convertir(Function<String, T> leer, String ayuda) {
        return new ParamConverter<>() {
            @Override
            public T fromString(String valor) {
                if (valor == null || valor.isBlank()) return null;
                try {
                    return leer.apply(valor);
                } catch (RuntimeException e) {
                    throw new BadRequestException("Valor no válido: " + ayuda);
                }
            }

            @Override
            public String toString(T valor) { return valor.toString(); }
        };
    }
}
