package pe.edu.utp.clinicsystem.repository;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Pago;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PagoRepository {

    public void guardar(Pago pago) {
        String sql = """
            INSERT INTO pagos
            (cita_id, monto, metodo_pago, estado, referencia)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pago.getCitaId());
            ps.setDouble(2, pago.getMonto());
            ps.setString(3, pago.getMetodoPago());
            ps.setString(4, pago.getEstado());
            ps.setString(5, pago.getReferencia());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el pago", e);
        }
    }

    public List<Pago> listarTodos() {
        List<Pago> pagos = new ArrayList<>();

        String sql = "SELECT * FROM pagos ORDER BY id DESC";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pagos.add(mapearPago(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los pagos", e);
        }

        return pagos;
    }

    public Pago buscarPorId(int id) {
        String sql = "SELECT * FROM pagos WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPago(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el pago", e);
        }

        return null;
    }

    public void actualizar(Pago pago) {
        String sql = """
            UPDATE pagos
            SET cita_id = ?, monto = ?, metodo_pago = ?,
                estado = ?, referencia = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pago.getCitaId());
            ps.setDouble(2, pago.getMonto());
            ps.setString(3, pago.getMetodoPago());
            ps.setString(4, pago.getEstado());
            ps.setString(5, pago.getReferencia());
            ps.setInt(6, pago.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el pago", e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM pagos WHERE id = ?";

        try (Connection conexion = ConexionDB.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el pago", e);
        }
    }

    private Pago mapearPago(ResultSet rs) throws SQLException {
        return new Pago(
            rs.getInt("id"),
            rs.getInt("cita_id"),
            rs.getDouble("monto"),
            rs.getString("metodo_pago"),
            rs.getString("estado"),
            rs.getString("referencia"),
            rs.getString("fecha_pago")
        );
    }
}
