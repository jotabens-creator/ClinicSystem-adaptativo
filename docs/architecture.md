# Arquitectura del sistema adaptativo

## Problema y función intercambiable

ClinicSystem gestiona pacientes, médicos, citas, consultas, tratamientos y pagos. La parte
**adaptativa** es la **cola de atención**: dada una lista de citas pendientes o confirmadas,
el sistema decide en qué orden atender a los pacientes. Hay tres formas de hacerlo y la
conveniente depende de las condiciones:

| Plugin | Lenguaje | Qué hace | Cuándo conviene |
|---|---|---|---|
| `FastStrategy` | Java | Ordena por fecha y hora, sin validar | Cola muy grande y datos confiables |
| `SafeStrategy` | Java | Valida, quita duplicados y ordena | Hay datos inválidos (o ninguna otra regla aplica) |
| `PreciseStrategy` | **Scala 3** | Prioridad clínica ponderada: urgencia del motivo + edad + estado | El usuario pide máxima precisión |

Todos cumplen `Strategy<List<TurnoPaciente>, List<TurnoPaciente>>`. El núcleo
(`adaptive-core`) **nunca** menciona una clase concreta: solo conoce la interfaz y recibe los
nombres de clase como texto desde `config/adaptive-config.json`.

## Flujo (7 pasos de la consigna)

1. **Entrada**: citas reales de la base de datos o uno de los tres escenarios de demostración.
2. **Monitor** (`TurnoMonitor`): mide dos métricas — *carga* (nº de turnos) y *error* (% de turnos con datos inválidos, según `ValidadorTurno`) — y lee el *modo precisión*.
3. **Adaptación** (`StrategySelector` + reglas, en orden de prioridad):

   | # | Regla | Condición | Plugin |
   |---|---|---|---|
   | 1 | `PRECISION` | modo precisión activo | `PreciseStrategy` (Scala) |
   | 2 | `ERROR_ALTO` | error > 5 % | `SafeStrategy` |
   | 3 | `CARGA_ALTA` | carga > 50 turnos | `FastStrategy` |
   | — | `POR_DEFECTO` | ninguna aplica | `SafeStrategy` |

   Los umbrales (50 y 5 %) viven en el JSON, no en el código.
4. **Plugin por Reflection** (`PluginLoader`): `Class.forName` → valida que implemente `Strategy`, sea pública, concreta y tenga constructor público sin parámetros → lee `@StrategyPlugin` (id, lenguaje, descripción) → `getDeclaredConstructor().newInstance()`. `PluginRegistry` descubre y rechaza (con motivo) las clases declaradas en el JSON.
5. **Resultado**: `Result<O>` con salida, tiempo, advertencias (ej. “turnos inválidos descartados: 17”).
6. **Registro**: `ExecutionRecord` con plugin, lenguaje, regla, motivo, métricas y tiempo; se muestra en pantalla/consola.
7. **Persistencia**: un `ExecutionListener` guarda el registro por JDBC en `adaptive_log`.

**Fallback**: si el plugin elegido no se puede cargar, no `supports` el contexto
(ej. `PreciseStrategy` rechaza colas > 5000 turnos) o falla al ejecutar, el motor usa
`claseFallback` (por defecto `SafeStrategy`) y lo deja escrito en el motivo.

## Módulos

```
plugin-api      Strategy, AbstractStrategy, Context, Result, @StrategyPlugin   (sin dependencias)
domain          entidades (Cita, Paciente...), TurnoPaciente, ValidadorTurno, GeneradorTurnos
plugins-java    FastStrategy, SafeStrategy                      → plugin-api, domain
plugins-scala   PreciseStrategy (Scala 3.3.6)                   → plugin-api, domain
adaptive-core   Monitor, reglas, selector, PluginLoader, motor, config JSON → plugin-api, domain, gson
persistence     ConexionDB, repositorios JDBC (CRUD)            → domain, sqlite-jdbc
launcher        main, servicios, vistas JavaFX, demo de consola → todos
```

`adaptive-core` no depende de `plugins-java` ni de `plugins-scala`; solo `launcher` los junta
en el classpath. Las pruebas del núcleo usan plugins falsos (`FakePlugins`).

## Requisitos de POO y dónde verlos

| Requisito | Dónde |
|---|---|
| Encapsulamiento | `Context`, `Result`, `TurnoPaciente` inmutables; `AdaptiveConfig` con getters |
| Composición | `AdaptiveEngine` *tiene* `Monitor`, `StrategySelector`, `PluginLoader`; `ColaAtencionService` *tiene* el motor |
| Herencia útil | `FastStrategy`/`SafeStrategy`/`PreciseStrategy` ← `AbstractStrategy`; reglas ← `AbstractRule` |
| Clase abstracta | `AbstractStrategy` (Template Method), `AbstractRule` |
| Interfaces | `Strategy`, `Monitor`, `AdaptationRule`, `ExecutionListener` |
| Polimorfismo | el motor ejecuta `Strategy` sin saber si es Java o Scala (`PluginsJavaTest`) |
| Colecciones / genéricos | `Strategy<I,O>`, `AdaptiveEngine<I,O>`, `Monitor<I>`, `Map`/`List` en registro y caché |
| Streams y lambdas | selector (`stream().map().flatMap().findFirst()`), `SafeStrategy`, `TurnoMonitor`, listeners |
| JDBC CRUD sin credenciales | `persistence`; URL/usuario/clave por variable de entorno (`.env.example`) |
| Reflection | `PluginLoader`, `PluginRegistry`, `@StrategyPlugin` |

## Diagramas

- `docs/diagrams/clases.puml` — UML de clases (PlantUML)
- `docs/diagrams/secuencia.puml` — secuencia del flujo adaptativo (PlantUML)
- `docs/diagrams/arquitectura.mmd` — módulos (Mermaid)
- `docs/diagrams/reglas.mmd` — árbol de decisión (Mermaid)

Doxygen + Graphviz generan además grafos de herencia y dependencias (`doxygen Doxyfile`).

## Escenarios (también son pruebas: `EscenariosAdaptativosTest`)

| # | Entrada | Métricas | Regla | Plugin |
|---|---|---|---|---|
| 1 | 200 turnos válidos | carga 200, error 0 % | `CARGA_ALTA` | `fast` (Java) |
| 2 | 40 turnos, 30 % inválidos | carga 40, error 30 % | `ERROR_ALTO` | `safe` (Java) |
| 3 | 20 turnos válidos + modo precisión | carga 20, error 0 % | `PRECISION` | `precise` (Scala) |
| extra | 6000 turnos + modo precisión | `precise` no soporta > 5000 | `PRECISION` → fallback | `safe` |
