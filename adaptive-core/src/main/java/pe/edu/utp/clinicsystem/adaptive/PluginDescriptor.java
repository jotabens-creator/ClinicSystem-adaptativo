package pe.edu.utp.clinicsystem.adaptive;

/**
 * Metadatos de un plugin descubierto por Reflection.
 *
 * @param className   nombre completo de la clase
 * @param id          id declarado en {@code @StrategyPlugin}
 * @param language    lenguaje de implementación
 * @param description descripción
 */
public record PluginDescriptor(String className, String id, String language, String description) {
}
