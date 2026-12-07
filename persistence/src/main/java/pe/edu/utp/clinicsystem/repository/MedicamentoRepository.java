package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Medicamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentoRepository {

    public boolean guardar(Medicamento medicamento) throws SQLException {

        String sql = """
            INSERT INTO medicamentos
            (nombre, presentacion, descripcion)
            VALUES (?, ?, ?)
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicamento.getNombre());
            ps.setString(2, medicamento.getPresentacion());
            ps.setString(3, medicamento.getDescripcion());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Medicamento> listarTodos() throws SQLException {

        List<Medicamento> lista = new ArrayList<>();

        String sql = "SELECT * FROM medicamentos ORDER BY nombre";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                lista.add(new Medicamento(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("presentacion"),
                    rs.getString("descripcion"),
                    rs.getString("fecha_registro")
                ));
            }
        }

        return lista;
    }

    public Medicamento buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM medicamentos WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Medicamento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("presentacion"),
                        rs.getString("descripcion"),
                        rs.getString("fecha_registro")
                    );
                }
            }
        }

        return null;
    }

    public boolean actualizar(Medicamento medicamento) throws SQLException {

        String sql = """
            UPDATE medicamentos
            SET nombre = ?, presentacion = ?, descripcion = ?
            WHERE id = ?
        """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicamento.getNombre());
            ps.setString(2, medicamento.getPresentacion());
            ps.setString(3, medicamento.getDescripcion());
            ps.setInt(4, medicamento.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {

        String sql = "DELETE FROM medicamentos WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}
