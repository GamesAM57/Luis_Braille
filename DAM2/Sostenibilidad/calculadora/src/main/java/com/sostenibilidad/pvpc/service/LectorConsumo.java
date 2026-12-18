package com.sostenibilidad.pvpc.service;

import com.sostenibilidad.pvpc.model.ConsumoHora;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee el fichero CSV de consumo horario.
 */
public final class LectorConsumo {

    public List<ConsumoHora> leerConsumos(Path ruta) throws IOException {
        List<ConsumoHora> consumos = new ArrayList<>();

        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String cabecera = lector.readLine();
            if (cabecera == null || !cabecera.trim().equals("fecha_hora,consumo_kwh")) {
                throw new IOException("Cabecera del CSV no válida");
            }

            String linea;
            int numeroLinea = 1;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] partes = linea.split(",");
                if (partes.length != 2) {
                    throw new IOException("Línea " + numeroLinea + " no válida");
                }

                try {
                    OffsetDateTime fechaHora = OffsetDateTime.parse(partes[0].trim());
                    double consumoKwh = Double.parseDouble(partes[1].trim());
                    consumos.add(new ConsumoHora(fechaHora, consumoKwh));
                } catch (DateTimeParseException | NumberFormatException e) {
                    throw new IOException(
                            "Dato no válido en la línea " + numeroLinea + ": " + linea);
                }
            }
        }

        if (consumos.isEmpty()) {
            throw new IOException("El CSV no tiene filas de consumo");
        }

        return consumos;
    }
}
