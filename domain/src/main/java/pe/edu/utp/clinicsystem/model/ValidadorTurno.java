package pe.edu.utp.clinicsystem.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reglas de validación de un {@link TurnoPaciente}. Las usan el monitor (para
 * medir la tasa de error) y los plugins que validan datos.
 */
public final class ValidadorTurno {

    private static final Set<String> ESTADOS = Set.of("Pendiente", "Confirmada");

    private ValidadorTurno() {
    }

    /**
     * @param turno turno a revisar (puede ser {@code null})
     * @return lista de problemas encontrados; vacía si el turno es válido
     */
    public static List<String> errores(TurnoPaciente turno) {
        List<String> errores = new ArrayList<>();
        if (turno == null) {
            errores.add("turno nulo");
            return errores;
        }
        if (turno.getCitaId() <= 0) {
            errores.add("id de cita inválido");
        }
        if (turno.getPaciente() == null || turno.getPaciente().isBlank()) {
            errores.add("paciente vacío");
        }
        if (turno.getEdad() < 0 || turno.getEdad() > 120) {
            errores.add("edad fuera de rango");
        }
        try {
            LocalDate.parse(turno.getFecha());
        } catch (DateTimeParseException | NullPointerException e) {
            errores.add("fecha inválida");
        }
        try {
            LocalTime.parse(turno.getHora());
        } catch (DateTimeParseException | NullPointerException e) {
            errores.add("hora inválida");
        }
        if (turno.getMotivo() == null || turno.getMotivo().isBlank()) {
            errores.add("motivo vacío");
        }
        if (turno.getEstado() == null || !ESTADOS.contains(turno.getEstado())) {
            errores.add("estado no atendible");
        }
        return errores;
    }

    public static boolean esValido(TurnoPaciente turno) {
        return errores(turno).isEmpty();
    }
}
