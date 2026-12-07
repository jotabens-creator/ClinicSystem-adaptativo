package pe.edu.utp.clinicsystem.adaptive;

/** Error al descubrir, validar o construir un plugin por Reflection. */
public class PluginLoadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PluginLoadException(String message) {
        super(message);
    }

    public PluginLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
