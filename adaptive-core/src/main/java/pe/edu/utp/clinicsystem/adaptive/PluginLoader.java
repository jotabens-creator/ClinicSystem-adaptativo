package pe.edu.utp.clinicsystem.adaptive;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import pe.edu.utp.clinicsystem.plugin.Strategy;
import pe.edu.utp.clinicsystem.plugin.StrategyPlugin;

/**
 * Descubre, valida y construye plugins usando Java Reflection.
 * <ul>
 *   <li><b>Descubrir:</b> {@link Class#forName} y lectura de {@link StrategyPlugin}.</li>
 *   <li><b>Validar:</b> implementa {@link Strategy}, es pública, concreta y con
 *       constructor público sin parámetros.</li>
 *   <li><b>Construir:</b> {@code getDeclaredConstructor().newInstance()}.</li>
 * </ul>
 */
public class PluginLoader {

    private final ClassLoader classLoader;

    public PluginLoader() {
        this(resolverClassLoader());
    }

    public PluginLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    private static ClassLoader resolverClassLoader() {
        ClassLoader contexto = Thread.currentThread().getContextClassLoader();
        return contexto != null ? contexto : PluginLoader.class.getClassLoader();
    }

    /**
     * Inspecciona la clase sin instanciarla y valida el contrato.
     *
     * @throws PluginLoadException si la clase no existe o no cumple el contrato
     */
    public PluginDescriptor inspeccionar(String className) {
        Class<?> clase = cargarClase(className);
        validar(clase);

        StrategyPlugin meta = clase.getAnnotation(StrategyPlugin.class);
        if (meta == null) {
            throw new PluginLoadException(className + " no declara @StrategyPlugin");
        }
        return new PluginDescriptor(className, meta.id(), meta.language(), meta.description());
    }

    /**
     * Crea una instancia del plugin indicado por nombre de clase.
     *
     * @param className nombre completo de la clase
     * @param <I>       tipo de entrada del plugin
     * @param <O>       tipo de salida del plugin
     * @return instancia lista para ejecutar
     * @throws PluginLoadException si la clase no existe, no cumple el contrato
     *                             o no se puede construir
     */
    @SuppressWarnings("unchecked")
    public <I, O> Strategy<I, O> crear(String className) {
        Class<?> clase = cargarClase(className);
        validar(clase);
        try {
            Constructor<?> constructor = clase.getDeclaredConstructor();
            Object objeto = constructor.newInstance();
            Strategy<I, O> plugin = (Strategy<I, O>) objeto;

            StrategyPlugin meta = clase.getAnnotation(StrategyPlugin.class);
            if (meta != null && !meta.id().equals(plugin.id())) {
                throw new PluginLoadException("El id de @StrategyPlugin (" + meta.id()
                        + ") no coincide con id() (" + plugin.id() + ") en " + className);
            }
            return plugin;
        } catch (ReflectiveOperationException e) {
            throw new PluginLoadException("No se pudo construir " + className, e);
        }
    }

    private Class<?> cargarClase(String className) {
        if (className == null || className.isBlank()) {
            throw new PluginLoadException("Nombre de clase vacío");
        }
        try {
            return Class.forName(className, true, classLoader);
        } catch (ClassNotFoundException | LinkageError e) {
            throw new PluginLoadException("No se encontró la clase " + className, e);
        }
    }

    private void validar(Class<?> clase) {
        if (!Strategy.class.isAssignableFrom(clase)) {
            throw new PluginLoadException(clase.getName() + " no cumple el contrato Strategy");
        }
        int mods = clase.getModifiers();
        if (clase.isInterface() || Modifier.isAbstract(mods)) {
            throw new PluginLoadException(clase.getName() + " es abstracta; se necesita una clase concreta");
        }
        if (!Modifier.isPublic(mods)) {
            throw new PluginLoadException(clase.getName() + " debe ser pública");
        }
        try {
            Constructor<?> c = clase.getDeclaredConstructor();
            if (!Modifier.isPublic(c.getModifiers())) {
                throw new PluginLoadException(clase.getName() + " necesita constructor público sin parámetros");
            }
        } catch (NoSuchMethodException e) {
            throw new PluginLoadException(clase.getName() + " no tiene constructor sin parámetros", e);
        }
    }
}
