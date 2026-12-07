package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Especialidad;
import pe.edu.utp.clinicsystem.repository.EspecialidadRepository;

import java.sql.SQLException;
import java.util.List;

public class EspecialidadService {

    private final EspecialidadRepository repositorio;

    public EspecialidadService() {
        this.repositorio = new EspecialidadRepository();
    }

    // REGISTRAR ESPECIALIDAD
    public void registrar(Especialidad especialidad) throws SQLException {

        validarEspecialidad(especialidad);

        Especialidad existente =
                repositorio.buscarPorNombre(especialidad.getNombre());

        if (existente != null) {
            throw new IllegalArgumentException(
                "Esta especialidad ya está registrada."
            );
        }

        repositorio.guardar(especialidad);
    }

    // LISTAR ESPECIALIDADES
    public List<Especialidad> listar() throws SQLException {
        return repositorio.listarTodos();
    }

    // ACTUALIZAR ESPECIALIDAD
    public void actualizar(Especialidad especialidad) throws SQLException {

        validarEspecialidad(especialidad);

        Especialidad existente =
                repositorio.buscarPorNombre(especialidad.getNombre());

        if (existente != null &&
                existente.getId() != especialidad.getId()) {

            throw new IllegalArgumentException(
                "Ya existe otra especialidad con ese nombre."
            );
        }

        repositorio.actualizar(especialidad);
    }

    // ELIMINAR ESPECIALIDAD
    public void eliminar(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID de la especialidad no es válido."
            );
        }

        repositorio.eliminar(id);
    }

    // BUSCAR POR ID
    public Especialidad buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "El ID debe ser válido."
            );
        }

        return repositorio.buscarPorId(id);
    }

    // VALIDAR DATOS
    private void validarEspecialidad(Especialidad especialidad) {

        if (especialidad == null) {
            throw new IllegalArgumentException(
                "Los datos de la especialidad son obligatorios."
            );
        }

        if (especialidad.getNombre() == null ||
                especialidad.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                "El nombre de la especialidad es obligatorio."
            );
        }

        especialidad.setNombre(
            especialidad.getNombre().trim()
        );

        if (especialidad.getDescripcion() != null) {
            especialidad.setDescripcion(
                especialidad.getDescripcion().trim()
            );
        }
    }
}
