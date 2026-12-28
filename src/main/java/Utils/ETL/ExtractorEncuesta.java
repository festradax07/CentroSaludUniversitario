package Utils.ETL;

import Modelo.Encuesta;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class ExtractorEncuesta implements Extractor<List<Encuesta>> {

    @Override
    public List<Encuesta> extract(String path) throws IllegalArgumentException {
        try (Reader reader = LectorCSV.abrir(path)) {
            CsvToBean<Encuesta> csvToBean = new CsvToBeanBuilder<Encuesta>(reader)
                    .withType(Encuesta.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<Encuesta> a = csvToBean.parse();
            return a;

        } catch (Exception e) {
            throw new RuntimeException("Error al leer el archivo CSV", e);
        }
    }
}