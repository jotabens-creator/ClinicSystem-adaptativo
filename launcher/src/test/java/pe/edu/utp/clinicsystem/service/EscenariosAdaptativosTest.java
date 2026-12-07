package pe.edu.utp.clinicsystem.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.adaptive.AdaptiveOutcome;
import pe.edu.utp.clinicsystem.adaptive.ExecutionRecord;
import pe.edu.utp.clinicsystem.model.GeneradorTurnos;
import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.model.ValidadorTurno;

/**
 * Pruebas de integración de los tres escenarios con los plugins reales
 * (Java y Scala) cargados por Reflection.
 */
class EscenariosAdaptativosTest {

    private ColaAtencionService nuevoServicio() {
        return new ColaAtencionService(Path.of("no-existe-" + System.nanoTime() + ".json"), false);
    }

    private ExecutionRecord ejecutar(ColaAtencionService s, EscenarioDemo e) {
        s.setModoPrecision(e.isModoPrecision());
        return s.procesar(e.turnos()).record();
    }

    @Test
    void descubreLosTresPluginsSinRechazos() {
        ColaAtencionService s = nuevoServicio();
        assertEquals(3, s.getRegistro().getDescubiertos().size());
        assertTrue(s.getRegistro().getRechazados().isEmpty());
        assertTrue(s.getRegistro().getDescubiertos().stream().anyMatch(d -> d.language().equals("Scala")));
    }

    @Test
    void escenario1CargaAltaUsaFastJava() {
        ExecutionRecord r = ejecutar(nuevoServicio(), EscenarioDemo.CARGA_ALTA);
        assertEquals("fast", r.strategyId());
        assertEquals("Java", r.language());
        assertEquals("CARGA_ALTA", r.ruleName());
        assertFalse(r.fallbackUsed());
    }

    @Test
    void escenario2DatosConErroresUsaSafeJava() {
        AdaptiveOutcome<List<TurnoPaciente>> salida = nuevoServicio().procesar(EscenarioDemo.DATOS_CON_ERRORES.turnos());
        assertEquals("safe", salida.record().strategyId());
        assertEquals("ERROR_ALTO", salida.record().ruleName());
        assertTrue(salida.record().errorRate() > 0.05);
        assertTrue(salida.result().getOutput().stream().allMatch(ValidadorTurno::esValido));
        assertFalse(salida.result().getWarnings().isEmpty());
    }

    @Test
    void escenario3ModoPrecisionUsaPreciseScala() {
        ExecutionRecord r = ejecutar(nuevoServicio(), EscenarioDemo.MODO_PRECISION);
        assertEquals("precise", r.strategyId());
        assertEquals("Scala", r.language());
        assertEquals("PRECISION", r.ruleName());
        assertTrue(r.success());
    }

    @Test
    void elSistemaCambiaDePluginAutomaticamenteConLaMismaInstancia() {
        ColaAtencionService s = nuevoServicio();
        List<String> usados = List.of(
                ejecutar(s, EscenarioDemo.CARGA_ALTA).strategyId(),
                ejecutar(s, EscenarioDemo.DATOS_CON_ERRORES).strategyId(),
                ejecutar(s, EscenarioDemo.MODO_PRECISION).strategyId());
        assertEquals(List.of("fast", "safe", "precise"), usados);
    }

    @Test
    void colaMuyGrandeEnModoPrecisionCaeAlFallbackSeguro() {
        ColaAtencionService s = nuevoServicio();
        s.setModoPrecision(true);

        ExecutionRecord r = s.procesar(GeneradorTurnos.generar(6000, 0, 5L)).record();

        assertTrue(r.fallbackUsed());
        assertEquals("safe", r.strategyId());
        assertTrue(r.reason().contains("no soporta"));
    }
}
