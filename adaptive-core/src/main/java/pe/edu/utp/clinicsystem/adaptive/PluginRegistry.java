package pe.edu.utp.clinicsystem.adaptive;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro de plugins descubiertos. Intenta inspeccionar cada clase declarada
 * en la configuración; las que no cumplen el contrato quedan en
 * {@link #getRechazados()} con el motivo.
 */
public class PluginRegistry {

    private final Map<String, PluginDescriptor> porId = new LinkedHashMap<>();
    private final Map<String, String> rechazados = new LinkedHashMap<>();

    public PluginRegistry(PluginLoader loader, List<String> clases) {
        for (String clase : clases) {
            try {
                PluginDescriptor d = loader.inspeccionar(clase);
                if (porId.putIfAbsent(d.id(), d) != null) {
                    rechazados.put(clase, "id duplicado: " + d.id());
                }
            } catch (PluginLoadException e) {
                rechazados.put(clase, e.getMessage());
            }
        }
    }

    public List<PluginDescriptor> getDescubiertos() {
        return new ArrayList<>(porId.values());
    }

    public Map<String, String> getRechazados() {
        return Map.copyOf(rechazados);
    }
}
