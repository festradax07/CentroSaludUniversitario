package Utils;

import Modelo.Encuesta;

import java.util.ArrayList;
import java.util.List;

import Modelo.EncuestaPersona;
import Utils.ETL.ExtractorEncuesta;
import Utils.ETL.TransformerEncuesta;
/*
 * No se recorrieron los archivos de forma condicional con corte de control. Porque el orden de los archivos puede variar.
 */
public class CSVReader {
    /**
     * Método para leer un archivo CSV y convertirlo en una lista de Encuestas.
     * No guarda nada: de persistirlas se encarga LoaderEncuesta.
     *
     * @param mainCSV Ruta del archivo CSV de encuestas de vivienta.
     * @param secondaryCSV Ruta del archivo CSV de las encuestas por persona.
     * @return Lista de Encuestas leídas del archivo CSV.
     */
    public static List<Encuesta> runCSVReader(String mainCSV, String secondaryCSV) {
        List<Encuesta> encuestas = new ExtractorEncuesta().extract(mainCSV);
        return new TransformerEncuesta(secondaryCSV).transform(encuestas);
    }

}