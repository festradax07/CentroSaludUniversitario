package Modelo;

import Utils.Enums.Genero;
import Utils.Enums.Ocupacion;
import java.time.LocalDate;
import java.time.Period;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

@Entity
@Schema(description = "Entidad que representa un encuestador, heredando de Persona.")
public class Encuestador extends Persona {

    @Schema(description = "Fecha de nacimiento; la edad se calcula a partir de ella", example = "1999-04-20")
    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    private Genero genero;

    @Enumerated(EnumType.STRING)
    private Ocupacion ocupacion;
    @ManyToOne
    @JoinColumn(name = "barrio_id")
    @Schema(description = "Barrio al que pertenece el encuestador", implementation = Barrio.class)
    private Barrio barrio;

    @Schema(description = "Cantidad de horas trabajadas por el encuestador", example = "12")
    private int horasTrabajadas;

    public Encuestador() {
    }

    public Encuestador(String nombre, String apellido, long dni, long telefono, Barrio barrio, int horasTrabajadas) {
        super(nombre, apellido, dni, telefono);
        this.barrio = barrio;
        this.horasTrabajadas = horasTrabajadas;
    }


    public Barrio getBarrio() {
        return barrio;
    }
    public void setBarrio(Barrio barrio) {
        this.barrio = barrio;
    }

    public int getHorasTrabajadas() {
        return horasTrabajadas;
    }
    public void setHorasTrabajadas(int horasTrabajadas) {
        this.horasTrabajadas = horasTrabajadas;
    }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public Integer getEdad() {
        return fechaNacimiento == null ? null : Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) { this.genero = genero; }

    public Ocupacion getOcupacion() { return ocupacion; }
    public void setOcupacion(Ocupacion ocupacion) { this.ocupacion = ocupacion; }
}
