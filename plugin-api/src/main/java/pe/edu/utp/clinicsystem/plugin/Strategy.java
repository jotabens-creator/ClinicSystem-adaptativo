package pe.edu.utp.clinicsystem.plugin;

/**
 * Contrato común de toda implementación intercambiable del sistema.
 * <p>
 * El núcleo adaptativo trabaja solo con esta interfaz y nunca con una clase
 * concreta. Toda implementación debe ser pública, no abstracta y tener un
 * constructor público sin parámetros para que Reflection pueda crearla.
 *
 * @param <I> tipo de la entrada
 * @param <O> tipo de la salida
 */
public interface Strategy<I, O> {

    /** @return identificador corto y único del plugin (ej. "fast"). */
    String id();

    /**
     * Indica si el plugin puede trabajar bajo las condiciones medidas.
     *
     * @param c contexto con las métricas actuales
     * @return {@code true} si el plugin es utilizable
     */
    boolean supports(Context c);

    /**
     * Ejecuta el comportamiento intercambiable.
     *
     * @param input datos de entrada
     * @return resultado con la salida y datos de la ejecución
     */
    Result<O> execute(I input);
}
