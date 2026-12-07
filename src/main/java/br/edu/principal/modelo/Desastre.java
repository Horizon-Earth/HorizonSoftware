package br.edu.principal.modelo;

import java.time.LocalDate;

/** Um desastre natural (acontecido ou em andamento), vindo de alguma fonte de dados. Base do histórico de desastres. */
public record Desastre(TipoDesastre tipo, String titulo, LocalDate data, double intensidade, String unidade,
                       double latitude, double longitude, String fonte) {

    /** Distância, em km, até um ponto do planeta (fórmula de haversine). */
    public double distanciaKm(double lat, double lon) {
        double raioTerraKm = 6371.0;
        double dLat = Math.toRadians(lat - latitude);
        double dLon = Math.toRadians(lon - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(lat)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * raioTerraKm * Math.asin(Math.min(1, Math.sqrt(a)));
    }
}
