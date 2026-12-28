package Modelo;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Barrio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String nombre;

    @Embedded
    private GeoPoint ubicacion;

    @Column(length = 2000)
    private String informacionInteres;


    public Barrio() {
    }

    public Barrio( String nombre) {
        this.nombre = nombre;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GeoPoint getUbicacion() { return ubicacion; }
    public void setUbicacion(GeoPoint ubicacion) { this.ubicacion = ubicacion; }

    public String getInformacionInteres() { return informacionInteres; }
    public void setInformacionInteres(String informacionInteres) { this.informacionInteres = informacionInteres; }
}
