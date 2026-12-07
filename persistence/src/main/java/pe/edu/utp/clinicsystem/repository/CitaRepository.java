package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Cita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CitaRepository {

    // REGISTRAR CITA
    public void guardar(Cita cita) throws SQLException {

        String sql = """
            INSERT INTO citas
            (paciente_id, medico_id, fecha, hora, motivo, estado)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionDB.conectar()) {

            conexion.createStatement()
                    .execute("PRAGMA foreign_keys = ON");

            try (PreparedStatement ps =
                    conexion.prepareStatement(sql)) {

                ps.setInt(1, cita.getPacienteId());
                ps.setInt(2, cita.getMedicoId());
                ps.setString(3, cita.getFecha());
                ps.setString(4, cita.getHora());
                ps.setString(5, cita.getMotivo());
                ps.setString(6, cita.getEstado());

                ps.executeUpdate();
            }
        }
    }

    // LISTAR TODAS LAS CITAS
    public List<Cita> listarTodos() throws SQLException {

        List<Cita> lista = new ArrayList<>();

        String sql = """
            SELECT * FROM citas
            ORDER BY fecha, hora
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cita cita = new Cita(
                    rs.getInt("id"),
                    rs.getInt("paciente_id"),
                    rs.getInt("medico_id"),
                    rs.getString("fecha"),
                    rs.getString("hora"),
                    rs.getString("motivo"),
                    rs.getString("estado")
                );

                lista.add(cita);
            }
        }

        return lista;
    }

    // ACTUALIZAR CITA
    public boolean actualizar(Cita cita) throws SQLException {

        String sql = """
            UPDATE citas
            SET paciente_id = ?,
                medico_id = ?,
                fecha = ?,
                hora = ?,
                motivo = ?,
                estado = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar()) {

            conexion.createStatement()
                    .execute("PRAGMA foreign_keys = ON");

            try (PreparedStatement ps =
                    conexion.prepareStatement(sql)) {

                ps.setInt(1, cita.getPacienteId());
                ps.setInt(2, cita.getMedicoId());
                ps.setString(3, cita.getFecha());
                ps.setString(4, cita.getHora());
                ps.setString(5, cita.getMotivo());
                ps.setString(6, cita.getEstado());
                ps.setInt(7, cita.getId());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // ELIMINAR CITA
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM citas WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // BUSCAR CITA POR ID
    public Cita buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM citas WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Cita(
                        rs.getInt("id"),
                        rs.getInt("paciente_id"),
                        rs.getInt("medico_id"),
                        rs.getString("fecha"),
                        rs.getString("hora"),
                        rs.getString("motivo"),
                        rs.getString("estado")
                    );
                }
            }
        }

        return null;
    }
}
