package pe.edu.utp.clinicsystem.adaptive;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Configuración JSON del sistema adaptativo: umbrales de las reglas, modo
 * precisión y nombres de clase de los plugins. Cambiar el JSON cambia el
 * comportamiento sin recompilar.
 */
public class AdaptiveConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private int umbralCarga = 50;
    private double umbralError = 0.05;
    private boolean modoPrecision = false;
    private String clasePorDefecto = "pe.edu.utp.clinicsystem.plugins.SafeStrategy";
    private String claseFallback = "pe.edu.utp.clinicsystem.plugins.SafeStrategy";
    private String claseRapida = "pe.edu.utp.clinicsystem.plugins.FastStrategy";
    private String claseSegura = "pe.edu.utp.clinicsystem.plugins.SafeStrategy";
    private String clasePrecisa = "pe.edu.utp.clinicsystem.plugins.PreciseStrategy";
    private List<String> plugins = new ArrayList<>(List.of(
            "pe.edu.utp.clinicsystem.plugins.FastStrategy",
            "pe.edu.utp.clinicsystem.plugins.SafeStrategy",
            "pe.edu.utp.clinicsystem.plugins.PreciseStrategy"));

    /** @return configuración con valores por defecto. */
    public static AdaptiveConfig porDefecto() {
        return new AdaptiveConfig();
    }

    /**
     * Lee la configuración desde un archivo JSON; si no existe usa los
     * valores por defecto.
     */
    public static AdaptiveConfig cargar(Path archivo) {
        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            AdaptiveConfig leida = GSON.fromJson(lector, AdaptiveConfig.class);
            return leida == null ? porDefecto() : leida.validada();
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Configuración inválida: " + archivo, e);
        }
    }

    /** Guarda la configuración en formato JSON. */
    public void guardar(Path archivo) throws IOException {
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (Writer escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            GSON.toJson(this, escritor);
        }
    }

    private AdaptiveConfig validada() {
        if (umbralCarga < 1) {
            throw new IllegalArgumentException("umbralCarga debe ser >= 1");
        }
        if (umbralError < 0 || umbralError > 1) {
            throw new IllegalArgumentException("umbralError debe estar entre 0 y 1");
        }
        if (plugins == null || plugins.isEmpty()) {
            throw new IllegalArgumentException("Debe declararse al menos un plugin");
        }
        return this;
    }

    public int getUmbralCarga() {
        return umbralCarga;
    }

    public void setUmbralCarga(int umbralCarga) {
        this.umbralCarga = umbralCarga;
    }

    public double getUmbralError() {
        return umbralError;
    }

    public void setUmbralError(double umbralError) {
        this.umbralError = umbralError;
    }

    public boolean isModoPrecision() {
        return modoPrecision;
    }

    public void setModoPrecision(boolean modoPrecision) {
        this.modoPrecision = modoPrecision;
    }

    public String getClasePorDefecto() {
        return clasePorDefecto;
    }

    public String getClaseFallback() {
        return claseFallback;
    }

    public String getClaseRapida() {
        return claseRapida;
    }

    public String getClaseSegura() {
        return claseSegura;
    }

    public String getClasePrecisa() {
        return clasePrecisa;
    }

    public List<String> getPlugins() {
        return List.copyOf(plugins);
    }
}
