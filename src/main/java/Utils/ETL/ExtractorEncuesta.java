package Utils.ETL;

import Modelo.Encuesta;

import java.io.InputStream;
import java.util.List;

public class ExtractorEncuesta implements Extractor<List<Encuesta>> {

    @Override
    public List<Encuesta> extract(InputStream csv) {
        return LectorCSV.leer(csv, Encuesta.class, "viviendas");
    }
}
