package ejerciciosOpcionales.e2;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reserva {
    public int id;
    public String recurso;
    public LocalDate fecha;      // YYYY-MM-DD
    public LocalTime horaInicio; // HH:MM
    public LocalTime horaFin;    // HH:MM
    public String nombreUsuario;
    public String estado;        // CONFIRMADA / CANCELADA

    public Reserva(int id, String recurso, LocalDate fecha,
                   LocalTime horaInicio, LocalTime horaFin,
                   String nombreUsuario, String estado) {
        this.id = id;
        this.recurso = recurso;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.nombreUsuario = nombreUsuario;
        this.estado = estado;
    }
}
