package pe.edu.utp.clinicsystem.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.RegistroAdaptativo;

/** CRUD JDBC de la tabla {@code adaptive_log}. */
public class AdaptiveLogRepository {

    /**
     * Inserta un registro y devuelve su id generado.
     */
    public int guardar(RegistroAdaptativo r) throws SQLException {
        String sql = """
            INSERT INTO adaptive_log
            (fecha, strategy_id, clase, lenguaje, regla, motivo, carga,
             tasa_error, modo_precision, tiempo_ms, exito, fallback, mensaje)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection c = ConexionDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, r);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                return claves.next() ? claves.getInt(1) : -1;
            }
        }
    }

    /** @return los últimos {@code limite} registros, del más nuevo al más antiguo. */
    public List<RegistroAdaptativo> listarUltimos(int limite) throws SQLException {
        String sql = "SELECT * FROM adaptive_log ORDER BY id DESC LIMIT ?";
        List<RegistroAdaptativo> lista = new ArrayList<>();
        try (Connection c = ConexionDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public RegistroAdaptativo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM adaptive_log WHERE id = ?";
        try (Connection c = ConexionDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Actualiza el mensaje (nota) de un registro. */
    public boolean actualizarMensaje(int id, String mensaje) throws SQLException {
        String sql = "UPDATE adaptive_log SET mensaje = ? WHERE id = ?";
        try (Connection c = ConexionDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mensaje);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM adaptive_log WHERE id = ?";
        try (Connection c = ConexionDB.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void asignar(PreparedStatement ps, RegistroAdaptativo r) throws SQLException {
        ps.setString(1, r.getFecha());
        ps.setString(2, r.getStrategyId());
        ps.setString(3, r.getClase());
        ps.setString(4, r.getLenguaje());
        ps.setString(5, r.getRegla());
        ps.setString(6, r.getMotivo());
        ps.setInt(7, r.getCarga());
        ps.setDouble(8, r.getTasaError());
        ps.setInt(9, r.isModoPrecision() ? 1 : 0);
        ps.setDouble(10, r.getTiempoMs());
        ps.setInt(11, r.isExito() ? 1 : 0);
        ps.setInt(12, r.isFallback() ? 1 : 0);
        ps.setString(13, r.getMensaje());
    }

    private RegistroAdaptativo mapear(ResultSet rs) throws SQLException {
        return new RegistroAdaptativo(
                rs.getInt("id"), rs.getString("fecha"), rs.getString("strategy_id"),
                rs.getString("clase"), rs.getString("lenguaje"), rs.getString("regla"),
                rs.getString("motivo"), rs.getInt("carga"), rs.getDouble("tasa_error"),
                rs.getInt("modo_precision") == 1, rs.getDouble("tiempo_ms"),
                rs.getInt("exito") == 1, rs.getInt("fallback") == 1, rs.getString("mensaje"));
    }
}
