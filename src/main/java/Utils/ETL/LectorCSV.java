package Utils.ETL;

import com.opencsv.CSVReader;
import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

import java.io.InputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Lectura común a los dos CSV de Epicollect. */
final class LectorCSV {
    private LectorCSV() {}

    static <T> List<T> leer(InputStream csv, Class<T> clase, String archivo) {
        try {
            String texto = new String(csv.readAllBytes(), StandardCharsets.UTF_8);
            // El BOM quedaría pegado al nombre de la primera columna.
            if (texto.startsWith("\uFEFF")) texto = texto.substring(1);
            validarColumnas(texto, clase, archivo);

            CsvToBean<T> lector = new CsvToBeanBuilder<T>(new StringReader(texto))
                    .withType(clase)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .withThrowExceptions(false) // junta todos los errores en lugar de cortar en el primero
                    .build();
            List<T> filas = lector.parse();
            if (!lector.getCapturedExceptions().isEmpty()) {
                // Solo el número de línea: el valor puede ser un dato personal.
                throw new IllegalArgumentException("El archivo de " + archivo + " tiene valores no reconocidos en las líneas "
                        + lector.getCapturedExceptions().stream().map(e -> String.valueOf(e.getLineNumber()))
                        .distinct().limit(20).collect(Collectors.joining(", ")));
            }
            return filas;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            // Los conversores rechazan opciones que no existen en el formulario; su mensaje dice cuál fue.
            for (Throwable t = e.getCause(); t != null; t = t.getCause()) {
                if (t instanceof IllegalArgumentException) {
                    throw new IllegalArgumentException("Archivo de " + archivo + ": " + t.getMessage(), e);
                }
            }
            throw new IllegalArgumentException("No se pudo leer el archivo de " + archivo, e);
        }
    }

    /** OpenCSV no avisa si falta una columna: deja el campo en null y el dato se pierde en silencio. */
    private static void validarColumnas(String texto, Class<?> clase, String archivo) throws Exception {
        Set<String> presentes = new HashSet<>();
        try (CSVReader reader = new CSVReader(new StringReader(texto))) {
            String[] encabezado = reader.readNext();
            if (encabezado != null) for (String columna : encabezado) presentes.add(columna.trim().toUpperCase());
        }
        List<String> faltantes = new ArrayList<>();
        for (Field campo : clase.getDeclaredFields()) {
            CsvBindByName simple = campo.getAnnotation(CsvBindByName.class);
            CsvCustomBindByName conConversor = campo.getAnnotation(CsvCustomBindByName.class);
            String columna = simple != null ? simple.column() : conConversor != null ? conConversor.column() : null;
            if (columna != null && !presentes.contains(columna.toUpperCase())) faltantes.add(columna);
        }
        if (!faltantes.isEmpty()) {
            throw new IllegalArgumentException("Al archivo de " + archivo + " le faltan columnas: " + String.join(", ", faltantes));
        }
    }
}
