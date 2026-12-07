package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Paciente;
import pe.edu.utp.clinicsystem.repository.PacienteRepository;

import java.sql.SQLException;
import java.util.List;

public class PacienteService {

    private final PacienteRepository repositorio;

    public PacienteService() {
        this.repositorio = new PacienteRepository();
    }

    // Registrar paciente
    public boolean registrar(Paciente paciente) throws SQLException {

        validarPaciente(paciente);

        if (repositorio.buscarPorDni(paciente.getDni()) != null) {
            throw new IllegalArgumentException(
                "Ya existe un paciente con ese DNI."
            );
        }

        return repositorio.guardar(paciente);
    }

    // Listar pacientes
    public List<Paciente> listar() throws SQLException {
        return repositorio.listarTodos();
    }

    // Actualizar paciente
    public boolean actualizar(Paciente paciente) throws SQLException {

        validarPaciente(paciente);

        Paciente existente =
                repositorio.buscarPorDni(paciente.getDni());

        if (existente != null && existente.getId() != paciente.getId()) {
            throw new IllegalArgumentException(
                "El DNI pertenece a otro paciente."
            );
        }

        return repositorio.actualizar(paciente);
    }

    // Eliminar paciente
    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID del paciente no es válido."
            );
        }

        return repositorio.eliminar(id);
    }

    // Buscar paciente por DNI
    public Paciente buscarPorDni(String dni) throws SQLException {

        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                "El DNI debe contener exactamente 8 números."
            );
        }

        return repositorio.buscarPorDni(dni);
    }

    // Validar los datos del paciente
    private void validarPaciente(Paciente paciente) {

        if (paciente == null) {
            throw new IllegalArgumentException(
                "Los datos del paciente son obligatorios."
            );
        }

        if (paciente.getDni() == null ||
                !paciente.getDni().matches("\\d{8}")) {
            throw new IllegalArgumentException(
                "El DNI debe contener exactamente 8 números."
            );
        }

        if (paciente.getNombres() == null ||
                paciente.getNombres().isBlank()) {
            throw new IllegalArgumentException(
                "Los nombres son obligatorios."
            );
        }

        if (paciente.getApellidos() == null ||
                paciente.getApellidos().isBlank()) {
            throw new IllegalArgumentException(
                "Los apellidos son obligatorios."
            );
        }

        if (paciente.getCorreo() != null &&
                !paciente.getCorreo().isBlank() &&
                !paciente.getCorreo().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
                )) {
            throw new IllegalArgumentException(
                "El correo electrónico no tiene un formato válido."
            );
        }
    }
}
