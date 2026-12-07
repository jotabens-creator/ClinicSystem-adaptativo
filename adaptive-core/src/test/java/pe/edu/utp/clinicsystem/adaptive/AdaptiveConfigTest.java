package pe.edu.utp.clinicsystem.adaptive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.model.GeneradorTurnos;
import pe.edu.utp.clinicsystem.plugin.Context;

class AdaptiveConfigTest {

    @Test
    void guardaYLeeJson() throws IOException {
        Path archivo = Files.createTempFile("adaptive", ".json");
        try {
            AdaptiveConfig original = AdaptiveConfig.porDefecto();
            original.setUmbralCarga(10);
            original.setModoPrecision(true);
            original.guardar(archivo);

            AdaptiveConfig leida = AdaptiveConfig.cargar(archivo);

            assertEquals(10, leida.getUmbralCarga());
            assertTrue(leida.isModoPrecision());
            assertEquals(3, leida.getPlugins().size());
        } finally {
            Files.deleteIfExists(archivo);
        }
    }

    @Test
    void archivoInexistenteUsaValoresPorDefecto() {
        AdaptiveConfig c = AdaptiveConfig.cargar(Path.of("no-existe-" + System.nanoTime() + ".json"));
        assertEquals(50, c.getUmbralCarga());
    }

    @Test
    void rechazaUmbralesInvalidos() throws IOException {
        Path archivo = Files.createTempFile("adaptive", ".json");
        try {
            Files.writeString(archivo, "{\"umbralCarga\": 0}");
            assertThrows(IllegalStateException.class, () -> AdaptiveConfig.cargar(archivo));
        } finally {
            Files.deleteIfExists(archivo);
        }
    }

    @Test
    void elUmbralDelJsonCambiaLaDecision() {
        AdaptiveConfig c = AdaptiveConfig.porDefecto();
        c.setUmbralCarga(5);
        assertEquals("CARGA_ALTA", StrategySelector.desde(c).select(new Context(6, 0, false)).ruleName());
    }

    @Test
    void monitorMideCargaYTasaDeError() {
        TurnoMonitor monitor = new TurnoMonitor(() -> true);
        Context c = monitor.measure(GeneradorTurnos.generar(20, 100, 1L));
        assertEquals(20, c.getLoadSize());
        assertEquals(1.0, c.getErrorRate());
        assertTrue(c.isPrecisionMode());
        assertEquals(0.0, monitor.measure(java.util.List.of()).getErrorRate());
    }
}
