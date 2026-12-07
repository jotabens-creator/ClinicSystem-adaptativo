package pe.edu.utp.clinicsystem.service;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import pe.edu.utp.clinicsystem.adaptive.AdaptiveConfig;
import pe.edu.utp.clinicsystem.adaptive.AdaptiveEngine;
import pe.edu.utp.clinicsystem.adaptive.AdaptiveOutcome;
import pe.edu.utp.clinicsystem.adaptive.ExecutionRecord;
import pe.edu.utp.clinicsystem.adaptive.PluginLoader;
import pe.edu.utp.clinicsystem.adaptive.PluginRegistry;
import pe.edu.utp.clinicsystem.adaptive.StrategySelector;
import pe.edu.utp.clinicsystem.adaptive.TurnoMonitor;
import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.model.Paciente;
import pe.edu.utp.clinicsystem.model.RegistroAdaptativo;
import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.repository.AdaptiveLogRepository;
import pe.edu.utp.clinicsystem.repository.CitaRepository;
import pe.edu.utp.clinicsystem.repository.PacienteRepository;

/**
 * Servicio de la cola de atención adaptable. Arma el motor
 * (monitor + selector + Reflection) y conecta el registro con JDBC.
 * Es el único lugar que conoce a la vez el motor y la persistencia.
 */
public class ColaAtencionService {

    /** Ruta por defecto del JSON de configuración. */
    public static final Path CONFIG_POR_DEFECTO = Path.of("config", "adaptive-config.json");

    private final AdaptiveConfig config;
    private final PluginRegistry registro;
    private final AdaptiveEngine<List<TurnoPaciente>, List<TurnoPaciente>> motor;
    private final AdaptiveLogRepository logRepository = new AdaptiveLogRepository();
    private volatile boolean modoPrecision;

    /**
     * @param archivoConfig JSON de configuración (si no existe se usan valores por defecto)
     * @param persistir     si es {@code true} cada ejecución se guarda en {@code adaptive_log}
     */
    public ColaAtencionService(Path archivoConfig, boolean persistir) {
        this.config = AdaptiveConfig.cargar(archivoConfig);
        this.modoPrecision = config.isModoPrecision();

        PluginLoader loader = new PluginLoader();
        this.registro = new PluginRegistry(loader, config.getPlugins());
        this.motor = new AdaptiveEngine<>(
                new TurnoMonitor(() -> modoPrecision),
                StrategySelector.desde(config),
                loader,
                config.getClaseFallback());

        if (persistir) {
            motor.addListener(this::guardarRegistro);
        }
    }

    public void setModoPrecision(boolean activo) {
        this.modoPrecision = activo;
    }

    public boolean isModoPrecision() {
        return modoPrecision;
    }

    public AdaptiveConfig getConfig() {
        return config;
    }

    public PluginRegistry getRegistro() {
        return registro;
    }

    /**
     * Ordena la cola con el plugin que el sistema considere más conveniente.
     */
    public AdaptiveOutcome<List<TurnoPaciente>> procesar(List<TurnoPaciente> turnos) {
        return motor.process(turnos);
    }

    /**
     * Arma la cola con las citas reales (Pendiente o Confirmada) y sus pacientes.
     */
    public List<TurnoPaciente> turnosReales() throws SQLException {
        Map<Integer, Paciente> pacientes = new PacienteRepository().listarTodos().stream()
                .collect(Collectors.toMap(Paciente::getId, Function.identity()));

        return new CitaRepository().listarTodos().stream()
                .filter(c -> "Pendiente".equals(c.getEstado()) || "Confirmada".equals(c.getEstado()))
                .map((Cita c) -> TurnoPaciente.desde(c, pacientes.get(c.getPacienteId())))
                .toList();
    }

    /** @return los últimos registros guardados en la base de datos. */
    public List<RegistroAdaptativo> historial(int limite) throws SQLException {
        return logRepository.listarUltimos(limite);
    }

    private void guardarRegistro(ExecutionRecord r) {
        try {
            logRepository.guardar(new RegistroAdaptativo(0, r.timestamp().toString(),
                    r.strategyId(), r.className(), r.language(), r.ruleName(), r.reason(),
                    r.loadSize(), r.errorRate(), r.precisionMode(), r.elapsedMillis(),
                    r.success(), r.fallbackUsed(), r.message()));
        } catch (SQLException e) {
            System.err.println("No se pudo guardar el registro adaptativo: " + e.getMessage());
        }
    }
}
