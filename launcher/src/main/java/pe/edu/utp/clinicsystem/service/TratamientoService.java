package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Tratamiento;
import pe.edu.utp.clinicsystem.repository.TratamientoRepository;
import pe.edu.utp.clinicsystem.repository.ConsultaRepository;
import pe.edu.utp.clinicsystem.repository.MedicamentoRepository;

import java.sql.SQLException;
import java.util.List;

public class TratamientoService {

    private final TratamientoRepository tratamientoRepository;
    private final ConsultaRepository consultaRepository;
    private final MedicamentoRepository medicamentoRepository;

    public TratamientoService() {

        this.tratamientoRepository =
                new TratamientoRepository();

        this.consultaRepository =
                new ConsultaRepository();

        this.medicamentoRepository =
                new MedicamentoRepository();
    }

    // REGISTRAR
    public boolean registrar(Tratamiento tratamiento)
            throws SQLException {

        validar(tratamiento);

        if (consultaRepository.buscarPorId(
                tratamiento.getConsultaId()) == null) {

            throw new IllegalArgumentException(
                "La consulta seleccionada no existe."
            );
        }

        if (medicamentoRepository.buscarPorId(
                tratamiento.getMedicamentoId()) == null) {

            throw new IllegalArgumentException(
                "El medicamento seleccionado no existe."
            );
        }

        return tratamientoRepository.guardar(tratamiento);
    }

    // LISTAR
    public List<Tratamiento> listar() throws SQLException {
        return tratamientoRepository.listarTodos();
    }

    // BUSCAR
    public Tratamiento buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID del tratamiento no es válido."
            );
        }

        return tratamientoRepository.buscarPorId(id);
    }

    // ACTUALIZAR
    public boolean actualizar(Tratamiento tratamiento)
            throws SQLException {

        if (tratamiento == null || tratamiento.getId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona un tratamiento válido."
            );
        }

        validar(tratamiento);

        if (consultaRepository.buscarPorId(
                tratamiento.getConsultaId()) == null) {

            throw new IllegalArgumentException(
                "La consulta seleccionada no existe."
            );
        }

        if (medicamentoRepository.buscarPorId(
                tratamiento.getMedicamentoId()) == null) {

            throw new IllegalArgumentException(
                "El medicamento seleccionado no existe."
            );
        }

        return tratamientoRepository.actualizar(tratamiento);
    }

    // ELIMINAR
    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID del tratamiento no es válido."
            );
        }

        return tratamientoRepository.eliminar(id);
    }

    // VALIDAR DATOS
    private void validar(Tratamiento tratamiento) {

        if (tratamiento == null) {
            throw new IllegalArgumentException(
                "Los datos del tratamiento son obligatorios."
            );
        }

        if (tratamiento.getConsultaId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona una consulta."
            );
        }

        if (tratamiento.getMedicamentoId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona un medicamento."
            );
        }

        if (tratamiento.getDosis() == null ||
                tratamiento.getDosis().isBlank()) {

            throw new IllegalArgumentException(
                "La dosis es obligatoria."
            );
        }

        if (tratamiento.getFrecuencia() == null ||
                tratamiento.getFrecuencia().isBlank()) {

            throw new IllegalArgumentException(
                "La frecuencia es obligatoria."
            );
        }

        if (tratamiento.getDuracion() == null ||
                tratamiento.getDuracion().isBlank()) {

            throw new IllegalArgumentException(
                "La duración es obligatoria."
            );
        }
    }
}
