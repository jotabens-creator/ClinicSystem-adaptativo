package pe.edu.utp.clinicsystem.adaptive;

import java.util.Optional;

import pe.edu.utp.clinicsystem.plugin.Context;

/** Regla que, dadas las métricas, puede elegir un plugin. */
public interface AdaptationRule {

    /** @return nombre de la regla para el registro. */
    String name();

    /**
     * @param c métricas actuales
     * @return la decisión si la regla aplica; vacío si no aplica
     */
    Optional<Decision> evaluate(Context c);
}
