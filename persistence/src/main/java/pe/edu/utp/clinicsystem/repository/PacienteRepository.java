package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Paciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteRepository {

    // REGISTRAR
    public boolean guardar(Paciente paciente) throws SQLException {

        String sql = """
            INSERT INTO pacientes
            (dni, nombres, apellidos, fecha_nacimiento,
             telefono, correo, direccion)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getDni());
            ps.setString(2, paciente.getNombres());
            ps.setString(3, paciente.getApellidos());
            ps.setString(4, paciente.getFechaNacimiento());
            ps.setString(5, paciente.getTelefono());
            ps.setString(6, paciente.getCorreo());
            ps.setString(7, paciente.getDireccion());

            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR
    public List<Paciente> listarTodos() throws SQLException {

        List<Paciente> lista = new ArrayList<>();

        String sql = "SELECT * FROM pacientes ORDER BY id DESC";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Paciente p = new Paciente(
                    rs.getInt("id"),
                    rs.getString("dni"),
                    rs.getString("nombres"),
                    rs.getString("apellidos"),
                    rs.getString("fecha_nacimiento"),
                    rs.getString("telefono"),
                    rs.getString("correo"),
                    rs.getString("direccion")
                );

                lista.add(p);
            }
        }

        return lista;
    }

    // ACTUALIZAR
    public boolean actualizar(Paciente paciente) throws SQLException {

        String sql = """
            UPDATE pacientes SET
            dni = ?, nombres = ?, apellidos = ?,
            fecha_nacimiento = ?, telefono = ?,
            correo = ?, direccion = ?
            WHERE id = ?
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getDni());
            ps.setString(2, paciente.getNombres());
            ps.setString(3, paciente.getApellidos());
            ps.setString(4, paciente.getFechaNacimiento());
            ps.setString(5, paciente.getTelefono());
            ps.setString(6, paciente.getCorreo());
            ps.setString(7, paciente.getDireccion());
            ps.setInt(8, paciente.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ELIMINAR
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM pacientes WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // BUSCAR POR DNI
    public Paciente buscarPorDni(String dni) throws SQLException {

        String sql = "SELECT * FROM pacientes WHERE dni = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dni);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Paciente(
                        rs.getInt("id"),
                        rs.getString("dni"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getString("fecha_nacimiento"),
                        rs.getString("telefono"),
                        rs.getString("correo"),
                        rs.getString("direccion")
                    );
                }
            }
        }

        return null;
    }
    // BUSCAR POR ID
public Paciente buscarPorId(int id) throws SQLException {

    String sql = "SELECT * FROM pacientes WHERE id = ?";

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new Paciente(
                    rs.getInt("id"),
                    rs.getString("dni"),
                    rs.getString("nombres"),
                    rs.getString("apellidos"),
                    rs.getString("fecha_nacimiento"),
                    rs.getString("telefono"),
                    rs.getString("correo"),
                    rs.getString("direccion")
                );
            }
        }
    }

    return null;
}
}
