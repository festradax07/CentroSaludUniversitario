package Utils.ETL;

import java.io.InputStream;

public interface Extractor<T> {
    /**
     * Lee un CSV y lo convierte en objetos.
     *
     * @throws IllegalArgumentException si el archivo no es el esperado o tiene valores inválidos.
     */
    T extract(InputStream csv) throws IllegalArgumentException;
}
