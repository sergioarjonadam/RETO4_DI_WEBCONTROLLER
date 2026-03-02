package org.example.reto4_ad_sergioarjona.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Utilidades para calculos geograficos y conversion de zonas horarias.
 */
public class GeoUtils {

    private static final double RADIO_TIERRA_KM = 6371.0;
    private static final double VELOCIDAD_PROMEDIO_KMH = 850.0;

    private GeoUtils() {
    }

    /**
     * Calcula la distancia en km entre dos puntos usando la formula Haversine.
     *
     * @param lat1 latitud del punto 1.
     * @param lon1 longitud del punto 1.
     * @param lat2 latitud del punto 2.
     * @param lon2 longitud del punto 2.
     * @return distancia en kilometros.
     */
    public static double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return RADIO_TIERRA_KM * c;
    }

    /**
     * Calcula la duracion estimada del vuelo en minutos.
     *
     * @param distanciaKm distancia en kilometros.
     * @return duracion estimada en minutos.
     */
    public static int calcularDuracionMinutos(double distanciaKm) {
        return (int) Math.round((distanciaKm / VELOCIDAD_PROMEDIO_KMH) * 60);
    }

    /**
     * Formatea la duracion en horas y minutos.
     *
     * @param minutos duracion total en minutos.
     * @return cadena formateada (ej: "2h 30min").
     */
    public static String formatearDuracion(int minutos) {
        int horas = minutos / 60;
        int mins = minutos % 60;
        if (horas > 0 && mins > 0) {
            return horas + "h " + mins + "min";
        } else if (horas > 0) {
            return horas + "h";
        } else {
            return mins + "min";
        }
    }

    /**
     * Formatea la distancia en km.
     *
     * @param distanciaKm distancia en kilometros.
     * @return cadena formateada (ej: "1,234 km").
     */
    public static String formatearDistancia(double distanciaKm) {
        return String.format("%,.0f km", distanciaKm);
    }

    /**
     * Convierte la hora de llegada (en zona origen) a la hora local del destino.
     *
     * @param fechaLlegadaEnOrigen fecha/hora de llegada en zona horaria del origen.
     * @param zonaHorariaOrigen    zona horaria del aeropuerto origen (ej: "Europe/Madrid").
     * @param zonaHorariaDestino   zona horaria del aeropuerto destino (ej: "America/New_York").
     * @return hora de llegada en zona local del destino.
     */
    public static LocalDateTime convertirLlegadaAHoraLocalDestino(
            LocalDateTime fechaLlegadaEnOrigen,
            String zonaHorariaOrigen,
            String zonaHorariaDestino) {
        ZonedDateTime zdtOrigen = fechaLlegadaEnOrigen.atZone(ZoneId.of(zonaHorariaOrigen));
        return zdtOrigen.withZoneSameInstant(ZoneId.of(zonaHorariaDestino)).toLocalDateTime();
    }
}
