package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Tratamiento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TratamientoRepository {

    // REGISTRAR TRATAMIENTO
    public boolean guardar(Tratamiento tratamiento)
            throws SQLException {

        String sql = """
            INSERT INTO tratamientos
            (consulta_id, medicamento_id, dosis,
             frecuencia, duracion, indicaciones)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = ConexionDB.conectar()) {

            con.createStatement().execute(
                "PRAGMA foreign_keys = ON"
            );

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, tratamiento.getConsultaId());
                ps.setInt(2, tratamiento.getMedicamentoId());
                ps.setString(3, tratamiento.getDosis());
                ps.setString(4, tratamiento.getFrecuencia());
                ps.setString(5, tratamiento.getDuracion());
                ps.setString(6, tratamiento.getIndicaciones());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // LISTAR TRATAMIENTOS
    public List<Tratamiento> listarTodos() throws SQLException {

        List<Tratamiento> lista = new ArrayList<>();

        String sql = """
            SELECT * FROM tratamientos
            ORDER BY fecha_registro DESC
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                lista.add(new Tratamiento(
                    rs.getInt("id"),
                    rs.getInt("consulta_id"),
                    rs.getInt("medicamento_id"),
                    rs.getString("dosis"),
                    rs.getString("frecuencia"),
                    rs.getString("duracion"),
                    rs.getString("indicaciones"),
                    rs.getString("fecha_registro")
                ));
            }
        }

        return lista;
    }

    // BUSCAR POR ID
    public Tratamiento buscarPorId(int id) throws SQLException {

        String sql = """
            SELECT * FROM tratamientos
            WHERE id = ?
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Tratamiento(
                        rs.getInt("id"),
                        rs.getInt("consulta_id"),
                        rs.getInt("medicamento_id"),
                        rs.getString("dosis"),
                        rs.getString("frecuencia"),
                        rs.getString("duracion"),
                        rs.getString("indicaciones"),
                        rs.getString("fecha_registro")
                    );
                }
            }
        }

        return null;
    }

    // ACTUALIZAR TRATAMIENTO
    public boolean actualizar(Tratamiento tratamiento)
            throws SQLException {

        String sql = """
            UPDATE tratamientos
            SET consulta_id = ?,
                medicamento_id = ?,
                dosis = ?,
                frecuencia = ?,
                duracion = ?,
                indicaciones = ?
            WHERE id = ?
        """;

        try (Connection con = ConexionDB.conectar()) {

            con.createStatement().execute(
                "PRAGMA foreign_keys = ON"
            );

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, tratamiento.getConsultaId());
                ps.setInt(2, tratamiento.getMedicamentoId());
                ps.setString(3, tratamiento.getDosis());
                ps.setString(4, tratamiento.getFrecuencia());
                ps.setString(5, tratamiento.getDuracion());
                ps.setString(6, tratamiento.getIndicaciones());
                ps.setInt(7, tratamiento.getId());

                return ps.executeUpdate() > 0;
            }
        }
    }

    // ELIMINAR TRATAMIENTO
    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM tratamientos WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
