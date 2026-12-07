package pe.edu.utp.clinicsystem.adaptive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.plugin.Context;

class StrategySelectorTest {

    private final AdaptiveConfig config = AdaptiveConfig.porDefecto();
    private final StrategySelector selector = StrategySelector.desde(config);

    @Test
    void cargaAltaEligeRapido() {
        Decision d = selector.select(new Context(200, 0.0, false));
        assertEquals(config.getClaseRapida(), d.className());
        assertEquals("CARGA_ALTA", d.ruleName());
    }

    @Test
    void errorAltoEligeSeguro() {
        Decision d = selector.select(new Context(20, 0.30, false));
        assertEquals(config.getClaseSegura(), d.className());
        assertTrue(d.reason().contains("30.0%"));
    }

    @Test
    void modoPrecisionEligePrecisoAunqueHayaCargaAlta() {
        Decision d = selector.select(new Context(500, 0.0, true));
        assertEquals(config.getClasePrecisa(), d.className());
        assertEquals("PRECISION", d.ruleName());
    }

    @Test
    void sinReglaAplicableUsaPorDefecto() {
        Decision d = selector.select(new Context(10, 0.0, false));
        assertEquals("POR_DEFECTO", d.ruleName());
        assertEquals(config.getClasePorDefecto(), d.className());
    }

    @Test
    void elUmbralExactoNoDisparaLaRegla() {
        assertEquals("POR_DEFECTO", selector.select(new Context(50, 0.05, false)).ruleName());
    }
}
