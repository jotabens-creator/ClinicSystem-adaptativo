package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Especialidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class EspecialidadRepository {

    // REGISTRAR ESPECIALIDAD
    public void guardar(Especialidad especialidad) throws SQLException {

        String sql = """
            INSERT INTO especialidades (nombre, descripcion)
            VALUES (?, ?)
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, especialidad.getNombre());
            sentencia.setString(2, especialidad.getDescripcion());

            sentencia.executeUpdate();
        }
    }

    // LISTAR ESPECIALIDADES
    public List<Especialidad> listarTodos() throws SQLException {

        List<Especialidad> lista = new ArrayList<>();

        String sql = """
            SELECT * FROM especialidades
            ORDER BY nombre ASC
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Especialidad especialidad = new Especialidad(
                    resultado.getInt("id"),
                    resultado.getString("nombre"),
                    resultado.getString("descripcion")
                );

                lista.add(especialidad);
            }
        }

        return lista;
    }

    // ACTUALIZAR ESPECIALIDAD
    public void actualizar(Especialidad especialidad) throws SQLException {

        String sql = """
            UPDATE especialidades
            SET nombre = ?, descripcion = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, especialidad.getNombre());
            sentencia.setString(2, especialidad.getDescripcion());
            sentencia.setInt(3, especialidad.getId());

            sentencia.executeUpdate();
        }
    }

    // ELIMINAR ESPECIALIDAD
    public void eliminar(int id) throws SQLException {

        String sql = """
            DELETE FROM especialidades
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            sentencia.executeUpdate();
        }
    }

    // BUSCAR POR ID
    public Especialidad buscarPorId(int id) throws SQLException {

        String sql = """
            SELECT * FROM especialidades
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Especialidad(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion")
                    );
                }
            }
        }

        return null;
    }

    // BUSCAR POR NOMBRE
    public Especialidad buscarPorNombre(String nombre) throws SQLException {

        String sql = """
            SELECT * FROM especialidades
            WHERE LOWER(nombre) = LOWER(?)
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombre.trim());

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Especialidad(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("descripcion")
                    );
                }
            }
        }

        return null;
    }
}
