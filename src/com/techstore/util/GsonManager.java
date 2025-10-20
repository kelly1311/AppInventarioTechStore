package com.techstore.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Clase de utilidad para gestionar la serialización y deserialización de JSON.
 * Utiliza la librería Gson para convertir objetos Java a JSON y viceversa.
 *
 * Esta clase implementa el PATRÓN SINGLETON para garantizar una única instancia
 * de Gson configurada correctamente en toda la aplicación.
 */
public class GsonManager {
    private static Gson gson;

    /**
     * Obtiene la instancia configurada de Gson.
     * Configura adaptadores para tipos de fecha (LocalDate, LocalDateTime).
     *
     * @return Instancia de Gson configurada
     */
    public static Gson getGson() {
        if (gson == null) {
            gson = new GsonBuilder()
                .setPrettyPrinting() // Formatea el JSON de manera legible
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>)
                    (src, typeOfSrc, context) ->
                        context.serialize(src.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>)
                    (json, typeOfT, context) ->
                        LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                    (src, typeOfSrc, context) ->
                        context.serialize(src.toString()))
                .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>)
                    (json, typeOfT, context) ->
                        LocalDateTime.parse(json.getAsString()))
                .create();
        }
        return gson;
    }

    /**
     * Convierte un objeto a JSON.
     * @param objeto Objeto a convertir
     * @return String con el JSON
     */
    public static String toJson(Object objeto) {
        return getGson().toJson(objeto);
    }

    /**
     * Convierte un JSON a un objeto de una clase específica.
     * @param json String con el JSON
     * @param clase Clase del objeto a crear
     * @return Objeto deserializado
     */
    public static <T> T fromJson(String json, Class<T> clase) {
        return getGson().fromJson(json, clase);
    }
}
