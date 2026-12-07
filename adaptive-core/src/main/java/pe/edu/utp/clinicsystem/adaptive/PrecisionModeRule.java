package pe.edu.utp.clinicsystem.adaptive;

import pe.edu.utp.clinicsystem.plugin.Context;

/** Regla 1: si el usuario activó el modo precisión, usa el plugin preciso. */
public class PrecisionModeRule extends AbstractRule {

    public PrecisionModeRule(String targetClass) {
        super("PRECISION", targetClass);
    }

    @Override
    protected boolean matches(Context c) {
        return c.isPrecisionMode();
    }

    @Override
    protected String reason(Context c) {
        return "modo precisión activado";
    }
}
