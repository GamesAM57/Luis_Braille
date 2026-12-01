# GasolineraP3-MySQL-JDBC — Context Técnico (IA)

> Contexto para agentes IA. Léelo antes de tocar nada. 

---

## 1. Qué es y objetivo

- Caso práctico **Gasolinera + MySQL**.
- **App**: Java consola (`Main`, `Terminal`) gestiona clientes/pagos con CSV y JSON. Se añade MySQL JDBC como 3ª opción **sin romper las otras dos existentes**.
- **Fase 1**: diseño relacional, scripts SQL, modelo Java dominio base, trigger historial precios.
- **Fase 2**: implementar métodos JDBC (insert/select/update/delete), modelo dominio completo (+15 clases), DAOs, tests, docs entrega.
- **Entrega**: repo ordenado con Java compilable, modelo relacional + diccionario, scripts SQL, `README.md`, `AGENTS.md`, justificación Java↔MySQL, reglas negocio (garantizadas vs pendientes), 3 operaciones JDBC futuras, `AUDITORIA_IA.odt`.

---

## 2. Entorno y comandos
- **MySQL**: 8.0.16+ (requerido para CHECK constraints). Docker (recomendado) o local.
- **Docker** (recomendado para entorno idéntico):
  ```bash
  cp env .env                    # 1. Copiar template y editar passwords
  docker compose up -d           # 2. Levantar MySQL 8.0
  docker compose ps              # 3. Verificar "healthy"
  ```
- **BD setup** (orden obligatorio, BD vacía):
  ```bash
  mysql -u root -p < sql/01_esquema.sql
  mysql -u root -p < sql/02_triggers.sql
  mysql -u root -p < sql/03_datos.sql
  ```
- **Comprobaciones**: `sql/04_comprobaciones.sql` (ejecutar por secciones; contiene errores provocados a propósito).
- **Configuración Java JDBC**:
  ```bash
  cp db.properties.template db.properties   # Copiar template
  # Editar db.properties con password real (no se sube a git)
  ```
- **Conexión**: `jdbc:mysql://127.0.0.1:3306/gasolinera?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`. Credenciales en `db.properties` (template en repo, real en `.gitignore`), **nunca en código**.
- **Compilar/ejecutar**: "Run Main" en IntelliJ/NetBeans. Sin Gradle aún (pendiente migración).
- **Driver MySQL Connector/J**: ✅ en `lib/mysql-connector-j.jar` (8.3.0), classpath configurado en `.iml`.

---

## 3. Decisiones de diseño (NO deducibles del código)

| Tema | Decisión |
|------|----------|
| **PK técnica vs clave negocio** | Todas las tablas `id INT AI` (PK). Códigos/referencias = `VARCHAR UNIQUE NOT NULL` (no son PK). |
| **1:1 Estación–FichaFacturación** | `ficha_facturacion.estacion_id UNIQUE FK`. Alta transaccional (ambas o ninguna) — pendiente en `EstacionDAO`. |
| **Producto** | Tabla única con `modalidad ENUM(ENVASE,GRANEL)` + CHECK columnas propias. Modalidad inmutable (trigger). |
| **Precio histórico** | Se copia en `linea_venta.precio_unitario`. Total venta = suma líneas (no se guarda). |
| **Tarjeta fidelización** | `cliente_id NULL UNIQUE` → tarjeta sin asignar = sin cliente. |
| **Cliente** | email obligatorio, teléfono opcional. |
| **Supervisión** | `empleado.supervisor_id` FK self. Autosupervisión y ciclos → trigger (MySQL no permite CHECK con ON DELETE SET NULL). |
| **Borrado** | RESTRICT por defecto. CASCADE: estacion→ficha/surtidores, campana→inscripciones. SET NULL: supervisor, responsable incidencia. |
| **Decisiones libres** | Fecha inscripción campaña no validada contra fechas campaña; responsable incidencia puede ser de otra estación. |

---

## 4. Reglas que la BD NO impide (pendientes en Java, Fase 2)

- **Transacciones multi-tabla**: `setAutoCommit(false)` + commit/rollback en: estación+ficha, proveedor+primer acuerdo, producto+primer acuerdo, venta+≥1 línea, periodo+detalle.
- **Devoluciones**: solo venta ya pagada; total devuelto ≤ comprado (concurrencia); importe = precio venta original + redondeo que nunca supere importe línea.
- **Validar cantidad según modalidad**: envasado = entero positivo; granel = múltiplo de `precision_pesada`.
- **Venta → PAGADA** solo si Σ pagos = total líneas. Borrador trigger comentado en `02_triggers.sql` (espera tabla `pago`).
- **Pagos legacy**: `src/Pagos.java` tiene campos (id, idCliente, fechaRepostaje, importe, litros, combustible). Nueva tabla `pago` = (id, venta_id, importe, fecha_hora, medio_pago, estado_cobro). **No reinterpretar en silencio** — mantener compatibilidad CSV/JSON.

---

## 5. Modelo dominio (Fase 1 → Fase 2)

| Capa | Fase 1 (hecho) | Fase 2 (pendiente) |
|------|----------------|-------------------|
| Entidades | `Clientes`, `Pagos` | +15: `Estacion`, `FichaFacturacion`, `Surtidor`, `Empleado`, `PeriodoFuncion`, `Funcion(enum)`, `Supervision`, `TarjetaFidelizacion`, `Producto(abstract)`, `ProductoEnvasado`, `ProductoGranel`, `Proveedor`, `AcuerdoSuministro`, `Campana`, `Inscripcion`, `Venta`, `LineaVenta`, `PagoJDBC`, `Devolucion`, `Incidencia`, `HistorialPrecio` |
| Lógica | `GestionClientes`, `GestionPagos` | Mismos + nuevos servicios DAOs |
| Persistencia | `Almacenamiento` + CSV/JSON | + `GestionFicherosJDBC` + 9 DAOs |

---

## 6. Polimorfismo Producto (requisito explícito Fase 1)

```java
// Producto (abstract)
validarCantidad(BigDecimal) → boolean
calcularImporte(BigDecimal) → BigDecimal

// ProductoEnvasado: entero positivo
// ProductoGranel: múltiplo de precision_pesada
```
Demo breve en `Main` o test sin BD.

---

## 7. Esquema BD — Resumen (21 tablas)

| Entidad                    | Tabla                       | PK        | Reglas clave                                                                |
| -------------------------- | --------------------------- | --------- | --------------------------------------------------------------------------- |
| Estación                   | `estacion`                  | `id` (AI) | Código único, 1:1 con ficha_facturacion                                     |
| Ficha facturación          | `ficha_facturacion`         | `id` (AI) | 1:1 estricta con estación (transacción atómica)                             |
| Surtidor                   | `surtidor`                  | `id` (AI) | Código equipo único global, nº visible único por estación                   |
| Empleado                   | `empleado`                  | `id` (AI) | Adscripción a 1 estación, supervisor opcional (sin ciclos)                  |
| Periodo función            | `periodo_funcion`           | `id` (AI) | No solapar misma función; funciones: CAJERO, EXPENDEDOR, RESPONSABLE, JEFE  |
| Periodo cajero             | `periodo_cajero`            | `id` (AI) | Límite devoluciones; FK compuesta a periodo_funcion                         |
| Periodo expendedor         | `periodo_expendedor`        | `id` (AI) | Acreditación número/caducidad; FK compuesta a periodo_funcion               |
| Periodo responsable        | `periodo_responsable`       | `id` (AI) | Presupuesto compras; FK compuesta a periodo_funcion                         |
| Periodo jefe               | `periodo_jefe`              | `id` (AI) | Nivel autorización; FK compuesta a periodo_funcion                          |
| Cliente                    | `cliente`                   | `id` (AI) | Código único, contacto opcional                                             |
| Tarjeta fidelización       | `tarjeta_fidelizacion`      | `id` (AI) | Número único, 0:1 cliente, fecha emisión/asignación                         |
| Producto                   | `producto`                  | `id` (AI) | Ref. comercial única, modalidad fija: ENVASE / GRANEL                       |
| Proveedor                  | `proveedor`                 | `id` (AI) | Código único, ≥1 acuerdo vigente                                            |
| Acuerdo suministro         | `acuerdo_suministro`        | `id` (AI) | N:M proveedor-producto, precio compra, plazo                                |
| Campaña                    | `campana`                   | `id` (AI) | Código único, fechas inicio/fin                                             |
| Inscripción                | `inscripcion_campana`       | `id` (AI) | N:M cliente-campaña, sin duplicados                                         |
| Venta                      | `venta`                     | `id` (AI) | Ticket único empresa, estación, empleado, cliente opcional                  |
| Línea venta                | `linea_venta`               | `id` (AI) | Precio aplicado guardado (inmutable), nº orden único/ticket                 |
| Pago                       | `pago`                      | `id` (AI) | 1 venta = 1..N pagos, medio de pago, estados cobro                          |
| Devolución                 | `devolucion`                | `id` (AI) | Sobre línea de venta pagada, parciales sucesivas, importe = precio original |
| Incidencia                 | `incidencia`                | `id` (AI) | Ref única, estado, estación, responsable actual (0..1 empleado)             |
| Historial precios          | `historial_precio`          | `id` (AI) | **Trigger obligatorio**: solo cambios reales de precio venta                |

> Detalle completo: `sql/01_esquema.sql` (351 líneas), `sql/02_triggers.sql` (trigger `historial_precio`), `sql/03_datos.sql` (≥5 registros/tabla principal), `sql/04_comprobaciones.sql` (pruebas + errores esperados).

---

## 8. Checklist DAOs (orden de dependencias)


- [x] EstacionDAO + FichaFacturacionDAO + SurtidorDAO (transacción 1:1)
- [x] EmpleadoDAO + PeriodoFuncionDAO (no-solape, no-ciclos)
- [x] ClienteDAO + TarjetaFidelizacionDAO (asignar/liberar atómico, CHECK BD)
- [x] ProductoDAO (polimórfico: Envasado/Granel) — triggers inmutabilidad modalidad + historial precio probados
- [x] ProveedorDAO + AcuerdoSuministroDAO (trigger no-borrar-último-acuerdo probado)
- [ ] CampanaDAO + InscripcionDAO
- [ ] VentaDAO + LineaVentaDAO + PagoJDBCDAO + DevolucionDAO
- [ ] IncidenciaDAO + HistorialPrecioDAO
- [ ] EmpleadoDAO detalle (PeriodoCajero/Expendedor/Responsable/Jefe)
- [ ] CampanaDAO + InscripcionDAO
- [ ] VentaDAO + LineaVentaDAO + PagoJDBCDAO + DevolucionDAO
- [ ] IncidenciaDAO + HistorialPrecioDAO
- [ ] GestionFicherosJDBC (Strategy)


---

## 9. Límites del proyecto

**Siempre**
- Respetar funcionamiento CSV/JSON. Dominio sin SQL ni conexiones.
- Cambios mínimos, localizados; indicar fichero:línea.
- No reescribir ficheros completos
- Compilar tras cada cambio Java.

**Preguntar antes**
- Cambiar esquema, scripts, o decisiones de este fichero.
- Añadir dependencias o renombrar clases/ficheros existentes.
- Tocar clases ya existentes.
- **Ejecutar `git add` o `git commit`** — el usuario supervisa qué se sube y mensaje; el agente solo propone.

**Nunca**
- Desactivar FKs para ocultar fallo.
- Poner credenciales en código o subir `.env`/`db.properties` real.
- Borrar/reescribir `datos/` o `datosJSON/`.
- Inventar columnas/campos/nombres: si falta info, preguntar.
- Reinterpretar en silencio datos antiguos de pagos.
- Hacer `git add` o `git commit` sin confirmación del usuario.

---

## 10. Estado actual

**Hecho (Fase 1 + Infra JDBC + 9 DAOs)**
- Esquema (21 tablas), trigger `historial_precio`, datos ejemplo, comprobaciones
- Dominio base (12 clases: `Clientes`, `Pagos`, `GestionClientes`, `GestionPagos`, `Almacenamiento`, `GestionFicherosCSV`, `GestionFicherosJSON`, `Main`, `Terminal`, `MigraCSVToJSON`, `ConnectionManager`, `HealthCheck`)
- Dominio nuevo: `Estacion`, `FichaFacturacion`, `Surtidor`, `Empleado`, `PeriodoFuncion`, `Cliente`, `TarjetaFidelizacion`, `Producto` (abstracto), `ProductoEnvasado`, `ProductoGranel`, `Proveedor`, `AcuerdoSuministro`
- Excepciones DAO: `DaoException`, `DuplicateKeyException`, `NotFoundException`, `IntegrityException`
- DAOs: `EstacionDAO`, `FichaFacturacionDAO`, `SurtidorDAO` (tx 1:1), `EmpleadoDAO`, `PeriodoFuncionDAO` (triggers no-solape, no-ciclos), `ClienteDAO`, `TarjetaFidelizacionDAO` (asignar/liberar atómico, CHECK BD), `ProductoDAO` (polimórfico Envasado/Granel, triggers inmutabilidad + historial precio), `ProveedorDAO`, `AcuerdoSuministroDAO` (trigger no-borrar-último-acuerdo)
- Strategy pattern CSV/JSON funcionando (`Almacenamiento` interface)
- Infraestructura JDBC lista: `ConnectionManager` (DriverManager simple + tx), `HealthCheck` (auto al arrancar), `db.properties`, MySQL Connector/J 8.3.0 en `lib/`
- Docker MySQL 8.0 con `mysql_native_password` + auto-init SQL (`/docker-entrypoint-initdb.d/`)
- Graphify generado (91+ nodos)
- `AGENTS.md` con reglas de trabajo

**Pendiente Fase 2**
- [x] 9/9 DAOs base: EstacionDAO, FichaFacturacionDAO, SurtidorDAO, EmpleadoDAO, PeriodoFuncionDAO, ClienteDAO, TarjetaFidelizacionDAO, ProductoDAO, ProveedorDAO, AcuerdoSuministroDAO
- [ ] Modelo dominio completo (+15 clases: Campana, Inscripcion, Venta, LineaVenta, PagoJDBC, Devolucion, Incidencia, HistorialPrecio, PeriodoCajero/Expendedor/Responsable/Jefe)
- [ ] `GestionFicherosJDBC` implementando Strategy
- [ ] Tests JUnit (dominio + DAO)
- [ ] Docs entrega: `Justificacion_Java_MySQL.md`, `Reglas_Negocio.md`, `Operaciones_JDBC.md`, `AUDITORIA_IA.odt` (3 intervenciones IA)
- [ ] Tabla `pago` + CHECK `tipo_combustible` con textos reales (ver `sql/04_comprobaciones.sql` sección E)

---

## 11. Pendientes (tareas/objetivos)

- [ ] Decidir: conexión MySQL → HikariCP vs `DriverManager` simple
- [ ] Decidir: modelo Producto → herencia (`Producto` abstracto + `ProductoEnvasado`/`ProductoGranel`) vs composición (enum `Modalidad` + campos)
- [ ] Resolver: `Pagos.java` legacy vs nueva tabla `pago` → ¿DTO separado `PagoJDBC` o refactor?
- [ ] Diseñar: migración datos CSV/JSON → MySQL (inicial + sincro)
- [ ] Implementar: validación cantidades/importe por modalidad (polimorfismo)
- [ ] Crear: `DataSource` / clase conexión MySQL
- [ ] Añadir: driver MySQL Connector/J a `lib/` y classpath
- [ ] Actualizar: `Readme.md` (título dice "GasolineraP2")

---

## 12. Debates / Conversaciones no cerradas

### 1. Conexión MySQL: ¿Pool o simple?
- **Opción A**: HikariCP (estándar producción, más configuración)
- **Opción B**: `DriverManager.getConnection()` simple (suficiente para práctica, menos dependencias)
- **Contexto**: Entorno académico, una conexión concurrente. Credenciales en `.env` o properties fuera de repo.

### 2. Modelo Producto: herencia vs composición
- **Herencia**: `Producto` abstracto → `ProductoEnvasado` / `ProductoGranel` (polimorfismo natural para `validarCantidad()` y `calcularImporte()`)
- **Composición**: `Producto` con campo `Modalidad` enum + `PrecioPorUnidad` / `PrecisionPesada` (más plano, fácil mapeo JDBC)
- **Decisión pendiente**: el enunciado pide "polimorfismo" y "tratar ambas modalidades sin repetir decisiones"

### 3. Clase `Pagos` existente vs tabla `pago` nueva
- **Problema**: `Pagos.java` actual tiene campos: id, idCliente, fechaRepostaje, importe, litros, combustible (modelo SQLite P1/P2)
- **Nueva tabla `pago`**: id, venta_id, importe, fecha_hora, medio_pago, estado_cobro (modelo relacional normalizado)
- **Estrategia**: ¿Mantener `Pagos.java` como DTO legado para CSV/JSON y crear `PagoJDBC` nuevo? ¿O refactorizar `Pagos` para que sirva a ambos?
- **Restricción**: "No perder campos ni comportamientos previos de `Pagos`. Documentar cómo encaja lo nuevo sin reinterpretar/transformar en silencio registros antiguos"

### 4. Migración datos CSV/JSON → MySQL
- Pendiente definir estrategia: carga inicial única vs sincronización continua, manejo de IDs autoincrementales, conflictos de datos.

---

## 13. Referencias (fuente de verdad)

- `sql/01_esquema.sql` — esquema + restricciones
- `sql/02_triggers.sql` — trigger `historial_precio`
- `sql/03_datos.sql` — datos ejemplo
- `sql/04_comprobaciones.sql` — secciones D (errores esperados) y E (limitaciones)
- `Readme.md` / `Cambios.md` — docs + registro cambios
- `docs/context.md` — decisiones, debates, historial, estado (este archivo)
- `docs/AGENTS.md` — reglas comportamiento IA
- `docs/ENUNCIADO.md` — enunciado completo original
- `../../context.md` — portal global AccesoDatos

---

## 14. Errores ya sucedidos y soluciones (para futuro)

### 1. "No suitable driver found" en IntelliJ (driver MySQL no en classpath runtime)
**Síntoma**: `No suitable driver found for jdbc:mysql://...` al ejecutar Main/TestHC desde IntelliJ, pero funciona en terminal.
**Causa**: IntelliJ no incluye `lib/mysql-connector-j.jar` en el `-classpath` de la Run Configuration aunque esté en Dependencies.
**Solución (Opción A - funciona siempre)**:
1. `Run > Edit Configurations...` → selecciona Main/TestHC
2. En **Classpath** → `+` → `JARs or directories` → `lib/mysql-connector-j.jar`
**Alternativa (Opción B - puede fallar)**: `Project Structure > Modules > Dependencies` → marcar `mysql-connector-j` como **Exported** + Rebuild.
**Alternativa terminal (siempre funciona)**:
```bash
javac -d out -cp "lib/mysql-connector-j.jar" src/*.java
java -cp "out:lib/mysql-connector-j.jar" Main
```

### 2. "Access denied for user 'gasolinera_app'@'localhost'" (puerto 3306 ocupado)
**Síntoma**: Error 1045 al conectar desde host, pero `docker exec` funciona.
**Causa**: MySQL local de Homebrew (`mysqld` en `127.0.0.1:3306`) intercepta conexiones; bind más específico que Docker (`*:3306`).
**Solución**: `brew services stop mysql` (o `mysql@8.0` / `mysql@8.4`) para liberar puerto 3306.

### 3. MySQL 8.4 + `--default-authentication-plugin=mysql_native_password` crashea contenedor
**Síntoma**: Contenedor se reinicia en bucle, logs: `Could not open the mysql.plugin table`.
**Causa**: Plugin `mysql_native_password` deprecado/eliminado en MySQL 8.4.
**Solución**: Usar **MySQL 8.0** en `docker-compose.yml` (imagen `mysql:8.0`).

### 4. `serverTimezone=UTF-8` inválido
**Síntoma**: Warning o error de zona horaria.
**Causa**: UTF-8 es codificación, no zona horaria.
**Solución**: Usar `serverTimezone=UTC` o `serverTimezone=Europe/Madrid`.

### 5. Test DAO: "Duplicate entry" por colisión con datos de ejemplo
**Síntoma**: `Duplicate entry 'A' for key 'uq_ficha_serie'` al insertar en test.
**Causa**: `sql/03_datos.sql` ya pobló tablas; test usaba valores hardcodeados que chocan con UNIQUE.
**Solución**: Test usa valores únicos (`System.currentTimeMillis()`). En producción BD vacía → no pasa.
**Nota**: Docker auto-ejecuta `sql/*.sql` en `/docker-entrypoint-initdb.d/` solo **primer arranque** (volume vacío). Reset: `docker compose down -v && docker compose up -d`.

---

## 15. Cómo trabajar
- Una tarea cada vez; confirmar antes de continuar.
- Si script falla: pegar error completo + sentencia → proponer corr
  ección mínima.
- Respuestas cortas.
- No tocar archivos `.java` ni `.sql` sin confirmar.