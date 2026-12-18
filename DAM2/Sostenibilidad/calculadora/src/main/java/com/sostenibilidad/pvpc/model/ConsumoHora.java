package com.sostenibilidad.pvpc.model;

import java.time.OffsetDateTime;

/**
 * Representa el consumo eléctrico de una hora específica.
 */
public record ConsumoHora(
        OffsetDateTime fechaHora,
        double consumoKwh
) {
}
