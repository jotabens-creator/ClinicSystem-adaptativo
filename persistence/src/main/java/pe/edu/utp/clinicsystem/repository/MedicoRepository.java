package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Medico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicoRepository {

    // REGISTRAR MEDICO
    public boolean guardar(Medico medico) throws SQLException {

        String sql = """
            INSERT INTO medicos
            (dni, nombres, apellidos, especialidad, telefono, correo)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, medico.getDni());
            sentencia.setString(2, medico.getNombres());
            sentencia.setString(3, medico.getApellidos());
            sentencia.setString(4, medico.getEspecialidad());
            sentencia.setString(5, medico.getTelefono());
            sentencia.setString(6, medico.getCorreo());

            return sentencia.executeUpdate() > 0;
        }
    }

    // LISTAR TODOS LOS MEDICOS
    public List<Medico> listarTodos() throws SQLException {

        List<Medico> medicos = new ArrayList<>();

        String sql = "SELECT * FROM medicos ORDER BY id DESC";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Medico medico = new Medico(
                    resultado.getInt("id"),
                    resultado.getString("dni"),
                    resultado.getString("nombres"),
                    resultado.getString("apellidos"),
                    resultado.getString("especialidad"),
                    resultado.getString("telefono"),
                    resultado.getString("correo")
                );

                medicos.add(medico);
            }
        }

        return medicos;
    }

    // ACTUALIZAR MEDICO
    public boolean actualizar(Medico medico) throws SQLException {

        String sql = """
            UPDATE medicos
            SET dni = ?, nombres = ?, apellidos = ?,
                especialidad = ?, telefono = ?, correo = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, medico.getDni());
            sentencia.setString(2, medico.getNombres());
            sentencia.setString(3, medico.getApellidos());
            sentencia.setString(4, medico.getEspecialidad());
            sentencia.setString(5, medico.getTelefono());
            sentencia.setString(6, medico.getCorreo());
            sentencia.setInt(7, medico.getId());

            return sentencia.executeUpdate() > 0;
        }
    }

    // ELIMINAR MEDICO
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM medicos WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, id);

            return sentencia.executeUpdate() > 0;
        }
    }

    // BUSCAR MEDICO POR DNI
    public Medico buscarPorDni(String dni) throws SQLException {

        String sql = "SELECT * FROM medicos WHERE dni = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, dni);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Medico(
                        resultado.getInt("id"),
                        resultado.getString("dni"),
                        resultado.getString("nombres"),
                        resultado.getString("apellidos"),
                        resultado.getString("especialidad"),
                        resultado.getString("telefono"),
                        resultado.getString("correo")
                    );
                }
            }
        }

        return null;
    }
    // BUSCAR MEDICO POR ID
public Medico buscarPorId(int id) throws SQLException {

    String sql = "SELECT * FROM medicos WHERE id = ?";

    try (Connection conexion = ConexionDB.conectar();
         PreparedStatement sentencia = conexion.prepareStatement(sql)) {

        sentencia.setInt(1, id);

        try (ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return new Medico(
                    resultado.getInt("id"),
                    resultado.getString("dni"),
                    resultado.getString("nombres"),
                    resultado.getString("apellidos"),
                    resultado.getString("especialidad"),
                    resultado.getString("telefono"),
                    resultado.getString("correo")
                );
            }
        }
    }

    return null;
}
}
