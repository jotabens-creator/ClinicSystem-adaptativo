package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Consulta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsultaRepository {

    // REGISTRAR CONSULTA
    public boolean guardar(Consulta consulta) throws SQLException {

        String sql = """
            INSERT INTO consultas
            (cita_id, motivo_consulta, sintomas,
             diagnostico, observaciones)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionDB.conectar()) {

            conexion.createStatement()
                    .execute("PRAGMA foreign_keys = ON");

            try (PreparedStatement ps =
                    conexion.prepareStatement(sql)) {

                ps.setInt(1, consulta.getCitaId());
                ps.setString(2, consulta.getMotivoConsulta());
                ps.setString(3, consulta.getSintomas());
                ps.setString(4, consulta.getDiagnostico());
                ps.setString(5, consulta.getObservaciones());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // LISTAR CONSULTAS
    public List<Consulta> listarTodos() throws SQLException {

        List<Consulta> lista = new ArrayList<>();

        String sql = """
            SELECT * FROM consultas
            ORDER BY fecha_consulta DESC
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Consulta consulta = new Consulta(
                    rs.getInt("id"),
                    rs.getInt("cita_id"),
                    rs.getString("motivo_consulta"),
                    rs.getString("sintomas"),
                    rs.getString("diagnostico"),
                    rs.getString("observaciones"),
                    rs.getString("fecha_consulta")
                );

                lista.add(consulta);
            }
        }

        return lista;
    }

    // BUSCAR CONSULTA POR ID
    public Consulta buscarPorId(int id) throws SQLException {

        String sql = """
            SELECT * FROM consultas
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Consulta(
                        rs.getInt("id"),
                        rs.getInt("cita_id"),
                        rs.getString("motivo_consulta"),
                        rs.getString("sintomas"),
                        rs.getString("diagnostico"),
                        rs.getString("observaciones"),
                        rs.getString("fecha_consulta")
                    );
                }
            }
        }

        return null;
    }

    // ACTUALIZAR CONSULTA
    public boolean actualizar(Consulta consulta) throws SQLException {

        String sql = """
            UPDATE consultas
            SET cita_id = ?,
                motivo_consulta = ?,
                sintomas = ?,
                diagnostico = ?,
                observaciones = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar()) {

            conexion.createStatement()
                    .execute("PRAGMA foreign_keys = ON");

            try (PreparedStatement ps =
                    conexion.prepareStatement(sql)) {

                ps.setInt(1, consulta.getCitaId());
                ps.setString(2, consulta.getMotivoConsulta());
                ps.setString(3, consulta.getSintomas());
                ps.setString(4, consulta.getDiagnostico());
                ps.setString(5, consulta.getObservaciones());
                ps.setInt(6, consulta.getId());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // ELIMINAR CONSULTA
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM consultas WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
