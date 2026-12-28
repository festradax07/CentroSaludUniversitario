package Utils.ETL;

import Modelo.EncuestaPersona;

import java.io.InputStream;
import java.util.List;

public class ExtractorEncuestaPersonas implements Extractor<List<EncuestaPersona>> {

    @Override
    public List<EncuestaPersona> extract(InputStream csv) {
        return LectorCSV.leer(csv, EncuestaPersona.class, "personas");
    }
}
