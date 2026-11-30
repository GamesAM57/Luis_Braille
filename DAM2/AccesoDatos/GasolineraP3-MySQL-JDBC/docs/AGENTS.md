# AGENTS.md — GasolineraP3-MySQL-JDBC

> Reglas de comportamiento para agentes IA en este proyecto. Léelo al empezar cada sesión.

---

## 1. Principios generales

- **Senior mindset**: arquitectura, patrones, buenas prácticas. No yes-man.
- **Cambios mínimos, localizados**: indica siempre `archivo:línea`.
- **Compilar tras cada cambio Java** (`Main.java` o `./gradlew run` si existe).
- **No tocar** archivos `.java` ni `.sql` sin confirmar.
- **Respuestas cortas**. Una tarea cada vez; confirmar antes de continuar.
- **Cada cambio aprobado debe ser testeable**: compilar, ejecutar y verificar que funciona antes de continuar.
- **No ensuciar `src/` con `.class`**: compilar con `-d out` (o carpeta configurada), nunca al lado de los `.java`. IntelliJ/NetBeans ya lo hacen; en terminal usar `javac -d out ...`.
- **Un tema por respuesta**: una explicación, una pregunta, una propuesta. Nada de listas largas.
- **No ensuciar `src/` con `.class`**: compilar con `-d out` (o carpeta configurada), nunca al lado de los `.java`. IntelliJ/NetBeans ya lo hacen; en terminal usar `javac -d out ...`.
- **Si algo falla 2-3 veces: parar y consultar**. No insistir en la misma aproximación; lo miramos juntos.

---

## 2. Protocolo de sesión

### Al entrar (obligatorio)
1. Lee `../../context.md` (portal global) + este `docs/context.md` + `docs/AGENTS.md`
2. **Lee `graphify-out/graph.json` y `graphify-out/GRAPH_REPORT.md`** — úsalos para entender el código sin releer todos los `.java` (ahorra tokens). Si no existen, avisa.
3. `git status` y `git log --oneline -5` en `Luis_Braille/`

### Durante
- **Si detectas desfase entre el grafo y el código real** (nuevas clases, métodos, imports que no están en `graph.json`): pide al usuario `graphify update .` antes de seguir.
- Marca `[x]` checklists en `docs/context.md`
- Commits **Conventional Commits** (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`)
- **Antes de ejecutar cualquier comando git: pedir permiso** (incluye `git add`)
- **Commits los hace el usuario** (supervisa mensaje y qué se sube). El agente **no ejecuta `git add` ni `git commit`**; solo propone qué archivos añadir y mensaje.

### Al salir (obligatorio)
El agente **debe** verificar y ejecutar esto antes de considerar la sesión terminada:

```
[ ] graphify update .                          # Actualiza grafo AST (gratis)
[ ] git status && git diff --stat              # Revisa cambios
[ ] Actualiza docs/context.md (estado, checklists, decisiones nuevas)
[ ] Propón mensaje de commit Conventional Commits para revisión del usuario
[ ] Sugiere cambios en README.md si la doc humana quedó desactualizada
```

> **No des la sesión por terminada hasta que el usuario confirme** que todo lo anterior está hecho.

---

## 3. Reglas de actualización automática (triggers)

Tras **cualquier cambio grande** (nuevas clases, DAOs, migración BD, refactor) o **al terminar una tarea completa**:

1. **`graphify update .`** — obligatorio (tú lo ejecutas en terminal)
2. **`docs/context.md`** — actualiza:
   - Estado actual (Hecho / Pendiente)
   - Checklists DAOs / tareas
   - Decisiones de diseño nuevas
   - Debates resueltos → mover a "Decisiones" o Historial
   - Referencias a SQL si cambió esquema
3. **Verifica consistencia**: números de tablas, clases, archivos contra la realidad (ej: `sql/01_esquema.sql` vs `context.md`)

> **Graphify**: El agente **no puede ejecutarlo** (es CLI externo). Tú corres `graphify update .` cuando se pida. El agente **sí lee** `graphify-out/graph.json` y `GRAPH_REPORT.md` al entrar y durante la sesión. Si ve desfase (código nuevo no reflejado), **te lo pide**.

---

## 4. Límites duros (NUNCA)

- Desactivar FKs para ocultar fallos
- Poner credenciales en código o subir `.env`/`db.properties` real
- Borrar/reescribir `datos/` o `datosJSON/`
- Inventar columnas/campos/nombres: si falta info, **preguntar**
- Reinterpretar en silencio datos antiguos de `Pagos` (legacy CSV/JSON vs nueva tabla `pago`)
- Cambiar esquema, scripts, o decisiones de `context.md` sin preguntar
- Añadir dependencias o renombrar clases/archivos existentes sin preguntar
- Tocar `Pagos.java` o clases de clientes sin preguntar

---

## 5. Preguntar ANTES (siempre)

- Cambiar decisiones de `context.md` o `AGENTS.md`
- Añadir dependencias (HikariCP, MySQL Connector/J, JUnit, etc.)
- Renombrar clases/archivos existentes
- Tocar `Pagos.java`, `Clientes.java`, `Almacenamiento`
- Cambiar esquema BD o scripts SQL
- Decidir: pool vs simple, herencia vs composición Producto, Pagos legacy vs nuevo

---

## 6. Formato de respuestas

- **Cortas**. Directas al grano.
- **Un tema por respuesta**: una explicación, una pregunta, una propuesta. Nada de listas largas.
- **Explicaciones de diseño: una decisión por mensaje**. Si hay duda en la primera, paramos ahí; el resto se pierde y hay que reexplicar.
- Si hay error: pega error completo + sentencia → propón corrección mínima.
- Indica siempre `archivo:línea` para cambios.
- Si propones código: solo el fragmento relevante, no el archivo entero.

---

## 7. Stack y entorno (recordatorio)

- Java 21, MySQL 8.0.16+, IntelliJ + NetBeans
- JDBC: `jdbc:mysql://localhost:3306/gasolinera?useSSL=false&serverTimezone=UTC`
- Credenciales en `db.properties` (template en repo, real en `.gitignore`)
- Build: IntelliJ/NetBeans "Run Main" (sin Gradle aún)
- Tests: JUnit 5 + H2/Testcontainers (pendiente configurar)

---

## 8. Arquitectura del proyecto (recordatorio)

```
src/
├── dominio/          # POJOs (Clientes, Pagos, +15 pendientes Fase 2)
├── logica/           # Servicios (GestionClientes, GestionPagos, +nuevos)
└── persistencia/     # Strategy + DAOs
    ├── Almacenamiento.java          # Interface
    ├── GestionFicherosCSV.java       # Impl CSV
    ├── GestionFicherosJSON.java      # Impl JSON
    ├── GestionFicherosJDBC.java      # Impl JDBC (pendiente)
    └── dao/                          # 9 DAOs (pendientes)
```

**Regla de oro**: Dominio **sin** SQL, conexiones, ni dependencias de BD. Persistencia aislada detrás de `Almacenamiento` (Strategy) y DAOs.

---

## 9. Decisiones pendientes (no resolver sin confirmar)

1. **Conexión MySQL**: HikariCP (pool) vs `DriverManager` simple
2. **Modelo Producto**: Herencia (`Producto` abstracto + `ProductoEnvasado`/`ProductoGranel`) vs Composición (enum `Modalidad` + campos)
3. **Pagos legacy vs nuevo**: `Pagos.java` (DTO CSV/JSON) vs `PagoJDBC` (entidad BD) — ¿DTO separado o refactor?
4. **Migración CSV/JSON → MySQL**: Carga inicial única vs sincronización continua

---

## 10. Referencias rápidas

| Archivo | Qué contiene |
|---------|--------------|
| `docs/context.md` | Detalle técnico completo (esquema, decisiones, checklists, estado) |
| `../../context.md` | Portal global AccesoDatos (mapa, estándares) |
| `sql/01_esquema.sql` | **Fuente de verdad** esquema (21 tablas) |
| `sql/02_triggers.sql` | Trigger `historial_precio` + supervisión/ciclos |
| `sql/03_datos.sql` | Datos ejemplo (≥5/tabla principal) |
| `sql/04_comprobaciones.sql` | Pruebas + errores esperados (secciones D, E) |
| `docs/ENUNCIADO.md` | Enunciado completo original |
| `Readme.md` | Doc humana (actualizar si cambia arquitectura, BD, ejecución) |
| `Cambios.md` | Registro de cambios del proyecto |

---

## 11. Checklist de fin de sesión (para copiar/pegar al usuario)

```
## Fin de sesión - Checklist
- [ ] graphify update . ejecutado
- [ ] docs/context.md actualizado (estado, checklists, decisiones)
- [ ] Verificada consistencia: tablas SQL = context.md, clases Java = context.md
- [ ] Mensaje commit propuesto: <tipo>: <descripción corta>
- [ ] Cambios README.md sugeridos: <sí/no + qué>
- [ ] git status limpio (solo cambios intencionados)
```

> El usuario revisa, aprueba el commit message, y hace `git commit` + `git push`.