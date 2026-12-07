package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Medicamento;
import pe.edu.utp.clinicsystem.repository.MedicamentoRepository;

import java.sql.SQLException;
import java.util.List;

public class MedicamentoService {

    private final MedicamentoRepository repository =
            new MedicamentoRepository();

    public boolean registrar(Medicamento medicamento)
            throws SQLException {

        validar(medicamento);

        return repository.guardar(medicamento);
    }

    public List<Medicamento> listar() throws SQLException {
        return repository.listarTodos();
    }

    public Medicamento buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("ID no válido.");
        }

        return repository.buscarPorId(id);
    }

    public boolean actualizar(Medicamento medicamento)
            throws SQLException {

        if (medicamento == null || medicamento.getId() <= 0) {
            throw new IllegalArgumentException(
                "Selecciona un medicamento válido."
            );
        }

        validar(medicamento);

        return repository.actualizar(medicamento);
    }

    public boolean eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("ID no válido.");
        }

        return repository.eliminar(id);
    }

    private void validar(Medicamento medicamento) {

        if (medicamento == null) {
            throw new IllegalArgumentException(
                "Los datos son obligatorios."
            );
        }

        if (medicamento.getNombre() == null ||
                medicamento.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre es obligatorio."
            );
        }

        if (medicamento.getPresentacion() == null ||
                medicamento.getPresentacion().isBlank()) {
            throw new IllegalArgumentException(
                "La presentación es obligatoria."
            );
        }
    }
}
