package Modelo;


import jakarta.persistence.*;

@Embeddable
public class GeoPoint {

    private Double latitud;
    private Double longitud;


    public GeoPoint() {
    }

    public GeoPoint(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
    @Override
    public String toString() {
        return "GeoPoint{" +
                "latitud=" + latitud +
                ", longitud=" + longitud +
                '}';
    }
}
