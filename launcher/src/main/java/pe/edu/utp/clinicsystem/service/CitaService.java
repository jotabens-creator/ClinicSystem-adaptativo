package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.repository.CitaRepository;
import pe.edu.utp.clinicsystem.repository.PacienteRepository;
import pe.edu.utp.clinicsystem.repository.MedicoRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CitaService {

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public CitaService() {
        this.citaRepository = new CitaRepository();
        this.pacienteRepository = new PacienteRepository();
        this.medicoRepository = new MedicoRepository();
    }

    // REGISTRAR CITA
    public boolean registrar(Cita cita) throws SQLException {

        validarCita(cita);

        if (pacienteRepository.buscarPorId(cita.getPacienteId()) == null) {
            throw new IllegalArgumentException(
                "El paciente seleccionado no existe."
            );
        }

        if (medicoRepository.buscarPorId(cita.getMedicoId()) == null) {
            throw new IllegalArgumentException(
                "El médico seleccionado no existe."
            );
        }

        citaRepository.guardar(cita);
        return true;
    }

    // LISTAR CITAS
    public List<Cita> listar() throws SQLException {
        return citaRepository.listarTodos();
    }

    // ACTUALIZAR CITA
    public boolean actualizar(Cita cita) throws SQLException {

        if (cita.getId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona una cita válida."
            );
        }

        validarCita(cita);

        if (pacienteRepository.buscarPorId(cita.getPacienteId()) == null) {
            throw new IllegalArgumentException(
                "El paciente seleccionado no existe."
            );
        }

        if (medicoRepository.buscarPorId(cita.getMedicoId()) == null) {
            throw new IllegalArgumentException(
                "El médico seleccionado no existe."
            );
        }

        return citaRepository.actualizar(cita);
    }

    // ELIMINAR CITA
    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID de la cita no es válido."
            );
        }

        return citaRepository.eliminar(id);
    }

    // BUSCAR CITA
    public Cita buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID debe ser mayor que cero."
            );
        }

        return citaRepository.buscarPorId(id);
    }

    // VALIDAR DATOS
    private void validarCita(Cita cita) {

        if (cita == null) {
            throw new IllegalArgumentException(
                "La cita no puede estar vacía."
            );
        }

        if (cita.getPacienteId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona un paciente."
            );
        }

        if (cita.getMedicoId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona un médico."
            );
        }

        if (cita.getFecha() == null || cita.getFecha().isBlank()) {
            throw new IllegalArgumentException(
                "Ingresa la fecha de la cita."
            );
        }

        if (cita.getHora() == null || cita.getHora().isBlank()) {
            throw new IllegalArgumentException(
                "Ingresa la hora de la cita."
            );
        }

        try {
            LocalDate fecha = LocalDate.parse(cita.getFecha());

            if (fecha.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "No puedes registrar citas en fechas pasadas."
                );
            }

        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(
                "La fecha debe tener formato AAAA-MM-DD."
            );
        }

        try {
            LocalTime.parse(cita.getHora());

        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(
                "La hora debe tener formato HH:MM."
            );
        }

        if (cita.getEstado() == null ||
            !List.of("Pendiente", "Confirmada", "Cancelada")
                .contains(cita.getEstado())) {

            throw new IllegalArgumentException(
                "Selecciona un estado válido."
            );
        }
    }
}
