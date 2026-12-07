package pe.edu.utp.clinicsystem.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Conexión JDBC y creación del esquema.
 * <p>
 * La URL y las credenciales NO están en el código: se leen (en este orden) de
 * la propiedad del sistema {@code clinic.db.url} / {@code clinic.db.user} /
 * {@code clinic.db.password}, de las variables de entorno {@code CLINIC_DB_URL},
 * {@code CLINIC_DB_USER}, {@code CLINIC_DB_PASSWORD}, o toma el valor por
 * defecto (archivo SQLite local {@code data/clinicsystem.db}, sin credenciales).
 * Ver {@code .env.example}.
 */
public class ConexionDB {

    private static final String URL_POR_DEFECTO = "jdbc:sqlite:data/clinicsystem.db";
    private static final String PREFIJO_SQLITE = "jdbc:sqlite:";
    private static final String RECURSO_ESQUEMA = "/db/schema.sql";

    private ConexionDB() {
    }

    private static String leer(String propiedad, String variable, String porDefecto) {
        String valor = System.getProperty(propiedad);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variable);
        }
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }

    /** @return URL JDBC vigente. */
    public static String url() {
        return leer("clinic.db.url", "CLINIC_DB_URL", URL_POR_DEFECTO);
    }

    /**
     * Abre una conexión con claves foráneas activas.
     *
     * @return conexión nueva; quien la recibe debe cerrarla
     * @throws SQLException si no se puede conectar
     */
    public static Connection conectar() throws SQLException {
        String user = leer("clinic.db.user", "CLINIC_DB_USER", null);
        String pass = leer("clinic.db.password", "CLINIC_DB_PASSWORD", null);

        Connection conexion = (user == null)
                ? DriverManager.getConnection(url())
                : DriverManager.getConnection(url(), user, pass);

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conexion.close();
            throw e;
        }
        return conexion;
    }

    /** Crea las tablas ejecutando {@code db/schema.sql}. */
    public static void inicializarBD() {
        try {
            crearCarpetaSqlite();
            try (Connection conexion = conectar();
                 Statement sentencia = conexion.createStatement()) {
                for (String sql : leerSentencias()) {
                    sentencia.execute(sql);
                }
            }
        } catch (IOException | SQLException e) {
            throw new RuntimeException("Error al inicializar la base de datos", e);
        }
    }

    private static void crearCarpetaSqlite() throws IOException {
        String url = url();
        if (url.startsWith(PREFIJO_SQLITE)) {
            Path archivo = Path.of(url.substring(PREFIJO_SQLITE.length()));
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
        }
    }

    private static String[] leerSentencias() throws IOException {
        try (InputStream in = ConexionDB.class.getResourceAsStream(RECURSO_ESQUEMA)) {
            if (in == null) {
                throw new IOException("No se encontró " + RECURSO_ESQUEMA + " en el classpath");
            }
            String texto = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder limpio = new StringBuilder();
            for (String linea : texto.split("\\R")) {
                if (!linea.strip().startsWith("--")) {
                    limpio.append(linea).append('\n');
                }
            }
            return java.util.Arrays.stream(limpio.toString().split(";"))
                    .map(String::strip)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        }
    }
}
