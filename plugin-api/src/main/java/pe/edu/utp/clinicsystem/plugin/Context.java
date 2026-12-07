package pe.edu.utp.clinicsystem.plugin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Condiciones medidas por el monitor: tamaño de carga, tasa de error y modo.
 * Es inmutable (encapsulamiento): solo se crea mediante su constructor.
 */
public final class Context {

    private final int loadSize;
    private final double errorRate;
    private final boolean precisionMode;
    private final Map<String, Double> extra;

    /**
     * @param loadSize      cantidad de elementos a procesar (métrica 1)
     * @param errorRate     proporción de datos inválidos entre 0.0 y 1.0 (métrica 2)
     * @param precisionMode {@code true} si el usuario pidió máxima precisión
     */
    public Context(int loadSize, double errorRate, boolean precisionMode) {
        this(loadSize, errorRate, precisionMode, Map.of());
    }

    public Context(int loadSize, double errorRate, boolean precisionMode,
                   Map<String, Double> extra) {
        if (loadSize < 0) {
            throw new IllegalArgumentException("loadSize no puede ser negativo");
        }
        if (errorRate < 0.0 || errorRate > 1.0) {
            throw new IllegalArgumentException("errorRate debe estar entre 0 y 1");
        }
        this.loadSize = loadSize;
        this.errorRate = errorRate;
        this.precisionMode = precisionMode;
        this.extra = Collections.unmodifiableMap(new LinkedHashMap<>(extra));
    }

    public int getLoadSize() {
        return loadSize;
    }

    public double getErrorRate() {
        return errorRate;
    }

    public boolean isPrecisionMode() {
        return precisionMode;
    }

    /** @return métricas adicionales de solo lectura. */
    public Map<String, Double> getExtra() {
        return extra;
    }

    @Override
    public String toString() {
        return String.format("Context[carga=%d, error=%.1f%%, precision=%s]",
                loadSize, errorRate * 100, precisionMode);
    }
}
