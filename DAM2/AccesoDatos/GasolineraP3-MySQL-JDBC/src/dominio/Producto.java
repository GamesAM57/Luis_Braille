package dominio;

import java.math.BigDecimal;

/** Producto base (abstracto). Modalidad inmutable: ENVASADO / GRANEL. */
public abstract class Producto {
    private int id;
    private String referencia;
    private String descripcion;
    private BigDecimal precioVenta;
    private String estado; // ACTIVO / RETIRADO
    private String modalidad; // ENVASADO / GRANEL

    public Producto() {}

    public Producto(String referencia, String descripcion, BigDecimal precioVenta,
                    String estado, String modalidad) {
        this.referencia = referencia;
        this.descripcion = descripcion;
        this.precioVenta = precioVenta;
        this.estado = estado;
        this.modalidad = modalidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    /** Valida si la cantidad es válida para este producto (polimórfico). */
    public abstract boolean validarCantidad(BigDecimal cantidad);

    /** Calcula importe = cantidad * precioVenta (polimórfico, redondeo 2 decimales). */
    public BigDecimal calcularImporte(BigDecimal cantidad) {
        return precioVenta.multiply(cantidad).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", ref='" + referencia + "', modalidad=" + modalidad + ", precio=" + precioVenta + "}";
    }
}