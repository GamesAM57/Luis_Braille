package dominio;

import java.time.LocalDate;

/** Estación de servicio. */
public class Estacion {
    private int id;
    private String codigo;
    private String nombreComercial;
    private String direccion;
    private String telefono;
    private LocalDate fechaApertura;

    public Estacion() {}

    public Estacion(String codigo, String nombreComercial, String direccion, String telefono, LocalDate fechaApertura) {
        this.codigo = codigo;
        this.nombreComercial = nombreComercial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.fechaApertura = fechaApertura;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDate fechaApertura) { this.fechaApertura = fechaApertura; }

    @Override
    public String toString() {
        return "Estacion{id=" + id + ", codigo='" + codigo + "', nombre='" + nombreComercial + "'}";
    }
}