package com.stomas.guardias.utils;

import android.location.Location;

public class LocationHelper {

    // Calcula la distancia exacta en metros entre dos coordenadas GPS
    public static float calcularDistanciaMetros(double latOrigen, double lonOrigen,
                                                double latDestino, double lonDestino) {
        float[] resultados = new float[1];
        Location.distanceBetween(latOrigen, lonOrigen, latDestino, lonDestino, resultados);
        return resultados[0];
    }

    // Verifica si el guardia se encuentra dentro del radio permitido de la instalacion
    public static boolean estaDentroDeGeocerca(double latGuardia, double lonGuardia,
                                               double latInstalacion, double lonInstalacion,
                                               float radioPermitidoMetros) {
        float distancia = calcularDistanciaMetros(
                latGuardia, lonGuardia,
                latInstalacion, lonInstalacion
        );
        return distancia <= radioPermitidoMetros;
    }
}