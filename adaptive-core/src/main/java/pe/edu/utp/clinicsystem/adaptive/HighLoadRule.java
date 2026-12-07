package pe.edu.utp.clinicsystem.adaptive;

import pe.edu.utp.clinicsystem.plugin.Context;

/** Regla 3: si la cola es muy grande, usa el plugin rápido. */
public class HighLoadRule extends AbstractRule {

    private final int threshold;

    public HighLoadRule(int threshold, String targetClass) {
        super("CARGA_ALTA", targetClass);
        this.threshold = threshold;
    }

    @Override
    protected boolean matches(Context c) {
        return c.getLoadSize() > threshold;
    }

    @Override
    protected String reason(Context c) {
        return "carga " + c.getLoadSize() + " > " + threshold + " turnos";
    }
}
