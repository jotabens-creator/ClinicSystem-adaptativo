package pe.edu.utp.clinicsystem.adaptive;

import pe.edu.utp.clinicsystem.plugin.Context;

/** Regla 2: si la tasa de datos inválidos supera el umbral, usa el plugin seguro. */
public class ErrorRateRule extends AbstractRule {

    private final double threshold;

    public ErrorRateRule(double threshold, String targetClass) {
        super("ERROR_ALTO", targetClass);
        this.threshold = threshold;
    }

    @Override
    protected boolean matches(Context c) {
        return c.getErrorRate() > threshold;
    }

    @Override
    protected String reason(Context c) {
        return String.format("error %.1f%% > %.1f%%", c.getErrorRate() * 100, threshold * 100);
    }
}
