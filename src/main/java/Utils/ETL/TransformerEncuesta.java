package Utils.ETL;

import Modelo.Encuesta;
import Modelo.EncuestaPersona;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TransformerEncuesta implements Transformer<List<Encuesta>, List<Encuesta>>{

    /**
        El TransformerEncuesta es el encargado de transformar las encuestas de vivienda.
        Tambien de cargar las encuestas de personas y asociarlas a las encuestas de vivienda.
        @param path Ruta del archivo CSV de encuestas de personas.
        @param input Lista de Encuestas de vivienda a transformar.
        @return Lista de Encuestas transformadas, con las personas asociadas a cada encuesta de vivienda.
     **/


    String path;

    public TransformerEncuesta(String path) {
        this.path = path;
    }

    @Override
    public List<Encuesta> transform(List<Encuesta> input) {
        input = borrarEncuestasInvalidas(input);

        Map<String, List<EncuestaPersona>> personas = new TransformerEncuestaPersonas()
                .transform(new ExtractorEncuestaPersonas().extract(path));


        for(Encuesta encuesta : input) {
            String uuid = encuesta.getUuidApi();

            List<EncuestaPersona> encuestaPersonas = personas.get(uuid);
            if (encuestaPersonas != null) {
                encuesta.setPersonas(encuestaPersonas);
            } else {
                encuesta.setPersonas(new ArrayList<>());
            }
        }

        return input;
    }
    public List<Encuesta> borrarEncuestasInvalidas(List<Encuesta> input) {
        List<Encuesta> validas = new ArrayList<>();
        for (Encuesta encuesta : input) {
            if (encuesta.getTipoVivienda() != null && !encuesta.getUuidApi().isEmpty()) {
                validas.add(encuesta);
            }
        }
        return validas;
    }

}
