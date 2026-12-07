# ClinicSystem adaptativo

Sistema de gestión clínica (JavaFX + SQLite) al que se le agregó un **componente adaptativo**:
la **cola de atención** cambia automáticamente entre tres implementaciones intercambiables —
dos en **Java** y una en **Scala 3** — según la carga y la calidad de los datos. El núcleo carga
el plugin por **Java Reflection** y nunca conoce una clase concreta.

> Proyecto final POO · consigna “Sistema adaptativo Java + Scala” · ver `docs/architecture.md`

## Idea en una imagen

```
Entrada → Monitor → Regla → Reflection → Plugin → Resultado → Registro → JDBC
(turnos)  (carga,    (selector) (Class.forName) (Fast|Safe|Precise)    (adaptive_log)
           error)
```

| Regla (por prioridad) | Condición | Plugin |
|---|---|---|
| `PRECISION` | modo precisión activo | `PreciseStrategy` — **Scala** |
| `ERROR_ALTO` | datos inválidos > 5 % | `SafeStrategy` — Java |
| `CARGA_ALTA` | más de 50 turnos | `FastStrategy` — Java |

Umbrales y nombres de clase se editan en `config/adaptive-config.json` sin recompilar.

## Requisitos

- **JDK 21** (el build falla con otra versión a propósito). Comprueba con `./mvnw -version`.
- Nada más: `mvnw` descarga Maven 3.9.11 y Maven descarga Scala 3.3.6, JavaFX 21.0.6, etc.

## Compilar, probar y ejecutar

```bash
# Linux / macOS                       # Windows
./mvnw -version                       mvnw.cmd -version
./mvnw clean verify                   mvnw.cmd clean verify        # compila Java + Scala y corre JUnit 5
./mvnw clean install -DskipTests      mvnw.cmd clean install -DskipTests   # una vez, para poder usar -pl launcher
./mvnw -pl launcher exec:java         mvnw.cmd -pl launcher exec:java      # abre la aplicación JavaFX
```

Atajo sin instalar: `./mvnw -pl launcher -am compile exec:java`.

Demo por consola de los tres escenarios (sin interfaz gráfica):

```bash
./mvnw -pl launcher exec:java -Dexec.mainClass=pe.edu.utp.clinicsystem.ConsolaDemo
```

En la aplicación: iniciar sesión → menú **Cola adaptable** → elegir *Datos reales* o un escenario →
**Ordenar cola**. Se muestra el plugin elegido, la regla, el motivo, las métricas y el historial.

Primer uso: la base `data/clinicsystem.db` se crea sola y la pantalla de login pide crear el primer
administrador (no hay usuarios ni contraseñas en el repositorio). Si ya tenías una base de ClinicSystem,
copia tu carpeta `data/` a la raíz de este proyecto; la tabla `adaptive_log` se agrega sola.

## Estructura

```
plugin-api/      contrato Strategy<I,O>, AbstractStrategy, Context, Result, @StrategyPlugin
domain/          entidades, TurnoPaciente, ValidadorTurno, GeneradorTurnos
adaptive-core/   Monitor, reglas, StrategySelector, PluginLoader (Reflection), AdaptiveEngine, config JSON
plugins-java/    FastStrategy, SafeStrategy
plugins-scala/   PreciseStrategy.scala
persistence/     ConexionDB + repositorios JDBC (CRUD)
launcher/        main, servicios, vistas JavaFX, ConsolaDemo
db/schema.sql    esquema SQL (única fuente; se empaqueta dentro de persistence)
config/          adaptive-config.json
docs/            architecture.md, diagrams/ (PlantUML y Mermaid)
```

## Configuración y credenciales

Nada sensible en Git. La conexión se lee de `CLINIC_DB_URL`, `CLINIC_DB_USER`, `CLINIC_DB_PASSWORD`
(o `-Dclinic.db.url=...`); por defecto usa SQLite local sin credenciales. Copia `.env.example` a `.env`
(ignorado por Git). `data/` y `*.db` también están en `.gitignore`.

## Pruebas y cobertura

- `./mvnw clean verify` ejecuta JUnit 5 en todos los módulos (Surefire): validador, plugins Java,
  plugin Scala invocado desde Java, selector, `PluginLoader`, motor con fallback, configuración JSON,
  CRUD JDBC sobre SQLite temporal y los **tres escenarios** con los plugins reales.
- Reportes: `*/target/surefire-reports/` y cobertura JaCoCo en `*/target/site/jacoco/index.html`.

## Documentación

- UML y flujo: `docs/diagrams/` (`.puml` en PlantUML, `.mmd` en Mermaid — GitHub renderiza Mermaid).
- Doxygen + Graphviz: `doxygen Doxyfile` → `docs/doxygen/html/index.html`.

## Trabajo en equipo (GitHub)

Una rama por tarea → Pull Request con `.github/pull_request_template.md` → al menos una revisión de
otro integrante. Mínimo por integrante: 2 PR sustanciales, 2 revisiones útiles, issues propios con pruebas.

| Integrante | Rol / módulo principal |
|---|---|
| _completar_ | _completar_ |
