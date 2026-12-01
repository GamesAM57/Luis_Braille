package dominio;

import java.math.BigDecimal;

/** Producto granel: cantidad debe ser múltiplo de precisionPesada (kg). */
public class ProductoGranel extends Producto {
    private BigDecimal precisionPesada; // ej: 0.500 (medio kg), 0.100 (100g)

    public ProductoGranel() {
        setModalidad("GRANEL");
    }

    public ProductoGranel(String referencia, String descripcion, BigDecimal precioVenta,
                          String estado, BigDecimal precisionPesada) {
        super(referencia, descripcion, precioVenta, estado, "GRANEL");
        this.precisionPesada = precisionPesada;
    }

    public BigDecimal getPrecisionPesada() { return precisionPesada; }
    public void setPrecisionPesada(BigDecimal precisionPesada) { this.precisionPesada = precisionPesada; }

    @Override
    public boolean validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (precisionPesada == null || precisionPesada.compareTo(BigDecimal.ZERO) <= 0) return false;
        // Debe ser múltiplo de precisionPesada
        try {
            BigDecimal division = cantidad.divide(precisionPesada, 10, BigDecimal.ROUND_HALF_UP);
            BigDecimal resto = cantidad.remainder(precisionPesada);
            return resto.compareTo(BigDecimal.ZERO) == 0;
        } catch (ArithmeticException e) {
            return false;
        }
    }
}