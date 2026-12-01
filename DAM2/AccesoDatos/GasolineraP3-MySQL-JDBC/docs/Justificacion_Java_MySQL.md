# Justificación de decisiones: Modelo Java ↔ MySQL

---

## 1. Estrategia general: Separación de capas

**Decisión**: Modelo de dominio (POJOs) **sin dependencias de BD**, capa de persistencia aislada detrás de interfaz `Almacenamiento` (Strategy Pattern).

**Justificación**:
- El enunciado exige que la nueva persistencia MySQL **conviviera con CSV y JSON** sin perder funcionalidad (línea 11).
- Strategy permite intercambiar `GestionFicherosCSV` / `GestionFicherosJSON` / futura implementación MySQL sin tocar lógica de negocio (`GestionClientes`, `GestionPagos`).
- Cumple "separación entre el modelo, la lógica de la aplicación y los mecanismos de almacenamiento" (línea 11).

---

## 2. Clave primaria técnica vs clave de negocio

**Decisión**: Todas las tablas usan `id INT AUTO_INCREMENT` (PK técnica). Códigos/referencias de negocio = `VARCHAR UNIQUE NOT NULL`.

**Justificación**:
- ENUNCIADO.md línea 137: *"Todas las tablas, incluidas las que representen asociaciones, asignaciones, líneas e históricos, tendrán una clave primaria formada por un único entero autoincremental. Las referencias comerciales y los números de negocio deberán mantener las condiciones de unicidad del caso aunque no sean claves primarias."*
- PK técnica estable (no cambia) facilita FKs y joins. Claves de negocio mutables (código estación, referencia producto) quedan como UNIQUE.

---

## 3. Modelo Producto: Herencia vs Composición

**Decisión**: **Herencia** — `Producto` (abstracto) → `ProductoEnvasado` / `ProductoGranel`.

**Justificación**:
- ENUNCIADO.md línea 63: *"El proceso que prepara una línea de ticket debe poder trabajar con productos de ambas modalidades sin repetir en él todas las decisiones sobre cómo se vende cada uno."*
- Línea 155: *"Justificad especialmente cómo representaréis las modalidades estables de producto... aportar el comportamiento necesario, no limitarse a reproducir columnas."*
- Polimorfismo natural para:
  - `validarCantidad(BigDecimal)`: entero > 0 (envasado) vs múltiplo de `precisionPesada` (granel)
  - `calcularImporte(BigDecimal)`: cantidad × precio con redondeo común
- Tabla única `producto` con CHECK `chk_producto_datos_modalidad` que obliga columnas según modalidad.

---

## 4. Relación 1:1 Estación ↔ FichaFacturación

**Decisión**: PK técnica en ambas tablas + `ficha_facturacion.estacion_id UNIQUE NOT NULL FK` + **transacción atómica** para alta conjunta.

**Justificación**:
- ENUNCIADO.md línea 23: *"Una estación debe tener exactamente una ficha... La empresa considera que ambas forman una única alta: no admite estaciones sin su ficha ni fichas independientes... Si el procedimiento de alta requiere pasos intermedios, estos no deben dejar una operación confirmada incompleta."*
- BD no soporta ASSERTION multi-tabla → transacción en la capa de persistencia garantiza atomicidad.

---

## 5. Funciones empleado: PeriodoFuncion + tablas detalle

**Decisión**: Tabla `periodo_funcion` (historial genérico) + 4 tablas detalle (`periodo_cajero`, `periodo_expendedor`, `periodo_responsable`, `periodo_jefe`) con FK compuesta `(periodo_id, funcion)`.

**Justificación**:
- ENUNCIADO.md líneas 35-41: funciones con datos específicos propios (límite devoluciones, acreditación, presupuesto, nivel autorización).
- Línea 39: *"No se admiten periodos solapados de una misma función... aunque sí puede ejercer funciones diferentes simultáneamente."*
- Trigger `sp_comprobar_periodo` evita solapes misma función; funciones distintas a la vez SÍ permitidas.
- FK compuesta impide que un detalle cuelgue de periodo de otra función.

---

## 6. Supervisión empleado: FK autoreferenciada + trigger ciclos

**Decisión**: `empleado.supervisor_id FK → empleado(id) ON DELETE SET NULL` + trigger `trg_empleado_supervisor` (BEFORE UPDATE) que recorre cadena y detecta ciclos.

**Justificación**:
- ENUNCIADO.md línea 43: *"Nadie puede supervisarse a sí mismo ni depender, directa o indirectamente, de alguien que esté bajo su supervisión."*
- MySQL no permite CHECK con subquery ni FK con ON DELETE SET NULL + CHECK → trigger BEFORE UPDATE es la única forma en BD.
- Trigger solo en UPDATE: "un empleado recién insertado aún no tiene subordinados".

---

## 7. Tarjetas fidelización: cliente_id NULL UNIQUE + CHECK coherencia

**Decisión**: `tarjeta_fidelizacion.cliente_id NULL UNIQUE` + `CHECK ((cliente_id IS NULL AND fecha_asignacion IS NULL) OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL))`.

**Justificación**:
- ENUNCIADO.md línea 51: *"Un cliente puede no tener tarjeta o tener una sola, y una tarjeta puede estar sin asignar o pertenecer a un único cliente."*
- MySQL permite múltiples NULL en UNIQUE → varias tarjetas libres.
- CHECK obliga coherencia: sin cliente = sin fecha asignación; con cliente = con fecha.

---

## 8. Acuerdos suministro: proveedor+producto UNIQUE + triggers "no dejar sin acuerdos"

**Decisión**: `acuerdo_suministro` UNIQUE `(proveedor_id, producto_id)` + triggers `trg_acuerdo_ultimo_del/upd` (BEFORE DELETE/UPDATE).

**Justificación**:
- ENUNCIADO.md línea 73: *"Todo proveedor registrado debe suministrar al menos un producto y todo producto del catálogo debe tener al menos un proveedor... No se puede confirmar un alta incompleta ni eliminar el último acuerdo dejando aislado al proveedor o al producto."*
- Trigger BEFORE DELETE/UPDATE lanza SIGNAL 45000 si queda huérfano.
- Alta conjunta en transacción para crear proveedor + primer acuerdo atómico.

---

## 9. Ventas y líneas: transacción obligatoria + precio copiado

**Decisión**: `venta` + `linea_venta` (precio_unitario copiado, importe GENERATED STORED) + transacción para alta venta+≥1 línea.

**Justificación**:
- ENUNCIADO.md línea 89: *"Una venta registrada contiene al menos una línea."*
- Línea 91: *"Cada línea conserva el precio unitario realmente aplicado... El precio del catálogo puede cambiar después: esos cambios no deben recalcular ni modificar tickets anteriores."*
- `precio_unitario` en línea congela precio histórico. Importe `GENERATED STORED` asegura redondeo consistente.

---

## 10. Pagos: tabla nueva normalizada + DTO separado para legacy

**Decisión**: Nueva tabla `pago` (id, venta_id, importe, fecha_hora, medio_pago, estado_cobro) + DTO nuevo, **mantener `Pagos.java` legacy intacto** para CSV/JSON.

**Justificación**:
- ENUNCIADO.md línea 93: *"La información de cobro se integrará con Pagos... No se deben perder los campos ni los comportamientos que Pagos ya tuviera en la práctica anterior. Documentad cómo encaja la nueva información con el modelo existente, sin reinterpretar ni transformar silenciosamente los registros antiguos."*
- Modelo relacional normalizado (1 venta = N pagos) convive con DTO legacy plano.

---

## 11. Devoluciones: reglas en la capa de persistencia, BD solo integridad básica

**Decisión**: Tabla `devolucion` con FK a `linea_venta` + reglas de negocio (cantidad ≤ comprada, unidades enteras/precisión pesada, importe = precio original, redondeo acumulado ≤ total línea) en la **capa de persistencia**.

**Justificación**:
- ENUNCIADO.md líneas 99-109: reglas complejas que requieren comprobar devoluciones anteriores, concurrencia, redondeo acumulado.
- Línea 109: *"La regla que impide devolver más de lo comprado debe quedar recogida en el diseño. Su implementación completa... se abordará posteriormente."*
- BD garantiza FK e integridad básica; lógica compleja en capa de persistencia.

---

## 12. Trigger historial precios: obligatorio en BD

**Decisión**: Trigger `trg_producto_precio` (AFTER UPDATE ON producto) que inserta en `historial_precio` solo si `NEW.precio_venta <> OLD.precio_venta`.

**Justificación**:
- ENUNCIADO.md líneas 119-131: obligatorio, en BD (no en Java), solo cambios reales, dentro de transacción (rollback revierte historial), no salta en creación ni en otros campos.

---

## 13. Conexión: DriverManager + transacciones manuales

**Decisión**: `DriverManager.getConnection()` con métodos para transacciones manuales. Sin pool (HikariCP).

**Justificación**:
- Entorno académico, 1 conexión concurrente. Pool añade complejidad y dependencias innecesarias.
- Transacciones manuales = patrón clásico, control total.

---

## 14. Excepciones tipadas capa persistencia

**Decisión**: Jerarquía `PersistenciaException` → `DuplicateKeyException`, `NotFoundException`, `IntegrityException`. Mapeo `SQLState 23000` → `DuplicateKey`, `45000` → `Integrity`.

**Justificación**:
- Permite capturar excepciones específicas en UI para mensajes amigables ("código duplicado").
- Separa errores de BD (recuperables) de bugs de programación.

---

## 15. Docker auto-init para entorno reproducible

**Decisión**: `docker-compose.yml` monta `./sql:/docker-entrypoint-initdb.d/` → MySQL ejecuta `01_esquema.sql`, `02_triggers.sql`, `03_datos.sql` en primer arranque (volume vacío).

**Justificación**:
- ENUNCIADO.md línea 174: *"Podéis ejecutar y revisar estos scripts desde una herramienta SQL o desde la terminal."*
- Profesor levanta entorno con `docker compose up -d` sin ejecutar SQL manualmente.