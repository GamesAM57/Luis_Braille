package dominio;

import java.time.LocalDate;

/** Tarjeta de fidelización. Puede estar libre (cliente_id=null) o asignada. */
public class TarjetaFidelizacion {
    private int id;
    private String numero;
    private LocalDate fechaEmision;
    private Integer clienteId; // nullable
    private LocalDate fechaAsignacion; // nullable

    public TarjetaFidelizacion() {}

    public TarjetaFidelizacion(String numero, LocalDate fechaEmision) {
        this.numero = numero;
        this.fechaEmision = fechaEmision;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public LocalDate getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDate fechaAsignacion) { this.fechaAsignacion = fechaAsignacion; }

    public boolean isAsignada() { return clienteId != null; }

    @Override
    public String toString() {
        return "TarjetaFidelizacion{id=" + id + ", numero='" + numero + "', clienteId=" + clienteId + ", asignada=" + isAsignada() + "}";
    }
}