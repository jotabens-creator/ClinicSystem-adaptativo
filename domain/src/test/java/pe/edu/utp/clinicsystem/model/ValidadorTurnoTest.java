package pe.edu.utp.clinicsystem.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ValidadorTurnoTest {

    private static TurnoPaciente valido() {
        return new TurnoPaciente(1, "Ana Pérez", 30, "2030-06-10", "09:30", "Control", "Pendiente");
    }

    @Test
    void turnoCorrectoNoTieneErrores() {
        assertTrue(ValidadorTurno.errores(valido()).isEmpty());
        assertTrue(ValidadorTurno.esValido(valido()));
    }

    @Test
    void detectaFechaYHoraInvalidas() {
        TurnoPaciente t = new TurnoPaciente(1, "Ana", 30, "31/02/2030", "25:99", "Control", "Pendiente");
        List<String> errores = ValidadorTurno.errores(t);
        assertTrue(errores.contains("fecha inválida"));
        assertTrue(errores.contains("hora inválida"));
    }

    @Test
    void detectaTurnoNuloYEstadoCancelado() {
        assertFalse(ValidadorTurno.esValido(null));
        TurnoPaciente t = new TurnoPaciente(1, "Ana", 30, "2030-06-10", "09:30", "Control", "Cancelada");
        assertEquals(List.of("estado no atendible"), ValidadorTurno.errores(t));
    }

    @Test
    void generadorEsReproducibleYRespetaElPorcentaje() {
        List<TurnoPaciente> a = GeneradorTurnos.generar(200, 0, 7L);
        List<TurnoPaciente> b = GeneradorTurnos.generar(200, 0, 7L);
        assertEquals(200, a.size());
        assertEquals(a.get(10).getFecha(), b.get(10).getFecha());
        assertTrue(a.stream().allMatch(ValidadorTurno::esValido));

        List<TurnoPaciente> malos = GeneradorTurnos.generar(100, 100, 7L);
        assertTrue(malos.stream().noneMatch(ValidadorTurno::esValido));
    }
}
