package pe.edu.utp.clinicsystem.adaptive;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.Result;
import pe.edu.utp.clinicsystem.plugin.Strategy;

/**
 * Motor adaptativo: Entrada → Monitor → Selector → Reflection → Plugin →
 * Resultado → Registro. Conoce solo la interfaz {@link Strategy}.
 *
 * @param <I> tipo de entrada
 * @param <O> tipo de salida
 */
public class AdaptiveEngine<I, O> {

    private final Monitor<I> monitor;
    private final StrategySelector selector;
    private final PluginLoader loader;
    private final String fallbackClass;
    private final Map<String, Strategy<I, O>> cache = new HashMap<>();
    private final List<ExecutionListener> listeners = new ArrayList<>();

    public AdaptiveEngine(Monitor<I> monitor, StrategySelector selector,
                          PluginLoader loader, String fallbackClass) {
        this.monitor = monitor;
        this.selector = selector;
        this.loader = loader;
        this.fallbackClass = fallbackClass;
    }

    public void addListener(ExecutionListener listener) {
        listeners.add(listener);
    }

    /**
     * Ejecuta el flujo adaptativo completo.
     *
     * @param input entrada a procesar
     * @return resultado y registro de la ejecución
     */
    public AdaptiveOutcome<O> process(I input) {
        Context contexto = monitor.measure(input);
        Decision decision = selector.select(contexto);

        String clase = decision.className();
        String motivo = decision.reason();
        boolean fallback = false;

        Strategy<I, O> plugin = null;
        try {
            plugin = obtener(clase);
            if (!plugin.supports(contexto)) {
                motivo += "; " + plugin.id() + " no soporta el contexto, se usa fallback";
                plugin = null;
            }
        } catch (PluginLoadException e) {
            motivo += "; no se pudo cargar (" + e.getMessage() + "), se usa fallback";
        }

        if (plugin == null) {
            clase = fallbackClass;
            plugin = obtener(clase);
            fallback = true;
        }

        Result<O> resultado = plugin.execute(input);

        if (!resultado.isSuccess() && !fallback && !clase.equals(fallbackClass)) {
            motivo += "; " + plugin.id() + " falló (" + resultado.getMessage() + "), se usa fallback";
            clase = fallbackClass;
            plugin = obtener(clase);
            resultado = plugin.execute(input);
            fallback = true;
        }

        ExecutionRecord registro = new ExecutionRecord(
                LocalDateTime.now(), plugin.id(), clase, lenguaje(clase),
                decision.ruleName(), motivo, contexto.getLoadSize(), contexto.getErrorRate(),
                contexto.isPrecisionMode(), resultado.getElapsedMillis(),
                resultado.isSuccess(), fallback, resultado.getMessage());

        listeners.forEach(l -> l.onExecution(registro));
        return new AdaptiveOutcome<>(resultado, registro);
    }

    private Strategy<I, O> obtener(String className) {
        Strategy<I, O> existente = cache.get(className);
        if (existente != null) {
            return existente;
        }
        Strategy<I, O> nuevo = loader.crear(className);
        cache.put(className, nuevo);
        return nuevo;
    }

    private String lenguaje(String className) {
        try {
            return loader.inspeccionar(className).language();
        } catch (PluginLoadException e) {
            return "?";
        }
    }
}
