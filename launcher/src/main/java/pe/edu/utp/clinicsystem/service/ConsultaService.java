package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Consulta;
import pe.edu.utp.clinicsystem.repository.ConsultaRepository;
import pe.edu.utp.clinicsystem.repository.CitaRepository;

import java.sql.SQLException;
import java.util.List;

public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;

    public ConsultaService() {
        this.consultaRepository = new ConsultaRepository();
        this.citaRepository = new CitaRepository();
    }

    // REGISTRAR CONSULTA
    public boolean registrar(Consulta consulta) throws SQLException {

        validarConsulta(consulta);

        if (citaRepository.buscarPorId(consulta.getCitaId()) == null) {
            throw new IllegalArgumentException(
                "La cita seleccionada no existe."
            );
        }

        return consultaRepository.guardar(consulta);
    }

    // LISTAR CONSULTAS
    public List<Consulta> listar() throws SQLException {
        return consultaRepository.listarTodos();
    }

    // BUSCAR CONSULTA
    public Consulta buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID de la consulta no es válido."
            );
        }

        return consultaRepository.buscarPorId(id);
    }

    // ACTUALIZAR CONSULTA
    public boolean actualizar(Consulta consulta) throws SQLException {

        if (consulta == null || consulta.getId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona una consulta válida."
            );
        }

        validarConsulta(consulta);

        if (citaRepository.buscarPorId(consulta.getCitaId()) == null) {
            throw new IllegalArgumentException(
                "La cita seleccionada no existe."
            );
        }

        return consultaRepository.actualizar(consulta);
    }

    // ELIMINAR CONSULTA
    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID de la consulta no es válido."
            );
        }

        return consultaRepository.eliminar(id);
    }

    // VALIDAR DATOS
    private void validarConsulta(Consulta consulta) {

        if (consulta == null) {
            throw new IllegalArgumentException(
                "Los datos de la consulta son obligatorios."
            );
        }

        if (consulta.getCitaId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona una cita."
            );
        }

        if (consulta.getMotivoConsulta() == null ||
                consulta.getMotivoConsulta().isBlank()) {
            throw new IllegalArgumentException(
                "El motivo de consulta es obligatorio."
            );
        }

        if (consulta.getDiagnostico() == null ||
                consulta.getDiagnostico().isBlank()) {
            throw new IllegalArgumentException(
                "El diagnóstico es obligatorio."
            );
        }
    }
}
