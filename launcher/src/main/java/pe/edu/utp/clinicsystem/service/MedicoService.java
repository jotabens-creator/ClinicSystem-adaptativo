package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Medico;
import pe.edu.utp.clinicsystem.repository.MedicoRepository;

import java.sql.SQLException;
import java.util.List;

public class MedicoService {

    private final MedicoRepository repositorio;

    public MedicoService() {
        this.repositorio = new MedicoRepository();
    }

    // REGISTRAR MEDICO
    public boolean registrar(Medico medico) throws SQLException {

        validarMedico(medico);

        if (repositorio.buscarPorDni(medico.getDni()) != null) {
            throw new IllegalArgumentException(
                "Ya existe un médico con ese DNI."
            );
        }

        return repositorio.guardar(medico);
    }

    // LISTAR MEDICOS
    public List<Medico> listar() throws SQLException {
        return repositorio.listarTodos();
    }

    // ACTUALIZAR MEDICO
    public boolean actualizar(Medico medico) throws SQLException {

        validarMedico(medico);

        Medico existente = repositorio.buscarPorDni(medico.getDni());

        if (existente != null && existente.getId() != medico.getId()) {
            throw new IllegalArgumentException(
                "El DNI pertenece a otro médico."
            );
        }

        return repositorio.actualizar(medico);
    }

    // ELIMINAR MEDICO
    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID del médico no es válido."
            );
        }

        return repositorio.eliminar(id);
    }

    // BUSCAR POR DNI
    public Medico buscarPorDni(String dni) throws SQLException {

        if (dni == null || !dni.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                "El DNI debe contener exactamente 8 números."
            );
        }

        return repositorio.buscarPorDni(dni);
    }

    // VALIDAR DATOS
    private void validarMedico(Medico medico) {

        if (medico == null) {
            throw new IllegalArgumentException(
                "Los datos del médico son obligatorios."
            );
        }

        if (medico.getDni() == null ||
                !medico.getDni().matches("\\d{8}")) {
            throw new IllegalArgumentException(
                "El DNI debe contener exactamente 8 números."
            );
        }

        if (medico.getNombres() == null ||
                medico.getNombres().isBlank()) {
            throw new IllegalArgumentException(
                "Los nombres son obligatorios."
            );
        }

        if (medico.getApellidos() == null ||
                medico.getApellidos().isBlank()) {
            throw new IllegalArgumentException(
                "Los apellidos son obligatorios."
            );
        }

        if (medico.getEspecialidad() == null ||
                medico.getEspecialidad().isBlank()) {
            throw new IllegalArgumentException(
                "La especialidad es obligatoria."
            );
        }

        if (medico.getCorreo() != null &&
                !medico.getCorreo().isBlank() &&
                !medico.getCorreo().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
                )) {
            throw new IllegalArgumentException(
                "El correo electrónico no tiene un formato válido."
            );
        }
    }
}
