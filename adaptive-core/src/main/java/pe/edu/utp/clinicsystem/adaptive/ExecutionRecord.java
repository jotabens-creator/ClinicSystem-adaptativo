package pe.edu.utp.clinicsystem.adaptive;

import java.time.LocalDateTime;

/**
 * Registro de una ejecución adaptativa: qué se usó y por qué.
 */
public record ExecutionRecord(
        LocalDateTime timestamp,
        String strategyId,
        String className,
        String language,
        String ruleName,
        String reason,
        int loadSize,
        double errorRate,
        boolean precisionMode,
        double elapsedMillis,
        boolean success,
        boolean fallbackUsed,
        String message) {

    /** @return línea de texto para consola y registros. */
    public String resumen() {
        return String.format("[%s] plugin=%s (%s) regla=%s motivo=\"%s\" carga=%d error=%.1f%% "
                        + "tiempo=%.3fms exito=%s%s",
                timestamp.toLocalTime().withNano(0), strategyId, language, ruleName, reason,
                loadSize, errorRate * 100, elapsedMillis, success, fallbackUsed ? " [FALLBACK]" : "");
    }
}
