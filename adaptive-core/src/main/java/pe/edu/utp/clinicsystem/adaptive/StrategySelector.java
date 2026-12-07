package pe.edu.utp.clinicsystem.adaptive;

import java.util.List;
import java.util.Optional;

import pe.edu.utp.clinicsystem.plugin.Context;

/**
 * Elige el plugin evaluando las reglas en orden de prioridad. La primera que
 * aplica gana; si ninguna aplica se usa la decisión por defecto.
 */
public class StrategySelector {

    private final List<AdaptationRule> rules;
    private final String defaultClass;

    public StrategySelector(List<AdaptationRule> rules, String defaultClass) {
        this.rules = List.copyOf(rules);
        this.defaultClass = defaultClass;
    }

    /** Crea el selector con las tres reglas del proyecto según la configuración. */
    public static StrategySelector desde(AdaptiveConfig config) {
        return new StrategySelector(List.of(
                new PrecisionModeRule(config.getClasePrecisa()),
                new ErrorRateRule(config.getUmbralError(), config.getClaseSegura()),
                new HighLoadRule(config.getUmbralCarga(), config.getClaseRapida())),
                config.getClasePorDefecto());
    }

    /**
     * @param c métricas medidas
     * @return decisión con clase, regla y motivo
     */
    public Decision select(Context c) {
        return rules.stream()
                .map(r -> r.evaluate(c))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(() -> new Decision(defaultClass, "POR_DEFECTO",
                        "ninguna regla aplicó (" + c + ")"));
    }

    public List<AdaptationRule> getRules() {
        return rules;
    }
}
