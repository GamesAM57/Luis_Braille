package dominio;

import java.math.BigDecimal;

/** Producto envasado: cantidad debe ser entero positivo (unidades enteras). */
public class ProductoEnvasado extends Producto {
    private String formatoEnvase; // ej: "Botella 1L", "Lata 33cl"

    public ProductoEnvasado() {
        setModalidad("ENVASADO");
    }

    public ProductoEnvasado(String referencia, String descripcion, BigDecimal precioVenta,
                            String estado, String formatoEnvase) {
        super(referencia, descripcion, precioVenta, estado, "ENVASADO");
        this.formatoEnvase = formatoEnvase;
    }

    public String getFormatoEnvase() { return formatoEnvase; }
    public void setFormatoEnvase(String formatoEnvase) { this.formatoEnvase = formatoEnvase; }

    @Override
    public boolean validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) return false;
        // Envasado requiere unidades enteras (ej: 1, 2, 3...)
        try {
            cantidad.intValueExact();
            return true;
        } catch (ArithmeticException e) {
            return false; // tiene decimales
        }
    }
}