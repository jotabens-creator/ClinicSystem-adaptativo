package pe.edu.utp.clinicsystem.adaptive;

import pe.edu.utp.clinicsystem.plugin.Context;

/**
 * Mide las condiciones de una entrada y las resume en un {@link Context}.
 *
 * @param <I> tipo de entrada que mide
 */
@FunctionalInterface
public interface Monitor<I> {

    /**
     * @param input entrada que se va a procesar
     * @return métricas medidas
     */
    Context measure(I input);
}
