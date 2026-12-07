package pe.edu.utp.clinicsystem.service;

import java.util.List;

import pe.edu.utp.clinicsystem.model.GeneradorTurnos;
import pe.edu.utp.clinicsystem.model.TurnoPaciente;

/**
 * Los tres escenarios de la consigna. Cada uno genera datos reproducibles que
 * disparan una regla distinta y, por lo tanto, un plugin distinto.
 */
public enum EscenarioDemo {

    /** Carga alta → regla CARGA_ALTA → FastStrategy (Java). */
    CARGA_ALTA("Escenario 1 - Carga alta: 200 turnos sin errores", 200, 0, false, 11L),

    /** Muchos datos inválidos → regla ERROR_ALTO → SafeStrategy (Java). */
    DATOS_CON_ERRORES("Escenario 2 - Datos con errores: 40 turnos, 30% inválidos", 40, 30, false, 20L),

    /** Modo precisión → regla PRECISION → PreciseStrategy (Scala). */
    MODO_PRECISION("Escenario 3 - Modo precisión: 20 turnos", 20, 0, true, 33L);

    private final String etiqueta;
    private final int cantidad;
    private final int porcentajeInvalido;
    private final boolean modoPrecision;
    private final long semilla;

    EscenarioDemo(String etiqueta, int cantidad, int porcentajeInvalido,
                  boolean modoPrecision, long semilla) {
        this.etiqueta = etiqueta;
        this.cantidad = cantidad;
        this.porcentajeInvalido = porcentajeInvalido;
        this.modoPrecision = modoPrecision;
        this.semilla = semilla;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean isModoPrecision() {
        return modoPrecision;
    }

    /** @return datos de entrada del escenario. */
    public List<TurnoPaciente> turnos() {
        return GeneradorTurnos.generar(cantidad, porcentajeInvalido, semilla);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
