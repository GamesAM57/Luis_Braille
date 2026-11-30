# GasolineraP3-MySQL-JDBC - Sistema de Gestión de Gasolinera con MySQL (Fase 1 + 2 inicio)

## Estructura del Proyecto

```
GasolineraP3-MySQL-JDBC/
├── .gitignore
├── .idea/                          # Configuración IntelliJ IDEA
│   ├── .gitignore
│   ├── misc.xml                    # JDK 21
│   ├── modules.xml
│   └── vcs.xml
├── nbproject/                      # Configuración NetBeans
│   ├── build-impl.xml
│   ├── genfiles.properties
│   ├── project.properties
│   └── project.xml
├── Cambios.md                      # Registro de cambios
├── Readme.md                       # Este archivo
├── Gasolinera.iml
├── GasolineraP2.iml
├── datos/                          # Archivos CSV (P1/P2)
│   ├── clientes.csv
│   └── pagos.csv
├── datosJSON/                      # Archivos JSON (P2)
│   ├── clientes.json
│   └── pagos.json
├── sql/                            # Scripts SQL Fase 1 (orden de ejecución)
│   ├── 01_esquema.sql              # BD, tablas, PK/FK, constraints
│   ├── 02_triggers.sql             # Trigger historial de precios
│   ├── 03_datos.sql                # Datos de ejemplo
│   └── 04_comprobaciones.sql       # Pruebas con resultados esperados
└── src/                            # Modelo Java de dominio
    ├── Main.java                   # Punto de entrada (usa JSON actualmente)
    ├── Terminal.java               # Interfaz consola
    ├── Clientes.java               # Modelo cliente
    ├── Pagos.java                  # Modelo pago (compatibilidad CSV/JSON)
    ├── GestionClientes.java        # Lógica negocio clientes
    ├── GestionPagos.java           # Lógica negocio pagos
    ├── Almacenamiento.java         # Interface almacenamiento (Strategy)
    ├── GestionFicherosCSV.java     # Implementación CSV
    ├── GestionFicherosJSON.java    # Implementación JSON
    ├── MigraCSVToJSON.java         # Utilidad migración CSV → JSON
    ├── TestDAOs.java               # Test integración DAOs (no producción)
    ├── TestHC.java                 # Test HealthCheck conexión
    ├── dominio/                    # POJOs entidades BD
    │   ├── Estacion.java
    │   ├── FichaFacturacion.java
    │   └── Surtidor.java
    └── persistencia/               # Capa JDBC
        ├── ConnectionManager.java  # Singleton DriverManager + transacciones
        ├── HealthCheck.java        # Ping automático al arrancar
        ├── DaoException.java       # Excepciones capa persistencia
        ├── DuplicateKeyException.java
        ├── NotFoundException.java
        ├── IntegrityException.java
        └── dao/                    # DAOs (reciben Connection para tx)
            ├── EstacionDAO.java
            ├── FichaFacturacionDAO.java
            └── SurtidorDAO.java
```

## Descripción

**Fase 1 + inicio Fase 2 del caso práctico "Gasolinera + MySQL" (Acceso a Datos, 2º DAM).**

Este proyecto implementa el **diseño relacional completo** y el **modelo Java de dominio** para un sistema de gestión de gasolinera con persistencia en MySQL, manteniendo la convivencia con las implementaciones previas en CSV (P1) y JSON (P2).

### Qué incluye la Fase 1
- ✅ Esquema relacional completo (21 tablas): estaciones, fichas facturación, surtidores, personal (empleados, periodos, funciones, supervisión), clientes, tarjetas fidelización, productos (envasado/granel), proveedores, acuerdos, campañas, inscripciones, ventas, líneas, pagos, devoluciones, incidencias
- ✅ Trigger obligatorio: historial de precios de venta (`historial_precio`)
- ✅ Datos de ejemplo coherentes (≥5 registros por tabla principal, ≥10 líneas de venta)
- ✅ Scripts de comprobación con pruebas positivas y negativas
- ✅ Modelo Java de dominio (POJOs) sin dependencias de BD
- ✅ Interfaz `Almacenamiento` para abstraer almacenamiento (CSV/JSON/MySQL)
- ✅ Convivencia CSV + JSON + futuro MySQL sin perder funcionalidad

### Qué incluye la Fase 2 (inicio)
- ✅ Infraestructura JDBC: `ConnectionManager` (DriverManager simple + transacciones), `HealthCheck` (auto al arrancar)
- ✅ Excepciones tipadas: `DaoException`, `DuplicateKeyException`, `NotFoundException`, `IntegrityException`
- ✅ 3 DAOs con transacción 1:1: `EstacionDAO`, `FichaFacturacionDAO`, `SurtidorDAO`
- ✅ Dominio BD: `Estacion`, `FichaFacturacion`, `Surtidor`
- ✅ Docker MySQL 8.0 con auto-ejecución scripts SQL (`/docker-entrypoint-initdb.d/`)

### Qué NO incluye aún (Fase 2 - pendiente)
- ❌ 6 DAOs restantes: Empleado, Cliente, Producto, Proveedor, Campaña, Venta, Incidencia
- ❌ `GestionFicherosJDBC` implementando Strategy
- ❌ Modelo dominio completo (+15 clases, polimorfismo Producto)
- ❌ Tests JUnit (dominio + DAO)
- ❌ Docs entrega: `Justificacion_Java_MySQL.md`, `Reglas_Negocio.md`, `Operaciones_JDBC.md`, `AUDITORIA_IA.odt`
- ❌ Tabla `pago` + CHECK `tipo_combustible` con textos reales

## Clases Principales (Dominio actual - CSV/JSON)

### Main.java
Punto de entrada. Ejecuta migración CSV→JSON si procede, inicializa `GestionFicherosJSON`, contadores de IDs y bucle de menú.

### Terminal.java
Gestión de entrada/salida por consola (menús, lecturas, validaciones básicas).

### Clientes.java / Pagos.java
Modelos de datos para la funcionalidad CSV/JSON existente. **Nota**: `Pagos.java` mantiene la estructura legacy (id, idCliente, fechaRepostaje, importe, litros, combustible) distinta de la nueva tabla `pago` relacional (id, venta_id, importe, fecha_hora, medio_pago, estado_cobro).

### GestionClientes.java / GestionPagos.java
Lógica de negocio que opera sobre la interfaz `Almacenamiento` (polimorfismo CSV/JSON/MySQL futuro).

### Almacenamiento.java (Interface)
Contrato para almacenamiento: `getClientes()`, `getPagos()`, `guardarCliente()`, `guardarPago()`, `guardarTodosClientes()`, `guardarTodosPagos()`.

### GestionFicherosCSV.java / GestionFicherosJSON.java
Implementaciones concretas para CSV y JSON. Formato JSON personalizado con estructura tipada.

### MigraCSVToJSON.java
Utilidad interactiva: detecta CSV, pide confirmación, migra a JSON, informa registros migrados.

## Scripts SQL (Fase 1) — Orden de ejecución obligatorio

```bash
# 1. Esquema: BD, 18 tablas, PK/FK/UNIQUE/CHECK
mysql -u root -p < sql/01_esquema.sql

# 2. Trigger: historial_precio (AFTER UPDATE ON producto)
mysql -u root -p < sql/02_triggers.sql

# 3. Datos de ejemplo coherentes
mysql -u root -p < sql/03_datos.sql

# 4. Comprobaciones: pruebas positivas + negativas (errores esperados)
mysql -u root -p < sql/04_comprobaciones.sql
```

### Resumen de tablas (01_esquema.sql)
| Tabla | Propósito |
|-------|-----------|
| `estacion` | Estaciones (código único, datos fiscales/comerciales) |
| `ficha_facturacion` | Configuración facturación 1:1 con estación |
| `surtidor` | Equipos por estación (código global, nº visible, combustible, estado) |
| `empleado` | Personal adscrito a estación, supervisor opcional |
| `periodo_funcion` | Historial funciones (CAJERO, EXPENDEDOR, RESPONSABLE, JEFE) sin solape |
| `cliente` | Clientes registrados (código único, contacto opcional) |
| `tarjeta_fidelizacion` | Tarjetas (número único, 0:1 cliente, emisión/asignación) |
| `producto` | Catálogo (ref. única, precio, modalidad ENVASE/GRANEL, estado) |
| `proveedor` | Proveedores con acuerdo vigente |
| `acuerdo_suministro` | N:M proveedor-producto (precio compra, plazo) |
| `campana` | Campañas marketing (fechas, código único) |
| `inscripcion` | N:M cliente-campaña |
| `venta` | Cabecera ticket (estación, empleado, cliente opcional, ref. única) |
| `linea_venta` | Detalle (producto, nº orden, cantidad, **precio aplicado guardado**) |
| `pago` | 1 venta = 1..N pagos (importe, medio, estado cobro) |
| `devolucion` | Sobre línea pagada (parciales, importe = precio original) |
| `incidencia` | Ref única, estado, estación, responsable actual |
| `historial_precio` | **Trigger**: cambios reales de precio_venta |

## Requisitos

- **Java 21** (JDK 21)
- **MySQL 8.0.16+** (requerido para CHECK constraints funcionales)
- **MySQL Connector/J** (driver JDBC) — ✅ en `lib/mysql-connector-j.jar` (8.3.0)
- IntelliJ IDEA o NetBeans (configuraciones incluidas)

## Entorno y MySQL (para el profe)

### Levantar MySQL con Docker (recomendado)

```bash
# 1. Copiar template de credenciales y editar passwords
cp env .env

# 2. Levantar MySQL 8.0 con docker compose
docker compose up -d

# 3. Verificar estado
docker compose ps   # debe aparecer "healthy"

# 4. Scripts SQL: se ejecutan AUTOMÁTICAMENTE al primer arranque (volume vacío)
#    gracias a ./sql/ montado en /docker-entrypoint-initdb.d/
#    Si NO es primer arranque (ya hay datos), ejecutar manualmente:
mysql -u root -p < sql/01_esquema.sql
mysql -u root -p < sql/02_triggers.sql
mysql -u root -p < sql/03_datos.sql
# Password: root (del .env)

# 5. Preparar configuración Java JDBC
#    Copiar template y editar password real (no se sube al repo)
cp db.properties.template db.properties
# Editar db.properties y poner el password real (ej. usuario)

# Reset total (borra datos y vuelve a ejecutar SQL):
# docker compose down -v && docker compose up -d
```

### Configuración Java JDBC

- **Driver**: `mysql-connector-j-8.3.0.jar` en `lib/`
- **URL**: `jdbc:mysql://127.0.0.1:3306/gasolinera?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`
- **Credenciales**: en `db.properties` (username: `gasolinera_app`, password: `usuario`)
- **No subir** `db.properties` real ni `.env` al repositorio (están en `.gitignore`)

### Compilar y ejecutar (IntelliJ/NetBeans)

- **IntelliJ**: `File > Open` → seleccionar carpeta `GasolineraP3-MySQL-JDBC` → `Run > Main`
- **NetBeans**: `File > Open Project` → seleccionar carpeta (reconoce `nbproject/`) → `Run > Main`
- **Compilación manual**: `javac -d out -cp "lib/mysql-connector-j.jar" src/*.java` → `java -cp "out:lib/mysql-connector-j.jar" Main`

#### Si IntelliJ falla con "No suitable driver"

El driver MySQL está en `lib/mysql-connector-j.jar` y referenciado en el proyecto, pero a veces IntelliJ no lo incluye en el classpath de ejecución. Soluciones:

**Opción A: Añadir JAR manualmente en Run Configuration (funciona siempre)**
1. `Run > Edit Configurations...` → selecciona **Main**
2. En **Classpath** (abajo) → `+` → `JARs or directories`
3. Selecciona `lib/mysql-connector-j.jar` → `Apply` → `Run`

**Opción B: Marcar librería como Exported (puede no funcionar en algunos casos)**
1. `File > Project Structure` (`Cmd+;`) → **Modules** → **Dependencies**
2. Busca `mysql-connector-j` → marca el checkbox **Exported** (a la derecha)
3. `Apply` → `OK`
4. `Build > Rebuild Project`
5. Run Main

**Alternativa: Ejecutar desde terminal (siempre funciona)**
```bash
cd GasolineraP3-MySQL-JDBC
javac -d out -cp "lib/mysql-connector-j.jar" src/*.java
java -cp "out:lib/mysql-connector-j.jar" Main
```

### CSV y JSON

Al ejecutar `Main.java`:
1. `MigraCSVToJSON.menuMigracion(terminal)` detecta `datos/clientes.csv` y `datos/pagos.csv`
2. Si existen y no hay JSON, pide confirmación y migra a `datosJSON/`
3. Inicializa `GestionFicherosJSON` y carga desde `datosJSON/`
4. Menú interactivo funcional (crear/listar/buscar clientes, registrar/consultar pagos)

## Próximos pasos (Fase 2)

1. Implementar `GestionFicherosJDBC` con DAOs para todas las entidades
2. Completar modelo dominio: +15 clases (polimorfismo Producto)
3. Tests JUnit para dominio y DAO
4. Documentación entrega: `AGENTS.md`, `Justificacion_Java_MySQL.md`, `Reglas_Negocio.md`, `Operaciones_JDBC.md`, `AUDITORIA_IA.odt`