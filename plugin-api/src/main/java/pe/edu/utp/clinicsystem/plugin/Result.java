package pe.edu.utp.clinicsystem.plugin;

import java.util.List;

/**
 * Resultado inmutable de ejecutar un {@link Strategy}.
 *
 * @param <O> tipo de la salida
 */
public final class Result<O> {

    private final O output;
    private final String strategyId;
    private final long elapsedNanos;
    private final boolean success;
    private final String message;
    private final List<String> warnings;

    public Result(O output, String strategyId, long elapsedNanos,
                  boolean success, String message, List<String> warnings) {
        this.output = output;
        this.strategyId = strategyId;
        this.elapsedNanos = elapsedNanos;
        this.success = success;
        this.message = message;
        this.warnings = List.copyOf(warnings);
    }

    public static <O> Result<O> ok(O output, String strategyId, long elapsedNanos,
                                   String message, List<String> warnings) {
        return new Result<>(output, strategyId, elapsedNanos, true, message, warnings);
    }

    public static <O> Result<O> failure(String strategyId, long elapsedNanos, String message) {
        return new Result<>(null, strategyId, elapsedNanos, false, message, List.of());
    }

    public O getOutput() {
        return output;
    }

    public String getStrategyId() {
        return strategyId;
    }

    public long getElapsedNanos() {
        return elapsedNanos;
    }

    public double getElapsedMillis() {
        return elapsedNanos / 1_000_000.0;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
