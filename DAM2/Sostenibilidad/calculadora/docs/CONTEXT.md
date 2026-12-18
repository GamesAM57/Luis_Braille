# Calculadora PVPC Sostenibilidad — Context Técnico

## 1. Objetivo
- Aplicación Java con interfaz gráfica (**JavaFX**) para calcular el coste de la electricidad (tarifa PVPC) según el consumo horario y la hora del día.
- Asignatura: Sostenibilidad (DAM2, IES Luis Braille).
- Ubicación: `/Users/liam/Documents/Luis_Braille/DAM2/Sostenibilidad/calculadora`

## 2. Estructura del Proyecto
- `src/main/java/com/sostenibilidad/pvpc/model/` : Clases de dominio y records (`ConsumoHora`, `DatosEntrada`, `Factura`).
- `src/main/java/com/sostenibilidad/pvpc/service/` : Lógica de cálculo (`CalculadoraFactura`), lectura de CSV (`LectorConsumo`), cliente API ESIOS (`ProveedorEsios`).
- `src/main/java/com/sostenibilidad/pvpc/ui/` : Interfaz gráfica JavaFX (`VentanaPrincipal`).
- `src/main/java/com/sostenibilidad/pvpc/util/` : Formateadores numéricos y de moneda (`Formatos`).
- `data/` : Ficheros CSV de prueba (`consumo-ejemplo-enero-2026.csv`).

## 3. Fórmulas Aplicadas
- **Energía**: $\sum (\text{kWh} \times \text{precio PVPC hora})$
- **Potencia**: $(\text{P1} \times \text{días} \times \text{precioP1}) + (\text{P2} \times \text{días} \times \text{precioP2})$
- **Impuesto eléctrico**: $(\text{Energía} + \text{Potencia}) \times \text{\%impuesto}$
- **Alquiler contador**: $\text{días} \times \text{precio/día}$
- **Base imponible**: $\text{Energía} + \text{Potencia} + \text{Impuesto eléctrico} + \text{Alquiler contador}$
- **IVA**: $\text{Base imponible} \times \text{\%IVA}$
- **Total**: $\text{Base imponible} + \text{IVA}$

## 4. Decisiones Técnicas Clave

### 4.1 Zona horaria y claves de precios (`LocalDateTime`)
- **Problema**: El CSV tiene timestamps con offset `+01:00` (invierno peninsular) / `+02:00` (verano). ESIOS devuelve timestamps en hora local peninsular. Convertir ambos a UTC con `withOffsetSameInstant(ZoneOffset.UTC)` provocaba desajustes de 1 hora.
- **Solución**: Usar `LocalDateTime` (fecha-hora local sin zona) como clave del mapa `preciosHora` en `DatosEntrada`. Tanto el CSV como ESIOS se normalizan a `LocalDateTime` (ej. `2026-01-15T20:00`), garantizando coincidencia exacta sin conversiones de zona.
- **Archivos afectados**: `DatosEntrada.java`, `ProveedorEsios.java`, `CalculadoraFactura.java`, `VentanaPrincipal.java`.

### 4.2 Validación de precios ESIOS
- En `VentanaPrincipal.cargarPreciosEsiosConToken()`: tras la descarga se calcula rango min/max. Si `max - min < 0.001` se marca como "sospechoso" y se avisa en el label de estado.
- En `VentanaPrincipal.calcularFactura()`: si la fuente es ESIOS y los precios son casi constantes, salta `Alert` advirtiendo al usuario que verifique token/fechas.

### 4.3 Referencia directa al botón ESIOS
- Se eliminó la búsqueda frágil en el grafo de escena (`((BorderPane)...).getLeft()...`). Ahora se guarda el botón en campo `private Button btnEsios` al crearlo en `start()`.

### 4.4 Diálogo token ESIOS con TextFlow
- Reemplazado `Label` con HTML por `TextFlow` + nodos `Text` individuales. El enlace a esios.ree.es es clicable (`setOnMouseClicked` abre navegador con `Desktop.browse()`). Sin problemas de renderizado HTML.

### 4.5 Precio manual persistente
- Campo `precioManualKwh` guarda el último valor numérico válido escrito en el campo de precio. Listener en `textProperty()` extrae el número aunque el campo muestre formato "0.12345 €/kWh (media 744h)".

## 5. Dependencias y Build
- **Maven**: `pom.xml` con `javafx-maven-plugin:0.0.8`, JavaFX 21.0.2, target Java 17.
- **Ejecución**: `mvn javafx:run` o compilar con `javac --module-path ... --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base`.