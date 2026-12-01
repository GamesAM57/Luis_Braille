package dominio;

import java.math.BigDecimal;

/** Acuerdo de suministro: proveedor + producto con condiciones comerciales. */
public class AcuerdoSuministro {
    private int id;
    private int proveedorId;
    private int productoId;
    private String referenciaProveedor;
    private BigDecimal precioCompra;
    private int plazoEntregaDias;

    public AcuerdoSuministro() {}

    public AcuerdoSuministro(int proveedorId, int productoId, String referenciaProveedor,
                             BigDecimal precioCompra, int plazoEntregaDias) {
        this.proveedorId = proveedorId;
        this.productoId = productoId;
        this.referenciaProveedor = referenciaProveedor;
        this.precioCompra = precioCompra;
        this.plazoEntregaDias = plazoEntregaDias;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProveedorId() { return proveedorId; }
    public void setProveedorId(int proveedorId) { this.proveedorId = proveedorId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getReferenciaProveedor() { return referenciaProveedor; }
    public void setReferenciaProveedor(String referenciaProveedor) { this.referenciaProveedor = referenciaProveedor; }

    public BigDecimal getPrecioCompra() { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra) { this.precioCompra = precioCompra; }

    public int getPlazoEntregaDias() { return plazoEntregaDias; }
    public void setPlazoEntregaDias(int plazoEntregaDias) { this.plazoEntregaDias = plazoEntregaDias; }

    @Override
    public String toString() {
        return "AcuerdoSuministro{id=" + id + ", provId=" + proveedorId + ", prodId=" + productoId +
               ", precioCompra=" + precioCompra + ", plazo=" + plazoEntregaDias + "d}";
    }
}