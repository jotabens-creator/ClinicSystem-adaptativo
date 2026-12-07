package pe.edu.utp.clinicsystem.plugin;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metadatos de un plugin. Se leen por Reflection para descubrir el plugin
 * (id, lenguaje de implementación y descripción) sin instanciarlo.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface StrategyPlugin {

    /** @return identificador del plugin; debe coincidir con {@link Strategy#id()}. */
    String id();

    /** @return lenguaje de implementación ("Java" o "Scala"). */
    String language() default "Java";

    /** @return descripción corta para el registro y la interfaz. */
    String description() default "";
}
