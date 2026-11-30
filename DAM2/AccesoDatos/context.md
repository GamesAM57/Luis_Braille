# Acceso a Datos — Context Portal (AI Sessions)

> Índice de la carpeta `AccesoDatos/`. Léelo primero para saber qué hay y no entrar en subcarpetas innecesarias.
> El detalle técnico vive en el `context.md` de cada proyecto activo. Comportamiento IA en `AGENTS.md`. Doc humana en `README.md`.

---

## 1. Qué es esta carpeta

Módulo **Acceso a Datos (2º DAM)**. Contiene 6 subproyectos: 1 activo (GasolineraP3), 5 congelados como referencia histórica.

---

## 2. Mapa de subproyectos (estructura real en disco)

```
AccesoDatos/
├── GasolineraP3-MySQL-JDBC/      # Caso práctico principal: Gasolinera + MySQL JDBC (Fase 1 ✅, Fase 2 🚧) — ACTIVO
├── Gasolinera-JDBC/              # Versión SQLite/JDBC de referencia (congelada)
├── GasolineraP2/                 # Migración CSV → JSON (congelada)
├── GasolineraP1/                 # Gestión clientes/repostajes solo CSV (congelada)
├── Ficheros binarios con Java/   # No entrar, ejercicio profe
└── RA2-JDBC/                     # No entrar, toría profe
```

> **Regla**: Solo `GasolineraP3-MySQL-JDBC` tiene `context.md` propio. Los otros 5: solo README. Si se reactivan, se crea su `context.md` entonces.

---

## 3. Estándares de programación (comunes a todo el repo `Luis_Braille`)

- **Java**: 21, UTF-8
- **Nombres**: dominio en español (`Clientes`, `Producto`), técnicos en inglés (`DAO`, `DataSource`, `Strategy`)
- **Arquitectura preferida**: Dominio (POJOs) / Lógica / Persistencia (Strategy `GestionFicheros` + DAOs)
- **Git**: Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`) — *un solo repo `Luis_Braille`*, antes de ejecutar cualquier comando git pedir permiso.
- **Credenciales**: `.env` / `db.properties` **nunca en código ni en repo** (solo proyectos con BD)

**Importante**:  Antes de seguir investigando lee el ```context.md``` en ```docs``` del proyecto en el que se va a trabajar y  ```agents.md``` en el mismo dir.

---

> **Nota**: Brain/Obsidian desactivado. Fuente de verdad única = repo (`context.md`, `AGENTS.md`, `README.md`, `sql/`, `src/`).