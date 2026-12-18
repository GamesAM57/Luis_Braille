package com.sostenibilidad.pvpc.model;

/**
 * Resultado detallado del cálculo de la factura eléctrica.
 */
public record Factura(
        double kwhTotal,
        double energia,
        double potencia,
        double impuestoElectrico,
        double alquilerContador,
        double baseImponible,
        double iva,
        double total
) {
}
