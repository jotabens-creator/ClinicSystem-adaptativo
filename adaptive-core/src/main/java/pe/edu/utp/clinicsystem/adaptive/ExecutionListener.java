package pe.edu.utp.clinicsystem.adaptive;

/** Observador de ejecuciones (patrón Observer): registro, persistencia, UI. */
@FunctionalInterface
public interface ExecutionListener {

    void onExecution(ExecutionRecord record);
}
