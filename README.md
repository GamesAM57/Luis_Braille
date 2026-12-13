# 🎓 Luis_Braille

¡Bienvenido/a a mi repositorio del instituto! 🙌  
Aquí encontrarás todos los trabajos, ejercicios y proyectos que realizo durante mis estudios en el **Instituto Luis Braille**.

---

## 📘 Sobre este repositorio

Este repositorio es mi espacio de trabajo y aprendizaje.  
Incluye prácticas de distintas asignaturas relacionadas con la informática y el desarrollo de software, como:

- 💻 **Programación** → ejercicios en Java, Python u otros lenguajes.
- 🌐 **Lenguajes de marcas** → HTML, CSS y proyectos web.
- 🗃️ **Bases de datos** → scripts SQL, esquemas y consultas.
- ⚙️ **Entornos de desarrollo** → configuración de IDEs, automatizaciones y utilidades.

Mi objetivo es **aprender**, **mejorar mis habilidades** y dejar un registro de mi progreso a lo largo del curso.

---

## 🧭 Estructura del proyecto

```
Luis_Braille/
│
├── DAM1/                           # 1º DAM
│
├── DAM2/                           # 2º DAM
│   ├── AccesoDatos/
│   │   ├── Ficheros binarios con Java
│   │   ├── Gasolinera/             # CSV/JSON (Fase 1)
│   │   ├── Gasolinera-JDBC/        # JDBC básico
│   │   ├── GasolineraP1/
│   │   ├── GasolineraP2/
│   │   ├── GasolineraP3-MySQL-JDBC/ # MySQL + JDBC completo (Fase 1 ✅, Fase 2 🚧)
│   │   └── RA2-JDBC/
│   ├── DesarrolloInterfaces/
│   │   ├── ConversorCelsuisF/
│   │   ├── LoginInterfaz/
│   │   ├── MansionZombie/
│   │   └── TutorialPintura/
│   ├── ProgramacionAppsMovil/
│   └── ServiciosYProcesos/
│
├── lenguajes_marca/                # Proyectos web (HTML, CSS, etc.)
├── programacion/                   # Ejercicios y programas en Java
├── bases_datos/                    # Consultas y diagramas de BD
└── entornos_desarrollo/            # Scripts y configuraciones
```

---

## 🛢️ Proyecto destacado: GasolineraP3-MySQL-JDBC (2º DAM - AccesoDatos)

**Caso práctico "Gasolinera + MySQL"**

### Estado
- **Fase 1**: ✅ Completada — Diseño relacional (21 tablas), triggers, datos de ejemplo
- **Fase 2**: 🚧 En curso — Capa JDBC real con DAOs, transacciones, Strategy pattern

### Stack
- Java 21, MySQL 8.0 (Docker), MySQL Connector/J 8.3.0
- IntelliJ / NetBeans (sin Gradle), JUnit 5 (pendiente)

### Modelo (21 tablas)
| Área | Tablas |
|------|--------|
| Estación | `estacion`, `ficha_facturacion`, `surtidor` |
| Personal | `empleado`, `periodo_funcion` |
| Clientes | `cliente`, `tarjeta_fidelizacion` |
| Productos | `producto`, `producto_envasado`, `producto_granel`, `proveedor`, `acuerdo_suministro` |
| Comercial | `campana`, `inscripcion` |
| Transacciones | `venta`, `linea_venta`, `pago`, `devolucion`, `incidencia`, `historial_precio` |

**Decisiones clave**: PK técnica `id INT AI`; herencia `Producto` → `ProductoEnvasado`/`ProductoGranel`; transacción 1:1 Estación–FichaFacturación atómica; trigger obligatorio `historial_precio`.

### Cómo ejecutar
```bash
# 1. MySQL (Docker)
cp env .env && docker compose up -d

# 2. SQL auto-ejecuta al primer arranque (./sql → /docker-entrypoint-initdb.d/)
#    Si no es primer arranque:
mysql -h 127.0.0.1 -P 3306 -u root -p < sql/01_esquema.sql
mysql -h 127.0.0.1 -P 3306 -u root -p < sql/02_triggers.sql
mysql -h 127.0.0.1 -P 3306 -u root -p < sql/03_datos.sql

# 3. Config Java
cp db.properties.template db.properties
# editar password real

# 4. IntelliJ: Run > Main (añadir lib/mysql-connector-j.jar si falla driver)
```

### Pendientes Fase 2
- [x] Infra JDBC: ConnectionManager, HealthCheck, db.properties, driver en lib/
- [x] Excepciones DAO tipadas
- [x] 3/9 DAOs: EstacionDAO, FichaFacturacionDAO, SurtidorDAO (tx 1:1 probada)
- [ ] Resto DAOs (Empleado, Cliente, Producto polimórfico, Proveedor, Campaña, Venta, Incidencia...)
- [ ] GestionFicherosJDBC (Strategy pattern)
- [ ] Tests JUnit + Docs entrega

---

## 🖥️ DesarrolloInterfaces (2º DAM)

Proyectos de interfaces gráficas con Swing (NetBeans Design):
- **LoginInterfaz** — Pantalla de login
- **ConversorCelsuisF** — Conversor de temperaturas
- **MansionZombie** — Juego/interfaz temática
- **TutorialPintura** — Tutorial de gráficos 2D

Guía de layouts Swing disponible en notas técnicas externas.

---

## 🚀 Objetivos

- Aprender buenas prácticas de desarrollo.
- Mantener un código limpio y organizado.
- Documentar mi progreso a lo largo del curso.
- Compartir lo que voy aprendiendo con otros compañeros.

---

## 🧠 Tecnologías y herramientas utilizadas

| Categoría | Herramientas |
|------------|---------------|
| Lenguajes | Java, HTML, CSS, SQL |
| IDEs | Visual Studio Code, NetBeans, IntelliJ |
| Control de versiones | Git y GitHub |
| Otras | MySQL, Docker, Git Bash, Terminal, Navegadores web |

---

## 📫 Contacto

Si quieres ponerte en contacto conmigo o dejarme algún consejo 💬:
- ✉️ **GitHub:** [@GamesAM57](https://github.com/GamesAM57)
- 💡 Abre un *Issue* o deja una *Star* ⭐ para apoyar el proyecto.

---

> 📍 *Repositorio creado como parte de mis estudios en el Instituto Luis Braille.  
> Un espacio para aprender, practicar y crecer como desarrollador.*

🎯 *“Aprender haciendo es la mejor forma de avanzar.”*