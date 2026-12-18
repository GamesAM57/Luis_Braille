package com.sostenibilidad.pvpc.ui;

import com.sostenibilidad.pvpc.model.ConsumoHora;
import com.sostenibilidad.pvpc.model.DatosEntrada;
import com.sostenibilidad.pvpc.model.Factura;
import com.sostenibilidad.pvpc.service.CalculadoraFactura;
import com.sostenibilidad.pvpc.service.LectorConsumo;
import com.sostenibilidad.pvpc.service.ProveedorEsios;
import com.sostenibilidad.pvpc.util.Formatos;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.ButtonType;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interfaz gráfica con JavaFX para la Calculadora PVPC.
 */
public class VentanaPrincipal extends Application {

    private List<ConsumoHora> consumosCargados;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Label lblEstadoCsv;
    private TextField txtRutaCsv;
    private TextField txtPrecioKwh;
    private TextField txtDias;
    private TextField txtPotenciaP1;
    private TextField txtPotenciaP2;
    private TextField txtPrecioP1;
    private TextField txtPrecioP2;
    private TextField txtAlquiler;
    private TextField txtImpuesto;
    private TextField txtIva;
    private TextArea txtResultado;
    private Button btnEsios;
    private double precioManualKwh = 0.20; // Precio manual por defecto

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Calculadora PVPC Sostenibilidad - DAM2");

        // Layout Principal
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));

        // Título superior
        Label lblTitulo = new Label("CALCULADORA DE COSTE DE LA LUZ (PVPC)");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        VBox topBox = new VBox(10, lblTitulo);
        topBox.setPadding(new Insets(0, 0, 15, 0));
        root.setTop(topBox);

        // Panel central (Formulario)
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        int row = 0;

        // 1. CSV
        grid.add(new Label("Fichero CSV Consumo:"), 0, row);
        txtRutaCsv = new TextField("data/consumo-ejemplo-enero-2026.csv");
        txtRutaCsv.setPrefWidth(250);
        Button btnExaminar = new Button("Examinar...");
        btnExaminar.setOnAction(e -> seleccionarCsv(primaryStage));
        HBox csvBox = new HBox(5, txtRutaCsv, btnExaminar);
        grid.add(csvBox, 1, row);

        row++;
        lblEstadoCsv = new Label("CSV no cargado todavía.");
        lblEstadoCsv.setStyle("-fx-text-fill: #e67e22; -fx-font-style: italic;");
        grid.add(lblEstadoCsv, 1, row);

        // 2. Precio PVPC fijo o ESIOS
        row++;
        grid.add(new Label("Precio PVPC (EUR/kWh):"), 0, row);
        txtPrecioKwh = new TextField("0.20");
        btnEsios = new Button("Cargar de ESIOS");
        btnEsios.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        btnEsios.setOnAction(e -> cargarPreciosEsios(primaryStage));
        HBox precioBox = new HBox(5, txtPrecioKwh, btnEsios);
        grid.add(precioBox, 1, row);

        // Actualizar precio manual cuando el usuario edite el campo
        txtPrecioKwh.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                String clean = newVal.replace(" €/kWh (media", "").replace("h)", "").trim();
                precioManualKwh = Double.parseDouble(clean.replace(',', '.'));
            } catch (NumberFormatException ignored) {
                // Si no es un número válido, mantener el anterior
            }
        });

        // 3. Días
        row++;
        grid.add(new Label("Días del periodo:"), 0, row);
        txtDias = new TextField("30");
        grid.add(txtDias, 1, row);

        // 4. Potencias
        row++;
        grid.add(new Label("Potencia P1 contratada (kW):"), 0, row);
        txtPotenciaP1 = new TextField("3.45");
        grid.add(txtPotenciaP1, 1, row);

        row++;
        grid.add(new Label("Potencia P2 contratada (kW):"), 0, row);
        txtPotenciaP2 = new TextField("3.45");
        grid.add(txtPotenciaP2, 1, row);

        // 5. Precios potencia
        row++;
        grid.add(new Label("Precio P1 (EUR/kW/día):"), 0, row);
        txtPrecioP1 = new TextField("0.1263");
        grid.add(txtPrecioP1, 1, row);

        row++;
        grid.add(new Label("Precio P2 (EUR/kW/día):"), 0, row);
        txtPrecioP2 = new TextField("0.0336");
        grid.add(txtPrecioP2, 1, row);

        // 6. Otros
        row++;
        grid.add(new Label("Alquiler contador (EUR/día):"), 0, row);
        txtAlquiler = new TextField("0.02663");
        grid.add(txtAlquiler, 1, row);

        row++;
        grid.add(new Label("Impuesto eléctrico (%):"), 0, row);
        txtImpuesto = new TextField("5.11269632");
        grid.add(txtImpuesto, 1, row);

        row++;
        grid.add(new Label("IVA (%):"), 0, row);
        txtIva = new TextField("21");
        grid.add(txtIva, 1, row);

        root.setLeft(grid);

        // Panel derecho (Resultados y Botón Calcular)
        VBox rightBox = new VBox(15);
        rightBox.setPadding(new Insets(10, 10, 10, 20));
        rightBox.setPrefWidth(400);

        Button btnCalcalcular = new Button("CALCULAR FACTURA");
        btnCalcalcular.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-color: #27ae60; -fx-text-fill: white;");
        btnCalcalcular.setMaxWidth(Double.MAX_VALUE);
        btnCalcalcular.setOnAction(e -> calcularFactura());

        txtResultado = new TextArea();
        txtResultado.setEditable(false);
        txtResultado.setPrefHeight(350);
        txtResultado.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        rightBox.getChildren().addAll(btnCalcalcular, new Label("Desglose de Factura:"), txtResultado);
        root.setCenter(rightBox);

        // Cargar CSV por defecto al arrancar (tras crear la escena para tener el Stage disponible)
        Scene scene = new Scene(root, 850, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarCsvAutomatico(primaryStage);
    }

    private void seleccionarCsv(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar CSV de Consumo");
        fileChooser.setInitialDirectory(new File("."));
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            txtRutaCsv.setText(file.getPath());
            cargarCsvAutomatico(stage);
        }
    }

    private void cargarCsvAutomatico(Stage stage) {
        String rutaInicial = txtRutaCsv.getText().trim();

        // 1. Intentar cargar la ruta que hay en el campo de texto
        if (cargarSiExiste(rutaInicial)) {
            return; // Carga exitosa
        }

        // 2. Buscar automáticamente cualquier CSV en la carpeta data/ y en el directorio actual
        File csvEncontrado = buscarCsvAutomatico();
        if (csvEncontrado != null) {
            txtRutaCsv.setText(csvEncontrado.getPath());
            if (cargarSiExiste(csvEncontrado.getPath())) {
                lblEstadoCsv.setText(lblEstadoCsv.getText() + " (detectado automáticamente)");
                return;
            }
        }

        // 3. Si no se encuentra ninguno, mostramos diálogo para selección manual
        consumosCargados = null;
        lblEstadoCsv.setText("No se encontró ningún CSV válido automáticamente");
        lblEstadoCsv.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
        mostrarDialogoSeleccionCsv(stage);
    }

    /**
     * Intenta cargar un CSV de la ruta dada. Devuelve true si tiene éxito.
     */
    private boolean cargarSiExiste(String ruta) {
        try {
            LectorConsumo lector = new LectorConsumo();
            consumosCargados = lector.leerConsumos(Path.of(ruta));
            double totalKwh = consumosCargados.stream().mapToDouble(ConsumoHora::consumoKwh).sum();
            lblEstadoCsv.setText(String.format("CSV OK: %d horas, %s kWh", consumosCargados.size(), Formatos.kwh(totalKwh)));
            lblEstadoCsv.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Busca ficheros .csv en carpetas habituales (data/, raíz del proyecto, directorio actual).
     * Devuelve el primero válido que encuentra, o null si no hay ninguno.
     */
    private File buscarCsvAutomatico() {
        List<String> carpetasBuscar = List.of("data", ".", "..");
        for (String carpeta : carpetasBuscar) {
            File dir = new File(carpeta);
            if (dir.exists() && dir.isDirectory()) {
                File[] csvs = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".csv"));
                if (csvs != null && csvs.length > 0) {
                    // Si hay varios, devolvemos el primero (ordenados por nombre)
                    java.util.Arrays.sort(csvs, Comparator.comparing(File::getName));
                    return csvs[0];
                }
            }
        }
        return null;
    }

    private void mostrarDialogoSeleccionCsv(Stage stage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fichero CSV no encontrado");
        alert.setHeaderText("No se pudo cargar el CSV automáticamente");
        alert.setContentText("Por favor, selecciona manualmente el fichero CSV de consumo horario.");
        alert.showAndWait();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar CSV de Consumo");
        fileChooser.setInitialDirectory(new File("."));
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivos CSV", "*.csv")
        );
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            txtRutaCsv.setText(file.getPath());
            // Intentar cargar el fichero seleccionado
            cargarCsvAutomatico(stage);
        }
    }

    private void cargarPreciosEsios(Stage stage) {
        if (consumosCargados == null || consumosCargados.isEmpty()) {
            mostrarAlerta("Error", "Primero carga un CSV de consumo válido.");
            return;
        }

        String token = System.getenv("ESIOS_TOKEN");
        if (token == null || token.isBlank()) {
            token = System.getProperty("ESIOS_TOKEN_CUSTOM");
        }

        if (token == null || token.isBlank()) {
            // Diálogo personalizado con enlace clicable y texto seleccionable
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Token ESIOS necesario");
            dialog.setHeaderText("Para usar precios reales de ESIOS necesitas un token");

            VBox vbox = new VBox(15);
            vbox.setPadding(new Insets(15, 20, 15, 20));
            vbox.setSpacing(10);

            // Texto con enlace legible y formato (usamos TextFlow en lugar de HTML Label)
            TextFlow txtInstrucciones = new TextFlow();
            txtInstrucciones.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-line-spacing: 6px;");
            // Elementos de texto plano con subrayado simulado para enlaces
            Text txtLink1 = new Text("1. Obtén tu token en ESIOS (https://www.esios.ree.es/) - ");
            Text txtHref1 = new Text("https://www.esios.ree.es/");
            txtHref1.setUnderline(true);
            txtHref1.setOnMouseClicked(e -> {
                try {
                    java.awt.Desktop.getDesktop().browse(java.net.URI.create("https://www.esios.ree.es/"));
                } catch (Exception ex) {
                    mostrarAlerta("Error", "No se pudo abrir el enlace: " + ex.getMessage());
                }
            });
            Text txtPunto1 = new Text("\n2. Copia tu token personal.\n3. Configura la variable de entorno ESIOS_TOKEN:\n");
            Text txtEspacio1 = new Text("   • macOS/Linux (terminal): export ESIOS_TOKEN=\"TU_TOKEN\"\n");
            Text txtLinea1 = new Text("   • Windows (PowerShell): $env:ESIOS_TOKEN=\"TU_TOKEN\"\n");
            Text txtLinea2 = new Text("   • IntelliJ: Run > Edit Configurations > Main > Environment variables +\n");
            Text txtPunto2 = new Text("4. Ejemplo de token: abc123def456\n");
            Text txtObservacion = new Text("Si no configuras esto, la app usará precio fijo manual.\n");

            txtInstrucciones.getChildren().addAll(
                    txtLink1, txtHref1, txtPunto1, txtEspacio1, txtLinea1, txtLinea2, txtPunto2, txtObservacion
            );

            vbox.getChildren().addAll(txtInstrucciones);

            // Campo para pegar token
            TextField txtToken = new TextField();
            txtToken.setPromptText("Pega tu token aquí");
            txtToken.setPrefWidth(350);
            vbox.getChildren().addAll(txtToken);

            // Botones OK/Cancel
            ButtonType okButton = new ButtonType("OK");
            ButtonType cancelButton = new ButtonType("Cancel");
            dialog.getDialogPane().getButtonTypes().addAll(okButton, cancelButton);

            dialog.getDialogPane().setContent(vbox);
            dialog.setResultConverter(button -> {
                if (button == okButton && !txtToken.getText().isBlank()) {
                    // Guardar token en variable de entorno para esta sesión
                    System.setProperty("ESIOS_TOKEN_CUSTOM", txtToken.getText());
                    return txtToken.getText();
                }
                return null;
            });

            dialog.showAndWait().ifPresent(tokenDialog -> {
                cargarPreciosEsiosConToken(stage, tokenDialog);
            });
            return;
        }

        cargarPreciosEsiosConToken(stage, token);
    }

    private void cargarPreciosEsiosConToken(Stage stage, String token) {
        // Deshabilitar botón mientras carga
        btnEsios.setDisable(true);
        btnEsios.setText("Cargando...");

        OffsetDateTime inicio = consumosCargados.get(0).fechaHora();
        OffsetDateTime fin = consumosCargados.get(consumosCargados.size() - 1).fechaHora();

        Task<Map<LocalDateTime, Double>> task = new Task<>() {
            @Override
            protected Map<LocalDateTime, Double> call() throws Exception {
                ProveedorEsios proveedor = new ProveedorEsios(token);
                return proveedor.preciosPorHora(inicio, fin, 8741); // 8741 = Península
            }
        };

        task.setOnSucceeded(e -> {
            Map<LocalDateTime, Double> precios = task.getValue();
            double precioMedio = precios.values().stream().mapToDouble(d -> d).average().orElse(0.0);
            double precioMin = precios.values().stream().mapToDouble(d -> d).min().orElse(0.0);
            double precioMax = precios.values().stream().mapToDouble(d -> d).max().orElse(0.0);

            // Detectar si los precios parecen sospechosos (todos iguales o rango muy pequeño)
            boolean preciosSospechosos = (precioMax - precioMin) < 0.001;

            txtPrecioKwh.setText(Formatos.precioKwh(precioMedio) + " €/kWh (media " + precios.size() + "h)");
            txtPrecioKwh.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            preciosEsios = precios;
            btnEsios.setDisable(false);
            btnEsios.setText("Cargar de ESIOS");

            String msg = "CSV OK: " + consumosCargados.size() + " horas | Precios: ESIOS hora a hora (media " + Formatos.precioKwh(precioMedio) + " €/kWh, rango " + Formatos.precioKwh(precioMin) + "-" + Formatos.precioKwh(precioMax) + ")";
            if (preciosSospechosos) {
                msg += " ⚠️ Precios casi constantes - verifica token/fechas";
            }
            lblEstadoCsv.setText(msg);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            mostrarAlerta("Error ESIOS", "No se pudieron descargar los precios: " + ex.getMessage());
            btnEsios.setDisable(false);
            btnEsios.setText("Cargar de ESIOS");
            lblEstadoCsv.setText("CSV OK: " + consumosCargados.size() + " horas | Error cargando precios ESIOS");
        });

        executor.submit(task);
    }

    // Variable para guardar precios ESIOS descargados
    private Map<LocalDateTime, Double> preciosEsios = null;

    private void calcularFactura() {
        if (consumosCargados == null || consumosCargados.isEmpty()) {
            mostrarAlerta("Error", "Primero debes cargar un fichero CSV de consumo válido.");
            return;
        }

        try {
            int dias = Integer.parseInt(txtDias.getText().trim());
            double p1 = Double.parseDouble(txtPotenciaP1.getText().replace(',', '.'));
            double p2 = Double.parseDouble(txtPotenciaP2.getText().replace(',', '.'));
            double precioP1 = Double.parseDouble(txtPrecioP1.getText().replace(',', '.'));
            double precioP2 = Double.parseDouble(txtPrecioP2.getText().replace(',', '.'));
            double alquiler = Double.parseDouble(txtAlquiler.getText().replace(',', '.'));
            double impuesto = Double.parseDouble(txtImpuesto.getText().replace(',', '.'));
            double iva = Double.parseDouble(txtIva.getText().replace(',', '.'));

            // Determinar qué precios usar: ESIOS descargados o precio manual
            Map<LocalDateTime, Double> precios;
            String fuentePrecios;
            if (preciosEsios != null && !preciosEsios.isEmpty()) {
                precios = preciosEsios;
                fuentePrecios = "ESIOS (hora a hora)";
            } else {
                // Usar precio manual guardado (el campo de texto puede tener formato con "€/kWh (media Xh)")
                double precioKwh = precioManualKwh;
                precios = new HashMap<>();
                for (ConsumoHora c : consumosCargados) {
                    precios.put(c.fechaHora().toLocalDateTime(), precioKwh);
                }
                fuentePrecios = "Manual (precio fijo)";
            }

            DatosEntrada datos = new DatosEntrada(
                    consumosCargados, precios, dias, p1, p2, precioP1, precioP2, alquiler, impuesto, iva
            );

            CalculadoraFactura calculadora = new CalculadoraFactura();
            Factura factura = calculadora.calcular(datos);

            double precioMedio = factura.kwhTotal() == 0 ? 0 : factura.energia() / factura.kwhTotal();

            // Validar que se usaron precios reales (no todos iguales) cuando es ESIOS
            if ("ESIOS (hora a hora)".equals(fuentePrecios) && preciosEsios != null && !preciosEsios.isEmpty()) {
                double min = preciosEsios.values().stream().mapToDouble(d -> d).min().orElse(0.0);
                double max = preciosEsios.values().stream().mapToDouble(d -> d).max().orElse(0.0);
                if (max - min < 0.001) {
                    // Precios sospechosamente constantes
                    mostrarAlerta("Advertencia", "Los precios de ESIOS son casi constantes (min=" + Formatos.precioKwh(min) +
                        ", max=" + Formatos.precioKwh(max) + "). Verifica que el token es válido y la fecha tiene datos.");
                }
            }

            StringBuilder sb = new StringBuilder();
            sb.append("==============================================\n");
            sb.append("            DESGLOSE DE TU FACTURA\n");
            sb.append("==============================================\n");
            sb.append(String.format("Consumo total ........ %10s kWh\n", Formatos.kwh(factura.kwhTotal())));
            sb.append(String.format("Fuente precios ...... %10s\n", fuentePrecios));
            sb.append(String.format("Precio medio ......... %10s EUR/kWh\n", Formatos.precioKwh(precioMedio)));
            sb.append("----------------------------------------------\n");
            sb.append(String.format("Energía .............. %10s EUR\n", Formatos.dinero(factura.energia())));
            sb.append(String.format("Potencia ............. %10s EUR\n", Formatos.dinero(factura.potencia())));
            sb.append(String.format("Impuesto eléctrico ... %10s EUR\n", Formatos.dinero(factura.impuestoElectrico())));
            sb.append(String.format("Alquiler contador .... %10s EUR\n", Formatos.dinero(factura.alquilerContador())));
            sb.append("----------------------------------------------\n");
            sb.append(String.format("BASE IMPONIBLE ....... %10s EUR\n", Formatos.dinero(factura.baseImponible())));
            sb.append(String.format("IVA (%s%%) ........... %10s EUR\n", Formatos.porcentaje(iva), Formatos.dinero(factura.iva())));
            sb.append("==============================================\n");
            sb.append(String.format("TOTAL A PAGAR ........ %10s EUR\n", Formatos.dinero(factura.total())));
            sb.append("==============================================\n");

            txtResultado.setText(sb.toString());

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Por favor, introduce números válidos en los campos numéricos.");
        } catch (Exception e) {
            mostrarAlerta("Error de cálculo", e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
