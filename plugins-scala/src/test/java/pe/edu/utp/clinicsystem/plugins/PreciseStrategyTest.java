package pe.edu.utp.clinicsystem.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.Result;
import pe.edu.utp.clinicsystem.plugin.Strategy;
import pe.edu.utp.clinicsystem.plugin.StrategyPlugin;

/** Java invoca el plugin Scala mediante el mismo contrato {@link Strategy}. */
class PreciseStrategyTest {

    private static TurnoPaciente t(int id, int edad, String motivo, String estado) {
        return new TurnoPaciente(id, "P" + id, edad, "2030-06-01", "09:00", motivo, estado);
    }

    @Test
    void javaUsaElPluginScalaPorElContrato() {
        Strategy<List<TurnoPaciente>, List<TurnoPaciente>> plugin = new PreciseStrategy();
        assertEquals("precise", plugin.id());
        assertTrue(plugin.supports(new Context(100, 0, true)));
    }

    @Test
    void ordenaPorPrioridadClinica() {
        List<TurnoPaciente> entrada = List.of(
                t(1, 30, "Control general", "Pendiente"),
                t(2, 70, "Dolor de pecho", "Confirmada"),
                t(3, 30, "Fiebre alta", "Pendiente"));

        Result<List<TurnoPaciente>> r = new PreciseStrategy().execute(entrada);

        assertTrue(r.isSuccess());
        assertEquals(List.of(2, 3, 1), r.getOutput().stream().map(TurnoPaciente::getCitaId).toList());
    }

    @Test
    void descartaInvalidosYDuplicadosYAvisa() {
        List<TurnoPaciente> entrada = List.of(
                t(1, 30, "Control", "Pendiente"),
                t(1, 30, "Control", "Pendiente"),
                new TurnoPaciente(2, "", 30, "x", "y", "", "Pendiente"));

        Result<List<TurnoPaciente>> r = new PreciseStrategy().execute(entrada);

        assertEquals(1, r.getOutput().size());
        assertFalse(r.getWarnings().isEmpty());
    }

    @Test
    void noSoportaColasMuyGrandes() {
        assertFalse(new PreciseStrategy().supports(new Context(5001, 0, true)));
    }

    @Test
    void declaraMetadatosDeScala() {
        StrategyPlugin meta = PreciseStrategy.class.getAnnotation(StrategyPlugin.class);
        assertEquals("Scala", meta.language());
        assertEquals("precise", meta.id());
    }
}
