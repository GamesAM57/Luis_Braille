# Graph Report - GasolineraP3-MySQL-JDBC  (2026-11-30)

## Corpus Check
- 24 files · ~18,181 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 195 nodes · 334 edges · 12 communities (9 shown, 3 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 57 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `06a6efbc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Community 0
- Community 1
- Community 2
- Community 3
- Community 4
- Community 5
- Community 6
- Fase 1 Diseño de datos y preparación del modelo Java
- AGENTS.md — GasolineraP3-MySQL-JDBC
- Resumen de Cambios
- ConnectionManager
- TestHC

## God Nodes (most connected - your core abstractions)
1. `Pagos` - 29 edges
2. `Clientes` - 27 edges
3. `Terminal` - 24 edges
4. `Fase 1 Diseño de datos y preparación del modelo Java` - 17 edges
5. `GasolineraP3-MySQL-JDBC — Context Técnico (IA)` - 15 edges
6. `GestionFicherosJSON` - 13 edges
7. `AGENTS.md — GasolineraP3-MySQL-JDBC` - 12 edges
8. `Almacenamiento` - 11 edges
9. `GestionFicherosCSV` - 10 edges
10. `GasolineraP3-MySQL-JDBC - Sistema de Gestión de Gasolinera con MySQL (Fase 1)` - 8 edges

## Surprising Connections (you probably didn't know these)
- `GestionFicherosCSV` --implements--> `Almacenamiento`  [EXTRACTED]
  src/GestionFicherosCSV.java → src/Almacenamiento.java
- `GestionFicherosJSON` --implements--> `Almacenamiento`  [EXTRACTED]
  src/GestionFicherosJSON.java → src/Almacenamiento.java
- `GestionFicherosCSV` --references--> `Terminal`  [EXTRACTED]
  src/GestionFicherosCSV.java → src/Terminal.java
- `GestionFicherosJSON` --references--> `Terminal`  [EXTRACTED]
  src/GestionFicherosJSON.java → src/Terminal.java
- `Pagos` --references--> `Terminal`  [EXTRACTED]
  src/Pagos.java → src/Terminal.java

## Import Cycles
- None detected.

## Communities (12 total, 3 thin omitted)

### Community 1 - "Community 1"
Cohesion: 0.19
Nodes (3): Clientes, Override, GestionClientes

### Community 2 - "Community 2"
Cohesion: 0.12
Nodes (3): Almacenamiento, Override, Pagos

### Community 3 - "Community 3"
Cohesion: 0.31
Nodes (3): GestionFicherosJSON, Override, MigraCSVToJSON

### Community 5 - "Community 5"
Cohesion: 0.09
Nodes (22): Almacenamiento.java (Interface), Clases Principales (Dominio actual - CSV/JSON), Clientes.java / Pagos.java, Compilar y ejecutar (IntelliJ/NetBeans), Configuración Java JDBC, CSV y JSON, Descripción, Entorno y MySQL (para el profe) (+14 more)

### Community 6 - "Community 6"
Cohesion: 0.10
Nodes (19): 10. Estado actual, 11. Pendientes (tareas/objetivos), 12. Debates / Conversaciones no cerradas, 13. Referencias (fuente de verdad), 14. Cómo trabajar, 1. Conexión MySQL: ¿Pool o simple?, 1. Qué es y objetivo, 2. Entorno y comandos (+11 more)

### Community 7 - "Fase 1 Diseño de datos y preparación del modelo Java"
Cohesion: 0.11
Nodes (18): Ampliación de la aplicación de gasolinera con MySQL, El encargo, El personal y la organización del trabajo, El registro automático de cambios de precio, El trabajo de diseño, El uso de IA durante la práctica, Fase 1 Diseño de datos y preparación del modelo Java, La base de datos y las comprobaciones (+10 more)

### Community 8 - "AGENTS.md — GasolineraP3-MySQL-JDBC"
Cohesion: 0.12
Nodes (15): 10. Referencias rápidas, 11. Checklist de fin de sesión (para copiar/pegar al usuario), 1. Principios generales, 2. Protocolo de sesión, 3. Reglas de actualización automática (triggers), 4. Límites duros (NUNCA), 5. Preguntar ANTES (siempre), 6. Formato de respuestas (+7 more)

### Community 9 - "Resumen de Cambios"
Cohesion: 0.15
Nodes (12): 1. Cambio de Formato de Almacenamiento, 2. Nuevas Clases Añadidas, 3. Modificaciones en Clases Existentes, 4. Cambios en la Estructura del Proyecto, 5. Flujo de Aplicación Modificado, Cambios de GasolineraP1 a GasolineraP2, Compatibilidad hacia atrás, Detalles de Implementación (+4 more)

### Community 10 - "ConnectionManager"
Cohesion: 0.23
Nodes (4): Connection, Main, ConnectionManager, HealthCheck

## Knowledge Gaps
- **72 isolated node(s):** `Estructura del Proyecto`, `Qué incluye la Fase 1`, `Qué NO incluye (Fase 2 - pendiente)`, `Main.java`, `Terminal.java` (+67 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Pagos` connect `Community 2` to `Community 0`, `Community 1`, `Community 3`, `Community 4`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Why does `Clientes` connect `Community 1` to `Community 0`, `Community 2`, `Community 3`, `Community 4`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Why does `Terminal` connect `Community 0` to `Community 1`, `Community 2`, `Community 3`, `Community 4`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **What connects `Estructura del Proyecto`, `Qué incluye la Fase 1`, `Qué NO incluye (Fase 2 - pendiente)` to the rest of the system?**
  _72 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Community 2` be split into smaller, more focused modules?**
  _Cohesion score 0.11666666666666667 - nodes in this community are weakly interconnected._
- **Should `Community 5` be split into smaller, more focused modules?**
  _Cohesion score 0.08695652173913043 - nodes in this community are weakly interconnected._
- **Should `Community 6` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._