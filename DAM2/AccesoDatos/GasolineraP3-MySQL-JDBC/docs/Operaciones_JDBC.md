# Operaciones de persistencia futuras (capa de persistencia)
---

## Operación 1: Registrar venta completa (cabecera + líneas + pagos)

### Descripción
Registra una nueva venta de tienda con al menos una línea, y opcionalmente sus pagos iniciales, en una única transacción atómica.

### Datos de entrada

```java
// Cabecera venta
String referenciaTicket;     // único empresa, ej: "TICK-2026001"
int estacionId;              // FK estación (obligatorio)
int empleadoId;              // FK empleado que registra (obligatorio)
Integer clienteId;           // FK cliente (null = venta anónima)
LocalDateTime fechaHora;     // fecha/hora venta
List<LineaVentaInput> lineas; // ≥ 1 línea (ver abajo)
List<PagoInput> pagos;       // 0..N pagos iniciales (opcional)

// Cada línea
class LineaVentaInput {
    int productoId;          // FK producto
    int numeroOrden;         // 1, 2, 3... único por venta
    BigDecimal cantidad;     // > 0, válida según modalidad producto
    // precioUnitario se COPIA del catálogo al insertar
}

// Cada pago
class PagoInput {
    BigDecimal importe;      // > 0
    LocalDateTime fechaHora; // fecha/hora pago
    String medioPago;        // EFECTIVO, TARJETA, MIXTO, etc.
    String estadoCobro;      // COBRADO, PENDIENTE (normalmente COBRADO)
}
```

### Reglas a respetar

| Regla | Tipo | Validación |
|-------|------|------------|
| Referencia ticket única | BD | `UNIQUE (referencia_ticket)` |
| Estación/empleado existen | BD | FK RESTRICT |
| Cliente existe (si no null) | BD | FK RESTRICT |
| ≥ 1 línea | Persistencia | Validar `lineas.size() >= 1` antes de insert |
| Producto existe y ACTIVO | Persistencia | SELECT estado antes, lanzar excepción si RETIRADO |
| Cantidad válida según modalidad | Persistencia | `Producto.validarCantidad(cantidad)` polimórfico |
| Precio unitario = catálogo actual | Persistencia | Copiar `producto.precio_venta` a `linea_venta.precio_unitario` |
| Número orden único por venta | BD | `UNIQUE (venta_id, numero_orden)` |
| Si hay pagos: Σ importes ≤ total líneas | Persistencia | Sumar importes vs suma importes líneas |
| Transacción atómica | Persistencia | Transacción → insert venta + líneas + pagos → commit / rollback |
| Estado cobro inicial | Persistencia | `PENDIENTE` si Σ pagos < total; `PAGADA` si Σ pagos = total |

### Flujo en capa de persistencia
```java
Transacción tx = persistencia.beginTx();
try {
    // 1. Insert venta (devuelve id autogenerado)
    int ventaId = ventaDAO.insert(venta, tx);
    
    // 2. Para cada línea: copiar precio catálogo + insert
    for (LineaVentaInput l : lineas) {
        Producto prod = productoDAO.findById(l.productoId, tx);
        prod.validarCantidad(l.cantidad); // polimórfico
        BigDecimal precio = prod.getPrecioVenta();
        lineaDAO.insert(new LineaVenta(ventaId, l.productoId, l.numeroOrden, l.cantidad, precio), tx);
    }
    
    // 3. Insert pagos si hay
    for (PagoInput p : pagos) {
        pagoDAO.insert(new PagoJDBC(ventaId, p.importe, p.fechaHora, p.medioPago, p.estadoCobro), tx);
    }
    
    // 4. Actualizar estado_cobro venta según suma pagos
    BigDecimal totalLineas = lineaDAO.sumImporteByVenta(ventaId, tx);
    BigDecimal totalPagos = pagoDAO.sumImporteByVenta(ventaId, tx);
    String estado = totalPagos.compareTo(totalLineas) >= 0 ? "PAGADA" : "PENDIENTE";
    ventaDAO.updateEstadoCobro(ventaId, estado, tx);
    
    persistencia.commit(tx);
} catch (Exception e) {
    persistencia.rollback(tx);
    throw e;
}
```

---

## Operación 2: Procesar devolución (parcial o total) de una línea vendida

### Descripción
Registra una devolución sobre una línea de venta ya pagada, validando cantidad, importe y redondeo acumulado.

### Datos de entrada

```java
int lineaVentaId;           // FK línea venta (debe existir)
BigDecimal cantidad;        // > 0, válida según modalidad producto
String motivo;              // descripción motivo
LocalDateTime fechaHora;    // ahora
int empleadoId;             // FK empleado que acepta (obligatorio)
boolean aptaReventa;        // true/false
// importeReintegrado se CALCULA en capa de persistencia
```

### Reglas a respetar

| Regla | Tipo | Validación |
|-------|------|------------|
| Venta de la línea está PAGADA | Persistencia | `ventaDAO.findByLinea(lineaVentaId).estadoCobro == "PAGADA"` |
| Cantidad > 0 | Persistencia | `cantidad.compareTo(BigDecimal.ZERO) > 0` |
| Cantidad válida según modalidad | Persistencia | `producto.validarCantidad(cantidad)` (polimórfico) |
| Cantidad ≤ (comprada - Σ devoluciones previas) | Persistencia | `cantidad <= linea.cantidad - devolucionDAO.sumCantidadByLinea(lineaVentaId)` |
| Importe = cantidad × precio_unitario_original (línea) | Persistencia | `cantidad.multiply(linea.precioUnitario).setScale(2, ROUND_HALF_UP)` |
| Redondeo acumulado ≤ importe total línea | Persistencia | `importeDevolucion + devolucionDAO.sumImporteByLinea(lineaVentaId) <= linea.importe` |
| Apta reventa registrada | BD | `apta_reventa BOOLEAN NOT NULL` |
| Transacción atómica | Persistencia | Transacción → insert devolucion → commit / rollback |

### Flujo en capa de persistencia
```java
Transacción tx = persistencia.beginTx();
try {
    // 1. Cargar línea venta + producto + venta
    LineaVenta linea = lineaDAO.findById(lineaVentaId, tx);
    Producto prod = productoDAO.findById(linea.getProductoId(), tx);
    Venta venta = ventaDAO.findById(linea.getVentaId(), tx);
    
    // 2. Validar venta pagada
    if (!"PAGADA".equals(venta.getEstadoCobro())) throw new IntegrityException("Venta no pagada");
    
    // 3. Validar cantidad según modalidad (polimórfico)
    if (!prod.validarCantidad(cantidad)) throw new IntegrityException("Cantidad inválida para modalidad");
    
    // 4. Validar cantidad ≤ comprada - ya devuelta
    BigDecimal yaDevuelta = devolucionDAO.sumCantidadByLinea(lineaVentaId, tx);
    if (cantidad.add(yaDevuelta).compareTo(linea.getCantidad()) > 0) 
        throw new IntegrityException("Supera cantidad comprada");
    
    // 5. Calcular importe (precio original de la línea)
    BigDecimal importe = cantidad.multiply(linea.getPrecioUnitario()).setScale(2, ROUND_HALF_UP);
    
    // 6. Validar redondeo acumulado
    BigDecimal yaReintegrado = devolucionDAO.sumImporteByLinea(lineaVentaId, tx);
    if (importe.add(yaReintegrado).compareTo(linea.getImporte()) > 0)
        throw new IntegrityException("Supera importe de la línea");
    
    // 7. Insert devolución
    devolucionDAO.insert(new Devolucion(lineaVentaId, cantidad, motivo, LocalDateTime.now(),
                                        empleadoId, importe, aptaReventa), tx);
    
    persistencia.commit(tx);
} catch (Exception e) {
    persistencia.rollback(tx);
    throw e;
}
```

---

## Operación 3: Cambiar responsable de incidencia + validar empleado existe

### Descripción
Asigna o cambia el empleado responsable de una incidencia, validando que el empleado existe y pertenece a la misma estación (opcional: que tenga función JEFE/RESPONSABLE).

### Datos de entrada

```java
int incidenciaId;           // FK incidencia
Integer nuevoResponsableId; // FK empleado (null = sin asignar)
// si null → quitar responsable; si not null → asignar
```

### Reglas a respetar

| Regla | Tipo | Validación |
|-------|------|------------|
| Incidencia existe | BD | FK → excepción si no existe |
| Empleado existe (si not null) | BD | FK `empleado(id)` RESTRICT |
| Opcional: empleado en misma estación | Persistencia | `empleado.estacionId == incidencia.estacionId` |
| Opcional: empleado tiene función JEFE/RESPONSABLE activa | Persistencia | `periodoFuncionDAO.findByEmpleadoFuncionActiva(empId, "JEFE")` o "RESPONSABLE" |
| Transacción simple | Persistencia | 1 UPDATE (no multi-tabla) |

### Flujo en capa de persistencia
```java
Transacción tx = persistencia.beginTx();
try {
    // 1. Validar incidencia
    Incidencia inc = incidenciaDAO.findById(incidenciaId, tx);
    
    // 2. Si hay nuevo responsable, validar
    if (nuevoResponsableId != null) {
        Empleado emp = empleadoDAO.findById(nuevoResponsableId, tx);
        
        // Opcional: misma estación
        if (emp.getEstacionId() != inc.getEstacionId())
            throw new IntegrityException("Empleado no pertenece a la estación de la incidencia");
        
        // Opcional: función JEFE/RESPONSABLE activa
        boolean tieneFuncion = periodoFuncionDAO.findByEmpleadoFuncionActiva(nuevoResponsableId, "JEFE", tx).size() > 0
                            || periodoFuncionDAO.findByEmpleadoFuncionActiva(nuevoResponsableId, "RESPONSABLE", tx).size() > 0;
        if (!tieneFuncion)
            throw new IntegrityException("Empleado no tiene función JEFE/RESPONSABLE activa");
    }
    
    // 3. Actualizar
    inc.setResponsableId(nuevoResponsableId);
    incidenciaDAO.update(inc, tx);
    
    persistencia.commit(tx);
} catch (Exception e) {
    persistencia.rollback(tx);
    throw e;
}
```

---

## Resumen de operaciones

| Operación | Tablas afectadas | Transacción | Complejidad |
|-----------|------------------|-------------|-------------|
| 1. Registrar venta completa | venta, linea_venta, pago | Sí (multi-tabla, ≥1 línea + 0..N pagos) | Alta |
| 2. Procesar devolución | devolucion (lee venta, linea_venta, producto) | Sí (validaciones complejas) | Alta |
| 3. Cambiar responsable incidencia | incidencia (lee empleado, opcional periodo_funcion) | Sí (simple, 1 UPDATE) | Media |

Todas usan transacciones (`beginTx()/commit()/rollback()`) y DAOs que reciben `Connection` para atomicidad.