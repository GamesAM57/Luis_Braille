package com.sostenibilidad.pvpc.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Parámetros de entrada necesarios para calcular la factura PVPC.
 */
public record DatosEntrada(
        List<ConsumoHora> consumos,
        Map<LocalDateTime, Double> preciosHora,
        int dias,
        double potenciaP1Kw,
        double potenciaP2Kw,
        double precioP1KwDia,
        double precioP2KwDia,
        double alquilerContadorDia,
        double impuestoElectricoPct,
        double ivaPct
) {
}
