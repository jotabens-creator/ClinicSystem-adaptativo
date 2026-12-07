package pe.edu.utp.clinicsystem.plugins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.plugin.Context;
import pe.edu.utp.clinicsystem.plugin.Result;
import pe.edu.utp.clinicsystem.plugin.Strategy;

class PluginsJavaTest {

    private static TurnoPaciente t(int id, String fecha, String hora) {
        return new TurnoPaciente(id, "P" + id, 40, fecha, hora, "Control", "Pendiente");
    }

    @Test
    void polimorfismoMismoContratoDistintoComportamiento() {
        List<Strategy<List<TurnoPaciente>, List<TurnoPaciente>>> plugins =
                List.of(new FastStrategy(), new SafeStrategy());
        List<TurnoPaciente> entrada = List.of(t(2, "2030-06-02", "10:00"), t(1, "2030-06-01", "09:00"));

        for (Strategy<List<TurnoPaciente>, List<TurnoPaciente>> p : plugins) {
            Result<List<TurnoPaciente>> r = p.execute(entrada);
            assertTrue(r.isSuccess());
            assertEquals(1, r.getOutput().get(0).getCitaId());
            assertEquals(p.id(), r.getStrategyId());
        }
    }

    @Test
    void safeDescartaInvalidosYDuplicadosYAvisa() {
        List<TurnoPaciente> entrada = new ArrayList<>();
        entrada.add(t(1, "2030-06-01", "09:00"));
        entrada.add(t(1, "2030-06-01", "09:00"));
        entrada.add(new TurnoPaciente(3, "", 40, "xx", "yy", "", "Pendiente"));
        entrada.add(null);

        Result<List<TurnoPaciente>> r = new SafeStrategy().execute(entrada);

        assertTrue(r.isSuccess());
        assertEquals(1, r.getOutput().size());
        assertEquals(2, r.getWarnings().size());
    }

    @Test
    void fastFallaConDatosCorruptosEnLugarDeOcultarlos() {
        List<TurnoPaciente> entrada = new ArrayList<>();
        entrada.add(t(1, "2030-06-01", "09:00"));
        entrada.add(null);

        Result<List<TurnoPaciente>> r = new FastStrategy().execute(entrada);

        assertFalse(r.isSuccess());
        assertTrue(r.getMessage().contains("fast"));
    }

    @Test
    void ambosSoportanCualquierContexto() {
        Context c = new Context(1_000_000, 0.9, true);
        assertTrue(new FastStrategy().supports(c));
        assertTrue(new SafeStrategy().supports(c));
    }
}
