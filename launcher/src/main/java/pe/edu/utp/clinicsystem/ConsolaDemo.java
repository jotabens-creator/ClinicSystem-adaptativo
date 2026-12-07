package pe.edu.utp.clinicsystem;

import java.util.List;

import pe.edu.utp.clinicsystem.adaptive.AdaptiveOutcome;
import pe.edu.utp.clinicsystem.adaptive.ExecutionRecord;
import pe.edu.utp.clinicsystem.adaptive.PluginDescriptor;
import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.service.ColaAtencionService;
import pe.edu.utp.clinicsystem.service.EscenarioDemo;

/**
 * Demostración por consola de los tres escenarios: muestra entrada, métricas,
 * regla aplicada, clase cargada y resultado, sin abrir la interfaz gráfica.
 * <pre>
 * ./mvnw -pl launcher exec:java -Dexec.mainClass=pe.edu.utp.clinicsystem.ConsolaDemo
 * </pre>
 */
public final class ConsolaDemo {

    private ConsolaDemo() {
    }

    public static void main(String[] args) {
        ColaAtencionService servicio = new ColaAtencionService(
                ColaAtencionService.CONFIG_POR_DEFECTO, false);

        System.out.println("=== Plugins descubiertos por Reflection ===");
        for (PluginDescriptor d : servicio.getRegistro().getDescubiertos()) {
            System.out.printf("  %-8s %-6s %s%n    -> %s%n", d.id(), d.language(), d.className(), d.description());
        }
        servicio.getRegistro().getRechazados()
                .forEach((clase, motivo) -> System.out.println("  RECHAZADO " + clase + ": " + motivo));

        for (EscenarioDemo escenario : EscenarioDemo.values()) {
            System.out.println();
            System.out.println("=== " + escenario.getEtiqueta() + " ===");
            servicio.setModoPrecision(escenario.isModoPrecision());

            AdaptiveOutcome<List<TurnoPaciente>> salida = servicio.procesar(escenario.turnos());
            ExecutionRecord r = salida.record();

            System.out.printf("Métricas : carga=%d turnos, error=%.1f%%, modo precisión=%s%n",
                    r.loadSize(), r.errorRate() * 100, r.precisionMode());
            System.out.printf("Regla    : %s (%s)%n", r.ruleName(), r.reason());
            System.out.printf("Plugin   : %s [%s] -> %s%n", r.strategyId(), r.language(), r.className());
            System.out.printf("Resultado: %s en %.3f ms%s%n", salida.result().getMessage(),
                    r.elapsedMillis(), r.fallbackUsed() ? " (fallback)" : "");
            salida.result().getWarnings().forEach(a -> System.out.println("Aviso    : " + a));
            salida.result().getOutput().stream().limit(3)
                    .forEach(t -> System.out.println("  primeros : " + t));
        }
    }
}
