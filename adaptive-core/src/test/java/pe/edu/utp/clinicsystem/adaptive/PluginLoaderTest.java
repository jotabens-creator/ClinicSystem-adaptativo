package pe.edu.utp.clinicsystem.adaptive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import pe.edu.utp.clinicsystem.plugin.Strategy;

class PluginLoaderTest {

    private final PluginLoader loader = new PluginLoader();
    private static final String BASE = "pe.edu.utp.clinicsystem.adaptive.FakePlugins$";

    @Test
    void construyePluginValidoPorNombreDeClase() {
        Strategy<String, String> p = loader.crear(BASE + "Eco");
        assertEquals("eco", p.id());
        assertEquals("eco:hola", p.execute("hola").getOutput());
    }

    @Test
    void descubreMetadatosSinInstanciar() {
        PluginDescriptor d = loader.inspeccionar(BASE + "Eco");
        assertEquals("eco", d.id());
        assertEquals("Java", d.language());
    }

    @Test
    void rechazaClaseQueNoCumpleElContrato() {
        PluginLoadException e = assertThrows(PluginLoadException.class,
                () -> loader.crear("java.lang.String"));
        assertTrue(e.getMessage().contains("Strategy"));
    }

    @Test
    void rechazaClaseInexistenteAbstractaYSinConstructorPublico() {
        assertThrows(PluginLoadException.class, () -> loader.crear("no.existe.Plugin"));
        assertThrows(PluginLoadException.class, () -> loader.crear(BASE + "Abstracto"));
        assertThrows(PluginLoadException.class, () -> loader.crear(BASE + "SinCtorPublico"));
        assertThrows(PluginLoadException.class, () -> loader.crear(""));
    }

    @Test
    void rechazaPluginSinAnotacionOConIdDistinto() {
        assertThrows(PluginLoadException.class, () -> loader.inspeccionar(BASE + "SinAnotacion"));
        assertThrows(PluginLoadException.class, () -> loader.crear(BASE + "IdDistinto"));
    }

    @Test
    void registroSeparaDescubiertosDeRechazados() {
        PluginRegistry registro = new PluginRegistry(loader,
                List.of(BASE + "Eco", "java.lang.String", BASE + "Eco"));
        assertEquals(1, registro.getDescubiertos().size());
        assertEquals(2, registro.getRechazados().size());
    }
}
