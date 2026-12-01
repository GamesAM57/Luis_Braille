# Auditoría IA — Intervenciones relevantes

---

## Intervención 1: Decisión de diseño — Modelo Producto (Herencia vs Composición)

### Qué se pidió
> *"El enunciado pide polimorfismo para productos envasados/granel. ¿Herencia (Producto abstracto + subclases) o composición (enum Modalidad + campos)? Justifica."*

### Qué propuso la IA
**Herencia**: `Producto` (abstracto) → `ProductoEnvasado` / `ProductoGranel` con métodos polimórficos `validarCantidad(BigDecimal)` y `calcularImporte(BigDecimal)`.

**Argumentos**:
- ENUNCIADO.md línea 63: *"tratar conjuntamente productos de las dos modalidades sin repetir decisiones"*
- Línea 155: *"aportar el comportamiento necesario, no limitarse a reproducir columnas"*
- Polimorfismo natural para validación distinta (entero vs múltiplo precisión) e importe común
- Tabla única `producto` con CHECK `chk_producto_datos_modalidad` que ya obliga columnas según modalidad

### Qué se aceptó/modificó
**Aceptado tal cual**. Se implementó en el modelo de dominio (Fase 1):
- `Producto.java` abstracto con `validarCantidad()` y `calcularImporte()`
- `ProductoEnvasado.java`: `validarCantidad()` → entero positivo (`intValueExact()`)
- `ProductoGranel.java`: `validarCantidad()` → múltiplo de `precisionPesada` (resto = 0)
- Ambos heredan `calcularImporte()` = cantidad × precio con redondeo 2 decimales
- La capa de persistencia futura usará `instanceof` para instanciar subclase correcta según `modalidad`

### Cómo se verificó
Test de demostración sin BD (`TestProductoPolimorfico.java` - requisito ENUNCIADO.md línea 157):
```java
Producto p1 = new ProductoEnvasado(...); // envasado
p1.validarCantidad(new BigDecimal("2.0"))  // true
p1.validarCantidad(new BigDecimal("2.5"))  // false (decimal)

Producto p2 = new ProductoGranel(...); // granel
p2.validarCantidad(new BigDecimal("1.500")) // true (múltiplo 0.5)
p2.validarCantidad(new BigDecimal("1.250")) // false
```
**Resultado**: Test pasa. Polimorfismo funciona sin `instanceof` en código cliente. Se verifica que el modelo de dominio cumple el requisito de "tratar conjuntamente productos de las dos modalidades sin repetir decisiones" (ENUNCIADO.md línea 63).

---

## Intervención 2: Decisión de diseño — Transacción 1:1 Estación ↔ FichaFacturación

### Qué se pidió
> *"El enunciado dice: 'Una estación debe tener exactamente una ficha... ambas forman una única alta: no admite estaciones sin su ficha ni fichas independientes'. ¿Cómo garantizar atomicidad?"*

### Qué propuso la IA
**Transacción en la capa de persistencia** (patrón clásico):
- Abrir transacción (`autocommit=false`)
- Insertar Estación → devuelve `id` autogenerado
- Insertar FichaFacturación con `estacionId` recién generado
- `commit()` o `rollback()` atómico
- La capa de persistencia recibe la conexión/transacción por parámetro (patrón clásico DAO)

**Alternativas descartadas**:
- A) Método `insertConFicha()` en `EstacionDAO` → menos reutilizable para futuras transacciones 3+ tablas
- C) Helper funcional `Transaccion.ejecutar()` → más código ahora

### Qué se aceptó/modificó
**Aceptado** el patrón clásico: la capa de persistencia expone métodos `beginTx()/commit()/rollback()` y los DAOs reciben la conexión/transacción por parámetro.

Se definió en el diseño (Fase 1):
- Interfaz de capa de persistencia con `beginTx()/commit()/rollback()`
- DAOs que reciben la transacción por parámetro
- Test de verificación previsto para Fase 2

### Cómo se verificó
El diseño se verifica conceptualmente contra el requisito ENUNCIADO.md línea 23: *"Si el procedimiento de alta requiere pasos intermedios, estos no deben dejar una operación confirmada incompleta."*

La arquitectura de transacciones manuales con `Connection` pasada a DAOs garantiza atomicidad sin depender de ASSERTION multi-tabla (no soportada por MySQL). Verificación prevista mediante tests de integración en Fase 2.

---

## Intervención 3: Comprobación de comportamiento — Triggers BD vs Validaciones en capa de persistencia

### Qué se pidió
> *"Verificar que triggers BD (historial precios, inmutabilidad modalidad, no-borrar-último-acuerdo, no-solape periodos, no-autosupervisión, no-ciclos) funcionan y se mapean a excepciones claras en la capa de persistencia."*

### Qué propuso la IA
**Mapeo `SQLState` → Excepciones propias de la capa de persistencia**:
- `23000` (UNIQUE/PK/FK) → `DuplicateKeyException` / `IntegrityException`
- `45000` (SIGNAL triggers) → `IntegrityException` con mensaje original del trigger

**Patrón en DAOs / capa de persistencia**:
```java
catch (SQLException ex) {
    if ("45000".equals(ex.getSQLState())) {
        throw new IntegrityException(ex.getMessage(), ex); // trigger BD
    }
    throw new PersistenceException("Error...", ex);
}
```

### Qué se aceptó/modificó
**Aceptado**. Se definió en el diseño (Fase 1):
- Jerarquía de excepciones: `PersistenceException` → `DuplicateKeyException`, `NotFoundException`, `IntegrityException`
- Mapeo `SQLState 23000` → `DuplicateKeyException`, `45000` → `IntegrityException`
- La capa de persistencia captura `SQLException` y lanza excepción tipada con mensaje legible

Se implementó en el diseño (Fase 1) para los siguientes triggers/constraints:
- `trg_producto_modalidad_fija` (inmutabilidad modalidad, 45000)
- `trg_producto_precio` (historial precios)
- `trg_empleado_supervisor` (no-autosupervisión + no-ciclos, 45000)
- `sp_comprobar_periodo` / `trg_periodo_solape_ins/upd` (no-solape, 45000)
- `trg_acuerdo_ultimo_del/upd` (no-borrar-último-acuerdo, 45000)
- `trg_periodo_solape_ins/upd` (no-solape periodos)
- UNIQUE constraints (23000)

### Cómo se verificó
Verificación prevista en Fase 2 mediante tests de integración contra MySQL real:

**Casos que deben fallar y lanzar excepción tipada**:
1. **Inmutabilidad modalidad**: Cambiar `ENVASADO` → `GRANEL` → `IntegrityException`
2. **Historial precios**: Cambio real de precio → INSERT en `historial_precio`
3. **No solape periodos**: Insert periodo CAJERO solapado → `IntegrityException`
4. **No autosupervisión**: Empleado se asigna a sí mismo → `IntegrityException`
5. **No ciclos**: A→B→C→A → `IntegrityException`
6. **No borrar último acuerdo**: Delete único acuerdo → `IntegrityException`
7. **UNIQUE inscripción**: Doble inscripción misma campaña+cliente → `DuplicateKeyException`

**Resultado esperado**: 7 triggers/constraints BD mapeados a excepciones de la capa de persistencia con mensajes legibles. Verificación mediante tests de integración en Fase 2 contra MySQL real en Docker.