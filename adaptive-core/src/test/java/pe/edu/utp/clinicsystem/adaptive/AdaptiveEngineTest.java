package pe.edu.utp.clinicsystem.adaptive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.plugin.Context;

class AdaptiveEngineTest {

    private static final String BASE = "pe.edu.utp.clinicsystem.adaptive.FakePlugins$";

    /** Monitor que usa el largo del texto como carga. */
    private static Monitor<String> monitor(boolean precision) {
        return s -> new Context(s.length(), 0.0, precision);
    }

    private static StrategySelector selector(String alta, String porDefecto) {
        return new StrategySelector(List.of(new HighLoadRule(5, alta)), porDefecto);
    }

    @Test
    void cambiaDePluginAutomaticamenteSegunLaCarga() {
        AdaptiveEngine<String, String> motor = new AdaptiveEngine<>(monitor(false),
                new StrategySelector(List.of(new HighLoadRule(5, BASE + "Eco")), BASE + "NoSoporta"),
                new PluginLoader(), BASE + "Eco");

        AdaptiveOutcome<String> corto = motor.process("ab");
        AdaptiveOutcome<String> largo = motor.process("abcdefghij");

        assertEquals("POR_DEFECTO", corto.record().ruleName());
        assertEquals("CARGA_ALTA", largo.record().ruleName());
        assertEquals("eco:abcdefghij", largo.result().getOutput());
        assertTrue(largo.record().reason().contains("10 > 5"));
    }

    @Test
    void usaFallbackSiElPluginNoSoportaElContexto() {
        AdaptiveEngine<String, String> motor = new AdaptiveEngine<>(monitor(false),
                selector(BASE + "NoSoporta", BASE + "NoSoporta"), new PluginLoader(), BASE + "Eco");

        AdaptiveOutcome<String> r = motor.process("abcdefghij");

        assertTrue(r.record().fallbackUsed());
        assertEquals("eco", r.record().strategyId());
        assertTrue(r.record().reason().contains("no soporta"));
    }

    @Test
    void usaFallbackSiElPluginFalla() {
        AdaptiveEngine<String, String> motor = new AdaptiveEngine<>(monitor(false),
                selector(BASE + "Rompe", BASE + "Rompe"), new PluginLoader(), BASE + "Eco");

        AdaptiveOutcome<String> r = motor.process("abcdefghij");

        assertTrue(r.result().isSuccess());
        assertTrue(r.record().fallbackUsed());
        assertTrue(r.record().reason().contains("falló"));
    }

    @Test
    void usaFallbackSiLaClaseNoSePuedeCargar() {
        AdaptiveEngine<String, String> motor = new AdaptiveEngine<>(monitor(false),
                selector("no.existe.Clase", "no.existe.Clase"), new PluginLoader(), BASE + "Eco");

        AdaptiveOutcome<String> r = motor.process("abcdefghij");

        assertEquals("eco", r.record().strategyId());
        assertTrue(r.record().fallbackUsed());
    }

    @Test
    void notificaALosObservadores() {
        List<ExecutionRecord> vistos = new ArrayList<>();
        AdaptiveEngine<String, String> motor = new AdaptiveEngine<>(monitor(false),
                selector(BASE + "Eco", BASE + "Eco"), new PluginLoader(), BASE + "Eco");
        motor.addListener(vistos::add);

        motor.process("x");
        motor.process("y");

        assertEquals(2, vistos.size());
        assertFalse(vistos.get(0).fallbackUsed());
        assertEquals("Java", vistos.get(0).language());
    }
}
