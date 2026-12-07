package pe.edu.utp.clinicsystem.plugin;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase abstracta base (patrón Template Method): mide el tiempo, captura
 * errores y arma el {@link Result}. Las subclases solo implementan
 * {@link #doExecute(Object, List)}.
 *
 * @param <I> tipo de la entrada
 * @param <O> tipo de la salida
 */
public abstract class AbstractStrategy<I, O> implements Strategy<I, O> {

    private final String id;

    protected AbstractStrategy(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del plugin es obligatorio");
        }
        this.id = id;
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final Result<O> execute(I input) {
        long inicio = System.nanoTime();
        List<String> avisos = new ArrayList<>();
        try {
            O salida = doExecute(input, avisos);
            return Result.ok(salida, id, System.nanoTime() - inicio, resumen(salida), avisos);
        } catch (RuntimeException e) {
            return Result.failure(id, System.nanoTime() - inicio,
                    "Error en " + id + ": " + e.getMessage());
        }
    }

    /**
     * Lógica propia de cada plugin.
     *
     * @param input  entrada
     * @param avisos lista donde el plugin agrega advertencias
     * @return la salida
     */
    protected abstract O doExecute(I input, List<String> avisos);

    /** Texto breve del resultado; las subclases pueden redefinirlo. */
    protected String resumen(O salida) {
        return "Procesado con " + id;
    }
}
