package dominio;

import java.time.LocalDate;

/** Empleado adscrito a una estación, con supervisor opcional. */
public class Empleado {
    private int id;
    private int estacionId;
    private Integer supervisorId; // nullable
    private String numeroInterno;
    private String documento;
    private String nombre;
    private String contacto;
    private LocalDate fechaIncorporacion;

    public Empleado() {}

    public Empleado(int estacionId, Integer supervisorId, String numeroInterno, String documento,
                    String nombre, String contacto, LocalDate fechaIncorporacion) {
        this.estacionId = estacionId;
        this.supervisorId = supervisorId;
        this.numeroInterno = numeroInterno;
        this.documento = documento;
        this.nombre = nombre;
        this.contacto = contacto;
        this.fechaIncorporacion = fechaIncorporacion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEstacionId() { return estacionId; }
    public void setEstacionId(int estacionId) { this.estacionId = estacionId; }

    public Integer getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Integer supervisorId) { this.supervisorId = supervisorId; }

    public String getNumeroInterno() { return numeroInterno; }
    public void setNumeroInterno(String numeroInterno) { this.numeroInterno = numeroInterno; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public LocalDate getFechaIncorporacion() { return fechaIncorporacion; }
    public void setFechaIncorporacion(LocalDate fechaIncorporacion) { this.fechaIncorporacion = fechaIncorporacion; }

    @Override
    public String toString() {
        return "Empleado{id=" + id + ", nombre='" + nombre + "', estacionId=" + estacionId + ", supervisorId=" + supervisorId + "}";
    }
}