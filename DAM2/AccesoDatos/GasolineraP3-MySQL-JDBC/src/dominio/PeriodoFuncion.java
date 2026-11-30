package dominio;

import java.time.LocalDate;

/** Periodo de función de un empleado (CAJERO, EXPENDEDOR, RESPONSABLE, JEFE). */
public class PeriodoFuncion {
    private int id;
    private int empleadoId;
    private String funcion; // CAJERO, EXPENDEDOR, RESPONSABLE, JEFE
    private LocalDate fechaInicio;
    private LocalDate fechaFin; // null = sigue activo

    public PeriodoFuncion() {}

    public PeriodoFuncion(int empleadoId, String funcion, LocalDate fechaInicio, LocalDate fechaFin) {
        this.empleadoId = empleadoId;
        this.funcion = funcion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmpleadoId() { return empleadoId; }
    public void setEmpleadoId(int empleadoId) { this.empleadoId = empleadoId; }

    public String getFuncion() { return funcion; }
    public void setFuncion(String funcion) { this.funcion = funcion; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public boolean isActivo() { return fechaFin == null; }

    @Override
    public String toString() {
        return "PeriodoFuncion{id=" + id + ", empleadoId=" + empleadoId + ", funcion='" + funcion +
               "', inicio=" + fechaInicio + ", fin=" + (fechaFin == null ? "activo" : fechaFin) + "}";
    }
}