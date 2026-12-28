package Modelo;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static jakarta.persistence.FetchType.LAZY;

@Entity
public class Campania {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "barrio_id", nullable = false)
    private Barrio barrio;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    @ManyToMany
    @JoinTable(name = "campania_encuestador",
            joinColumns = @JoinColumn(name = "campania_id"),
            inverseJoinColumns = @JoinColumn(name = "encuestador_id"))
    private Set<Encuestador> encuestadores = new LinkedHashSet<>();
    @OneToMany(mappedBy = "campania", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha")
    private List<Jornada> jornadas = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "organizacion_social_id")
    private OrganizacionSocial organizacionSocial;
    @Version
    private Long version;

    public Campania() {
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public Barrio getBarrio() {
        return barrio;
    }
    public void setBarrio(Barrio barrio) {
        this.barrio = barrio;
    }
    public LocalDate getFechaInicio() {
        return fechaInicio;
    }
    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }
    public LocalDate getFechaFin() {
        return fechaFin;
    }
    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }
    public Set<Encuestador> getEncuestadores() {
        return encuestadores;
    }
    public void setEncuestadores(Set<Encuestador> encuestadores) {
        this.encuestadores = encuestadores;
    }
    public OrganizacionSocial getOrganizacionSocial() {
        return organizacionSocial;
    }
    public void setOrganizacionSocial(OrganizacionSocial organizacionSocial) {
        this.organizacionSocial = organizacionSocial;
    }
    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    /** Una campaña está activa si hoy cae dentro de su rango de fechas. */
    public boolean isActiva() {
        LocalDate hoy = LocalDate.now();
        return fechaInicio != null && !hoy.isBefore(fechaInicio)
                && (fechaFin == null || !hoy.isAfter(fechaFin));
    }

    // Helpers de la relación bidireccional: el lado dueño es Jornada, por eso hay que setearlo.
    public void addJornada(Jornada jornada) {
        jornadas.add(jornada);
        jornada.setCampania(this);
    }

    public List<Jornada> getJornadas() {
        return jornadas;
    }

    public void setJornadas(List<Jornada> jornadas) {
        this.jornadas = jornadas;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
