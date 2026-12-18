# Calculadora PVPC - Sostenibilidad (DAM2)

Aplicación JavaFX para el cálculo del coste de la luz (factura eléctrica PVPC) a partir de lecturas horarias en formato CSV.

## Estructura del proyecto

```text
calculadora/
├── data/
│   └── consumo-ejemplo-enero-2026.csv   // Fichero CSV de consumo horario
├── docs/
│   ├── CONTEXT.md                       // Documentación técnica
│   └── AGENTS.md                        // Reglas de trabajo
└── src/
    └── main/
        └── java/
            └── com/sostenibilidad/pvpc/
                ├── Main.java            // Lanzador JavaFX
                ├── model/               // Clases de dominio (Records)
                ├── service/             // Lógica de cálculo y lectura de ficheros
                ├── ui/                  // Interfaz gráfica JavaFX
                └── util/                // Formateo de moneda y números
```

## Requisitos y Compilación

- Java 17+
- JavaFX SDK 21 (o JDK con módulos JavaFX integrados).

### Compilar desde consola (IntelliJ / NetBeans se encargan automáticamente)

```bash
javac -d out $(find src -name "*.java")
java -cp out com.sostenibilidad.pvpc.Main
```

### Con Maven (recomendado)

```bash
mvn compile
mvn javafx:run
```

## Funcionalidades

- **Carga CSV automática**: Detecta ficheros CSV en `data/`, directorio actual o padre.
- **Precios PVPC hora a hora**: Descarga desde API ESIOS (indicador 1001, zona Península geo_id 8741) usando token personal.
- **Precio manual alternativo**: Si no se configura token ESIOS, usa precio fijo configurable.
- **Cálculo completo de factura**: Energía, potencia (P1/P2), impuesto eléctrico, alquiler contador, IVA y total.
- **Validación de datos**: Detecta precios sospechosos (constantes) y avisa al usuario.
- **Interfaz intuitiva**: JavaFX con feedback visual de estado, carga asíncrona y desglose detallado.

## Variables de entorno

- `ESIOS_TOKEN`: Token personal de [ESIOS](https://www.esios.ree.es/) para descargar precios reales.
- O usar la variable de sistema `ESIOS_TOKEN_CUSTOM` (configurable desde la app al pulsar "Cargar de ESIOS" sin token).

## Notas técnicas

- Las claves de precios usan `LocalDateTime` (hora local sin zona) para coincidir exactamente con el CSV (offset +01:00 en invierno, +02:00 en verano).
- La "Precio medio" del desglose es el **coste medio ponderado por tu consumo real**, no la media aritmética simple de precios de mercado.