package pe.edu.utp.clinicsystem.adaptive;

import pe.edu.utp.clinicsystem.plugin.Result;

/**
 * Salida del motor: resultado del plugin y registro de la ejecución.
 *
 * @param result resultado del plugin
 * @param record registro con el plugin usado y el motivo
 * @param <O>    tipo de salida del plugin
 */
public record AdaptiveOutcome<O>(Result<O> result, ExecutionRecord record) {
}
