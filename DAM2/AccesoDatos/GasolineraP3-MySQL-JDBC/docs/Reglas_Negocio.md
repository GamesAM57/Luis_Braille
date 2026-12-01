# Reglas de negocio: Garantizadas en BD vs Implementadas en capa de persistencia
---

## Convención

| Símbolo | Significado |
|---------|-------------|
| ✅ BD | Garantizada por restricción BD (PK, FK, UNIQUE, CHECK, TRIGGER) |
| ⚠️ BD+Persistencia | Parcial en BD, completada en capa de persistencia |
| 🔴 Persistencia | Implementada en capa de persistencia, BD no la impide |

---

## 1. Estaciones y surtidores

| Regla | Estado | Detalle |
|-------|--------|---------|
| Código estación único | ✅ BD | `UNIQUE (codigo)` |
| Estación tiene exactamente 1 ficha facturación | ⚠️ BD+Persistencia | FK UNIQUE `estacion_id` en ficha + transacción en persistencia |
| Ficha: código configuración, serie ticket, siguiente número únicos | ✅ BD | 3 UNIQUE en ficha_facturacion |
| Surtidor: código equipo único global | ✅ BD | `UNIQUE (codigo_equipo)` |
| Surtidor: número visible único por estación | ✅ BD | `UNIQUE (estacion_id, numero_visible)` |
| Surtidor pertenece a 1 estación | ✅ BD | FK `estacion_id` |
| Estación no puede quedarse sin surtidores | 🔴 Persistencia | Trigger BD no implementado (complejo), validar en persistencia antes de borrar último |

---

## 2. Personal y funciones

| Regla | Estado | Detalle |
|-------|--------|---------|
| Número interno empleado único | ✅ BD | `UNIQUE (numero_interno)` |
| Documento identidad único | ✅ BD | `UNIQUE (documento)` |
| Empleado adscrito a 1 estación | ✅ BD | FK `estacion_id` NOT NULL |
| Supervisor opcional, 1 solo, FK autoreferenciada | ✅ BD | `supervisor_id NULL FK → empleado(id) ON DELETE SET NULL` |
| Nadie se supervisa a sí mismo | ✅ BD | Trigger `trg_empleado_supervisor` BEFORE UPDATE |
| No ciclos supervisión (A→B→C→A) | ✅ BD | Trigger `trg_empleado_supervisor` recorre cadena |
| Funciones: CAJERO, EXPENDEDOR, RESPONSABLE, JEFE | ✅ BD | `CHECK (funcion IN (...))` |
| Periodo función: fecha_fin ≥ fecha_inicio | ✅ BD | `CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)` |
| No solape periodos MISMA función mismo empleado | ✅ BD | Trigger `sp_comprobar_periodo` + `trg_periodo_solape_ins/upd` |
| Funciones DISTINTAS simultáneas SÍ permitidas | ✅ BD | Trigger solo comprueba misma función |
| Detalle CAJERO: límite_devoluciones ≥ 0 | ✅ BD | `CHECK (limite_devoluciones >= 0)` |
| Detalle EXPENDEDOR: acreditación número + caducidad | ✅ BD | NOT NULL en ambas |
| Detalle RESPONSABLE: presupuesto ≥ 0 | ✅ BD | `CHECK (presupuesto >= 0)` |
| Detalle JEFE: nivel_autorizacion ≥ 1 | ✅ BD | `CHECK (nivel_autorizacion >= 1)` |
| FK compuesta (periodo_id, funcion) en tablas detalle | ✅ BD | Impide detalle en periodo de otra función |
| Empleado sin funciones temporalmente permitido | ✅ BD | `periodo_funcion` opcional |

---

## 3. Clientes y tarjetas

| Regla | Estado | Detalle |
|-------|--------|---------|
| Código cliente único | ✅ BD | `UNIQUE (codigo)` |
| Email obligatorio | ✅ BD | `email NOT NULL` |
| Teléfono opcional | ✅ BD | `telefono NULL` |
| Tarjeta: número único | ✅ BD | `UNIQUE (numero)` |
| Tarjeta sin asignar: cliente_id NULL, fecha_asignacion NULL | ✅ BD | `CHECK ((cliente_id IS NULL AND fecha_asignacion IS NULL) OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL))` |
| Tarjeta asignada a 1 solo cliente | ✅ BD | `UNIQUE (cliente_id)` (permite múltiples NULL) |
| Tarjeta no compartida, no 2 simultáneas | ✅ BD | UNIQUE cliente_id lo impide |
| Fecha emisión obligatoria | ✅ BD | `fecha_emision NOT NULL` |

---

## 4. Productos (modalidad inmutable)

| Regla | Estado | Detalle |
|-------|--------|---------|
| Referencia comercial única | ✅ BD | `UNIQUE (referencia)` |
| Precio venta > 0 | ✅ BD | `CHECK (precio_venta > 0)` |
| Estado: ACTIVO / RETIRADO | ✅ BD | `CHECK (estado IN ('ACTIVO','RETIRADO'))` |
| Modalidad: ENVASADO / GRANEL | ✅ BD | `CHECK (modalidad IN ('ENVASADO','GRANEL'))` |
| Modalidad inmutable (no cambia de por vida) | ✅ BD | Trigger `trg_producto_modalidad_fija` BEFORE UPDATE |
| ENVASADO → formato_envase NOT NULL, precision_pesada NULL | ✅ BD | `CHECK chk_producto_datos_modalidad` |
| GRANEL → precision_pesada NOT NULL > 0, formato_envase NULL | ✅ BD | `CHECK chk_producto_datos_modalidad` |
| Precio histórico copiado en línea venta | ✅ BD | `linea_venta.precio_unitario` NOT NULL (copia al vender) |
| Historial precios automático en cambios reales | ✅ BD | Trigger `trg_producto_precio` AFTER UPDATE |

---

## 5. Proveedores y acuerdos

| Regla | Estado | Detalle |
|-------|--------|---------|
| Código proveedor único | ✅ BD | `UNIQUE (codigo)` |
| Identificación fiscal única | ✅ BD | `UNIQUE (identificacion_fiscal)` |
| Proveedor + producto = acuerdo único | ✅ BD | `UNIQUE (proveedor_id, producto_id)` |
| Precio compra > 0 | ✅ BD | `CHECK (precio_compra > 0)` |
| Plazo entrega ≥ 0 | ✅ BD | `CHECK (plazo_entrega_dias >= 0)` |
| Todo proveedor ≥ 1 acuerdo | ⚠️ BD+Persistencia | Triggers `trg_acuerdo_ultimo_del/upd` + transacción en persistencia |
| Todo producto ≥ 1 acuerdo | ⚠️ BD+Persistencia | Triggers + transacción en persistencia |
| No borrar último acuerdo de proveedor/producto | ✅ BD | Triggers `trg_acuerdo_ultimo_del/upd` BEFORE DELETE/UPDATE |

---

## 6. Campañas e inscripciones

| Regla | Estado | Detalle |
|-------|--------|---------|
| Código campaña único | ✅ BD | `UNIQUE (codigo)` |
| Fecha fin ≥ fecha inicio | ✅ BD | `CHECK (fecha_fin >= fecha_inicio)` |
| Inscripción única (campaña + cliente) | ✅ BD | `UNIQUE (campana_id, cliente_id)` |
| Cliente debe estar registrado | ✅ BD | FK `cliente_id` |
| Campaña borrada → inscripciones CASCADE | ✅ BD | `ON DELETE CASCADE` en `fk_inscripcion_campana` |

---

## 7. Ventas, líneas y pagos

| Regla | Estado | Detalle |
|-------|--------|---------|
| Referencia ticket única empresa | ✅ BD | `UNIQUE (referencia_ticket)` |
| Venta en 1 estación, 1 empleado | ✅ BD | FKs `estacion_id`, `empleado_id` NOT NULL |
| Cliente opcional (venta anónima) | ✅ BD | `cliente_id NULL` |
| Estado cobro: PENDIENTE / PAGADA | ✅ BD | `CHECK (estado_cobro IN ('PENDIENTE','PAGADA'))` |
| Venta ≥ 1 línea | 🔴 Persistencia | Transacción en persistencia: insert venta + ≥1 línea atómico |
| Número orden único por venta | ✅ BD | `UNIQUE (venta_id, numero_orden)` |
| Orden ≥ 1 | ✅ BD | `CHECK (numero_orden >= 1)` |
| Precio unitario guardado (inmutable) | ✅ BD | `precio_unitario` NOT NULL en linea_venta |
| Importe = cantidad × precio (redondeo 2 dec) | ✅ BD | `importe GENERATED STORED AS (ROUND(cantidad * precio_unitario, 2))` |
| Precio catálogo cambia → tickets anteriores intactos | ✅ BD | precio_unitario copiado al crear línea |
| 1 venta = 1..N pagos | 🔴 Persistencia | Tabla `pago` creada, lógica en capa de persistencia |
| Pago: importe, fecha_hora, medio, estado | ✅ BD | Tabla `pago` creada (ver sql/04_comprobaciones.sql sección E) |
| Venta PAGADA solo si Σ pagos = Σ líneas | 🔴 Persistencia | Trigger borrador en 02_triggers.sql (pendiente tabla pago) |

---

## 8. Devoluciones

| Regla | Estado | Detalle |
|-------|--------|---------|
| Solo sobre línea de venta YA PAGADA | 🔴 Persistencia | BD no sabe si venta pagada (trigger pendiente) |
| Solo venta pagada | 🔴 Persistencia | Verificar estado_cobro = 'PAGADA' en persistencia |
| Cantidad ≤ comprada (acumulado devoluciones) | 🔴 Persistencia | Sumar devoluciones previas, validar en persistencia |
| Unidades enteras (envasado) / precisión pesada (granel) | 🔴 Persistencia | `Producto.validarCantidad()` polimórfico |
| Importe = precio original × cantidad + redondeo ≤ total línea | 🔴 Persistencia | Usar `linea_venta.precio_unitario` guardado |
| Redondeo acumulado no supera importe línea | 🔴 Persistencia | Controlar suma devoluciones parciales |
| Apta reventa registrado | ✅ BD | `apta_reventa BOOLEAN NOT NULL` |
| No borra línea original | ✅ BD | FK `linea_venta_id` RESTRICT |

---

## 9. Incidencias

| Regla | Estado | Detalle |
|-------|--------|---------|
| Referencia única | ✅ BD | `UNIQUE (referencia)` |
| Estado: ABIERTA / EN_CURSO / CERRADA | ✅ BD | `CHECK (estado IN ('ABIERTA','EN_CURSO','CERRADA'))` |
| Estación obligatoria | ✅ BD | FK `estacion_id` NOT NULL |
| Responsable actual opcional (1 empleado) | ✅ BD | `responsable_id NULL FK → empleado(id) ON DELETE SET NULL` |
| Responsable ≠ supervisor ni función | ✅ BD | Datos separados, sin FK cruzadas |

---

## 10. Historial precios (trigger obligatorio)

| Regla | Estado | Detalle |
|-------|--------|---------|
| Solo cambios REALES de precio_venta | ✅ BD | Trigger `trg_producto_precio`: `IF NEW.precio_venta <> OLD.precio_venta` |
| No salta en creación producto | ✅ BD | Trigger AFTER UPDATE (no INSERT) |
| No salta si mismo precio | ✅ BD | Comparación `<>` |
| No salta si cambia descripción/otros | ✅ BD | Solo compara precio_venta |
| Dentro de transacción (rollback revierte) | ✅ BD | Trigger AFTER UPDATE en misma transacción |

---

## Resumen

| Categoría | ✅ BD | ⚠️ BD+Persistencia | 🔴 Persistencia |
|-----------|-------|--------------------|-----------------|
| Estaciones/Surtidores | 7 | 1 | 1 |
| Personal/Funciones | 13 | 0 | 0 |
| Clientes/Tarjetas | 7 | 0 | 0 |
| Productos | 10 | 0 | 0 |
| Proveedores/Acuerdos | 6 | 2 | 0 |
| Campañas | 5 | 0 | 0 |
| Ventas/Líneas/Pagos | 8 | 1 | 4 |
| Devoluciones | 1 | 0 | 8 |
| Incidencias | 5 | 0 | 0 |
| Historial Precios | 5 | 0 | 0 |
| **TOTAL** | **73** | **4** | **13** |

**Pendientes en capa de persistencia**: 13 reglas (mayormente devoluciones, venta+líneas transacción, pagos, venta pagada).