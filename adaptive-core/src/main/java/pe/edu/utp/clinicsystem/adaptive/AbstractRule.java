package pe.edu.utp.clinicsystem.adaptive;

import java.util.Optional;

import pe.edu.utp.clinicsystem.plugin.Context;

/**
 * Clase abstracta de las reglas (Template Method): {@link #evaluate} decide
 * con {@link #matches} y arma la {@link Decision} con {@link #reason}.
 */
public abstract class AbstractRule implements AdaptationRule {

    private final String name;
    private final String targetClass;

    protected AbstractRule(String name, String targetClass) {
        this.name = name;
        this.targetClass = targetClass;
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final Optional<Decision> evaluate(Context c) {
        return matches(c)
                ? Optional.of(new Decision(targetClass, name, reason(c)))
                : Optional.empty();
    }

    /** @return {@code true} si la regla aplica a las métricas dadas. */
    protected abstract boolean matches(Context c);

    /** @return explicación con los valores que motivaron la elección. */
    protected abstract String reason(Context c);
}
