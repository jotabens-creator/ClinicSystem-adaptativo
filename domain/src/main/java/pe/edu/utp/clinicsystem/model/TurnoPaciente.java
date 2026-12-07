package pe.edu.utp.clinicsystem.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.Period;

/**
 * Turno de un paciente en la cola de atención. Es la entrada y la salida del
 * comportamiento adaptable (ordenar la cola). Es inmutable.
 */
public final class TurnoPaciente {

    private final int citaId;
    private final String paciente;
    private final int edad;
    private final String fecha;
    private final String hora;
    private final String motivo;
    private final String estado;

    public TurnoPaciente(int citaId, String paciente, int edad,
                         String fecha, String hora, String motivo, String estado) {
        this.citaId = citaId;
        this.paciente = paciente;
        this.edad = edad;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    /**
     * Construye un turno a partir de una cita y su paciente (composición de
     * las entidades existentes de ClinicSystem).
     *
     * @param cita     cita registrada
     * @param paciente paciente de la cita (puede ser {@code null})
     * @return turno listo para la cola; la edad es -1 si no se puede calcular
     */
    public static TurnoPaciente desde(Cita cita, Paciente paciente) {
        String nombre = paciente == null ? null
                : (paciente.getNombres() + " " + paciente.getApellidos()).trim();
        return new TurnoPaciente(cita.getId(), nombre, calcularEdad(paciente),
                cita.getFecha(), cita.getHora(), cita.getMotivo(), cita.getEstado());
    }

    private static int calcularEdad(Paciente paciente) {
        if (paciente == null || paciente.getFechaNacimiento() == null) {
            return -1;
        }
        try {
            return Period.between(LocalDate.parse(paciente.getFechaNacimiento()),
                    LocalDate.now()).getYears();
        } catch (DateTimeParseException e) {
            return -1;
        }
    }

    public int getCitaId() {
        return citaId;
    }

    public String getPaciente() {
        return paciente;
    }

    public int getEdad() {
        return edad;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public String getMotivo() {
        return motivo;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "#" + citaId + " " + paciente + " (" + fecha + " " + hora + ")";
    }
}
