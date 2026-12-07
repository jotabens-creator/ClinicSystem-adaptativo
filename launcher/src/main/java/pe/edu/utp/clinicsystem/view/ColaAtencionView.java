package pe.edu.utp.clinicsystem.view;

import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import pe.edu.utp.clinicsystem.adaptive.AdaptiveOutcome;
import pe.edu.utp.clinicsystem.adaptive.ExecutionRecord;
import pe.edu.utp.clinicsystem.adaptive.PluginDescriptor;
import pe.edu.utp.clinicsystem.model.RegistroAdaptativo;
import pe.edu.utp.clinicsystem.model.TurnoPaciente;
import pe.edu.utp.clinicsystem.service.ColaAtencionService;
import pe.edu.utp.clinicsystem.service.EscenarioDemo;

/**
 * Cola de atención adaptable: ordena los turnos con el plugin (Java o Scala)
 * que el sistema elige según la carga, los datos inválidos y el modo precisión.
 */
public class ColaAtencionView extends BorderPane {

    private static final String DATOS_REALES = "Datos reales de la clínica";

    private final ColaAtencionService servicio =
            new ColaAtencionService(ColaAtencionService.CONFIG_POR_DEFECTO, true);

    private final ComboBox<Object> cbOrigen = new ComboBox<>();
    private final CheckBox chkPrecision = new CheckBox("Modo precisión");
    private final Label lblDecision = new Label("Ejecuta una cola para ver qué plugin se elige.");
    private final Label lblDetalle = new Label();

    private final TableView<TurnoPaciente> tablaCola = new TableView<>();
    private final ObservableList<TurnoPaciente> cola = FXCollections.observableArrayList();

    private final TableView<RegistroAdaptativo> tablaHistorial = new TableView<>();
    private final ObservableList<RegistroAdaptativo> historial = FXCollections.observableArrayList();

    public ColaAtencionView() {
        construirInterfaz();
        configurarTablaCola();
        configurarTablaHistorial();
        cargarHistorial();
    }

    private void construirInterfaz() {
        setPadding(new Insets(20));

        Label titulo = new Label("COLA DE ATENCIÓN ADAPTABLE");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        StringBuilder plugins = new StringBuilder("Plugins descubiertos: ");
        for (PluginDescriptor d : servicio.getRegistro().getDescubiertos()) {
            plugins.append(d.id()).append(" (").append(d.language()).append(")  ");
        }
        Label lblPlugins = new Label(plugins.toString());
        lblPlugins.setStyle("-fx-text-fill: #526579;");

        cbOrigen.getItems().add(DATOS_REALES);
        cbOrigen.getItems().addAll((Object[]) EscenarioDemo.values());
        cbOrigen.setValue(DATOS_REALES);
        cbOrigen.setPrefWidth(430);
        cbOrigen.setOnAction(e -> {
            if (cbOrigen.getValue() instanceof EscenarioDemo escenario) {
                chkPrecision.setSelected(escenario.isModoPrecision());
            }
        });

        chkPrecision.setSelected(servicio.isModoPrecision());

        Button btnEjecutar = new Button("Ordenar cola");
        btnEjecutar.setOnAction(e -> ejecutar());

        HBox controles = new HBox(12, new Label("Origen:"), cbOrigen, chkPrecision, btnEjecutar);
        controles.setPadding(new Insets(10, 0, 10, 0));

        lblDecision.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #17365D;");
        lblDecision.setWrapText(true);
        lblDetalle.setWrapText(true);
        lblDetalle.setStyle("-fx-text-fill: #526579;");

        VBox decision = new VBox(6, lblDecision, lblDetalle);
        decision.setPadding(new Insets(10));
        decision.setStyle("-fx-background-color: white; -fx-border-color: #D5DEE8;");

        VBox superior = new VBox(10, titulo, lblPlugins, controles, decision);
        setTop(superior);

        Label lblHistorial = new Label("Historial adaptativo (adaptive_log)");
        lblHistorial.setStyle("-fx-font-weight: bold;");
        tablaHistorial.setPrefHeight(190);

        VBox centro = new VBox(10, tablaCola, lblHistorial, tablaHistorial);
        centro.setPadding(new Insets(10, 0, 0, 0));
        VBox.setVgrow(tablaCola, javafx.scene.layout.Priority.ALWAYS);
        setCenter(centro);
    }

    private void configurarTablaCola() {
        tablaCola.getColumns().add(columnaCola("#", "citaId"));
        tablaCola.getColumns().add(columnaCola("Paciente", "paciente"));
        tablaCola.getColumns().add(columnaCola("Edad", "edad"));
        tablaCola.getColumns().add(columnaCola("Fecha", "fecha"));
        tablaCola.getColumns().add(columnaCola("Hora", "hora"));
        tablaCola.getColumns().add(columnaCola("Motivo", "motivo"));
        tablaCola.getColumns().add(columnaCola("Estado", "estado"));
        tablaCola.setItems(cola);
    }

    private <T> TableColumn<TurnoPaciente, T> columnaCola(String titulo, String propiedad) {
        TableColumn<TurnoPaciente, T> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        return columna;
    }

    private void configurarTablaHistorial() {
        tablaHistorial.getColumns().add(columnaHistorial("Fecha", "fecha"));
        tablaHistorial.getColumns().add(columnaHistorial("Plugin", "strategyId"));
        tablaHistorial.getColumns().add(columnaHistorial("Lenguaje", "lenguaje"));
        tablaHistorial.getColumns().add(columnaHistorial("Regla", "regla"));
        tablaHistorial.getColumns().add(columnaHistorial("Motivo", "motivo"));
        tablaHistorial.getColumns().add(columnaHistorial("Carga", "carga"));
        tablaHistorial.getColumns().add(columnaHistorial("ms", "tiempoMs"));
        tablaHistorial.getColumns().add(columnaHistorial("Fallback", "fallback"));
        tablaHistorial.setItems(historial);
    }

    private <T> TableColumn<RegistroAdaptativo, T> columnaHistorial(String titulo, String propiedad) {
        TableColumn<RegistroAdaptativo, T> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(new PropertyValueFactory<>(propiedad));
        return columna;
    }

    private void ejecutar() {
        try {
            servicio.setModoPrecision(chkPrecision.isSelected());

            List<TurnoPaciente> entrada = cbOrigen.getValue() instanceof EscenarioDemo escenario
                    ? escenario.turnos()
                    : servicio.turnosReales();

            AdaptiveOutcome<List<TurnoPaciente>> salida = servicio.procesar(entrada);
            ExecutionRecord r = salida.record();

            cola.setAll(salida.result().isSuccess() ? salida.result().getOutput() : List.of());

            lblDecision.setText("Plugin elegido: " + r.strategyId() + " (" + r.language() + ")"
                    + (r.fallbackUsed() ? "  [FALLBACK]" : ""));
            lblDetalle.setText("Regla: " + r.ruleName() + " - " + r.reason()
                    + "\nMétricas: carga=" + r.loadSize()
                    + ", error=" + String.format("%.1f%%", r.errorRate() * 100)
                    + ", precisión=" + r.precisionMode()
                    + "\nResultado: " + salida.result().getMessage()
                    + String.format(" en %.3f ms", r.elapsedMillis())
                    + (salida.result().getWarnings().isEmpty() ? ""
                        : "\nAvisos: " + String.join(" | ", salida.result().getWarnings())));

            cargarHistorial();
        } catch (SQLException | RuntimeException ex) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, ex.getMessage());
            alerta.setHeaderText("No se pudo ordenar la cola");
            alerta.showAndWait();
        }
    }

    private void cargarHistorial() {
        try {
            historial.setAll(servicio.historial(20));
        } catch (SQLException e) {
            lblDetalle.setText("No se pudo leer el historial: " + e.getMessage());
        }
    }
}
