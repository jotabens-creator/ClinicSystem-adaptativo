package pe.edu.utp.clinicsystem.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import pe.edu.utp.clinicsystem.model.Consulta;
import pe.edu.utp.clinicsystem.model.Medicamento;
import pe.edu.utp.clinicsystem.model.Tratamiento;
import pe.edu.utp.clinicsystem.service.ConsultaService;
import pe.edu.utp.clinicsystem.service.MedicamentoService;
import pe.edu.utp.clinicsystem.service.TratamientoService;

public class TratamientosView extends BorderPane {

    private final TratamientoService service =
            new TratamientoService();

    private final ConsultaService consultaService =
            new ConsultaService();

    private final MedicamentoService medicamentoService =
            new MedicamentoService();

    private final ComboBox<Consulta> consulta =
            new ComboBox<>();

    private final ComboBox<Medicamento> medicamento =
            new ComboBox<>();

    private final TextField dosis = new TextField();
    private final TextField frecuencia = new TextField();
    private final TextField duracion = new TextField();

    private final TextArea indicaciones = new TextArea();

    private final TableView<Tratamiento> tabla =
            new TableView<>();

    public TratamientosView() {

        construirInterfaz();
        configurarTabla();
        cargarListas();
        cargarDatos();
    }

    // CONSTRUIR INTERFAZ
    private void construirInterfaz() {

        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Tratamientos médicos");

        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #17365D;"
        );

        Label subtitulo = new Label(
            "Registro y administración de tratamientos."
        );

        VBox encabezado = new VBox(7, titulo, subtitulo);

        setTop(encabezado);

        consulta.setPromptText("Seleccionar consulta");
        consulta.setMaxWidth(Double.MAX_VALUE);

        consulta.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Consulta item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Consulta #" + item.getId()
                            + " - " + item.getDiagnostico());
                }
            }
        });

        consulta.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Consulta item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Consulta #" + item.getId()
                            + " - " + item.getDiagnostico());
                }
            }
        });

        medicamento.setPromptText("Seleccionar medicamento");
        medicamento.setMaxWidth(Double.MAX_VALUE);

        dosis.setPromptText("Ejemplo: 1 tableta");
        frecuencia.setPromptText("Ejemplo: Cada 8 horas");
        duracion.setPromptText("Ejemplo: 5 días");

        indicaciones.setPromptText(
            "Indicaciones adicionales del tratamiento"
        );

        indicaciones.setWrapText(true);
        indicaciones.setPrefRowCount(2);

        Button registrar = boton("Registrar", "#198754");
        Button actualizar = boton("Actualizar", "#0D6EFD");
        Button eliminar = boton("Eliminar", "#DC3545");
        Button limpiar = boton("Limpiar", "#6C757D");

        registrar.setOnAction(e -> registrar());
        actualizar.setOnAction(e -> actualizar());
        eliminar.setOnAction(e -> eliminar());
        limpiar.setOnAction(e -> limpiar());

        HBox botones = new HBox(
            10, registrar, actualizar, eliminar, limpiar
        );

        VBox formulario = new VBox(
            10,
            new Label("Consulta médica:"),
            consulta,
            new Label("Medicamento:"),
            medicamento,
            new Label("Dosis:"),
            dosis,
            new Label("Frecuencia:"),
            frecuencia,
            new Label("Duración:"),
            duracion,
            new Label("Indicaciones:"),
            indicaciones,
            botones
        );

        formulario.setPadding(new Insets(20));

        formulario.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        VBox contenido = new VBox(20, formulario, tabla);

        contenido.setPadding(new Insets(20, 0, 0, 0));

        setCenter(contenido);
    }

    // CONFIGURAR TABLA
    private void configurarTabla() {

        TableColumn<Tratamiento, Number> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            d -> new javafx.beans.property.SimpleIntegerProperty(
                d.getValue().getId()
            )
        );

        TableColumn<Tratamiento, Number> colConsulta =
                new TableColumn<>("Consulta");

        colConsulta.setCellValueFactory(
            d -> new javafx.beans.property.SimpleIntegerProperty(
                d.getValue().getConsultaId()
            )
        );

        TableColumn<Tratamiento, Number> colMedicamento =
                new TableColumn<>("Medicamento ID");

        colMedicamento.setCellValueFactory(
            d -> new javafx.beans.property.SimpleIntegerProperty(
                d.getValue().getMedicamentoId()
            )
        );

        TableColumn<Tratamiento, String> colDosis =
                new TableColumn<>("Dosis");

        colDosis.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDosis()
            )
        );

        TableColumn<Tratamiento, String> colFrecuencia =
                new TableColumn<>("Frecuencia");

        colFrecuencia.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getFrecuencia()
            )
        );

        TableColumn<Tratamiento, String> colDuracion =
                new TableColumn<>("Duración");

        colDuracion.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDuracion()
            )
        );

        TableColumn<Tratamiento, String> colIndicaciones =
                new TableColumn<>("Indicaciones");

        colIndicaciones.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getIndicaciones()
            )
        );

        tabla.getColumns().addAll(
            colId,
            colConsulta,
            colMedicamento,
            colDosis,
            colFrecuencia,
            colDuracion,
            colIndicaciones
        );

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
            new Label("No hay tratamientos registrados.")
        );

        tabla.setOnMouseClicked(e -> {

            if (e.getClickCount() == 2) {
                seleccionar();
            }
        });
    }

    // CARGAR CONSULTAS Y MEDICAMENTOS
    private void cargarListas() {

        try {

            consulta.setItems(
                FXCollections.observableArrayList(
                    consultaService.listar()
                )
            );

            medicamento.setItems(
                FXCollections.observableArrayList(
                    medicamentoService.listar()
                )
            );

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    // CARGAR TRATAMIENTOS
    private void cargarDatos() {

        try {

            tabla.setItems(
                FXCollections.observableArrayList(
                    service.listar()
                )
            );

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    // REGISTRAR
    private void registrar() {

        try {

            Consulta consultaSeleccionada =
                    consulta.getValue();

            Medicamento medicamentoSeleccionado =
                    medicamento.getValue();

            if (consultaSeleccionada == null ||
                    medicamentoSeleccionado == null) {

                error("Selecciona una consulta y un medicamento.");
                return;
            }

            Tratamiento tratamiento = new Tratamiento(
                0,
                consultaSeleccionada.getId(),
                medicamentoSeleccionado.getId(),
                dosis.getText().trim(),
                frecuencia.getText().trim(),
                duracion.getText().trim(),
                indicaciones.getText().trim(),
                null
            );

            service.registrar(tratamiento);

            mensaje("Tratamiento registrado correctamente.");

            limpiar();
            cargarDatos();

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    // ACTUALIZAR
    private void actualizar() {

        Tratamiento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            error("Selecciona un tratamiento de la tabla.");
            return;
        }

        try {

            Consulta consultaSeleccionada =
                    consulta.getValue();

            Medicamento medicamentoSeleccionado =
                    medicamento.getValue();

            if (consultaSeleccionada == null ||
                    medicamentoSeleccionado == null) {

                error("Selecciona una consulta y un medicamento.");
                return;
            }

            seleccionado.setConsultaId(
                consultaSeleccionada.getId()
            );

            seleccionado.setMedicamentoId(
                medicamentoSeleccionado.getId()
            );

            seleccionado.setDosis(dosis.getText().trim());
            seleccionado.setFrecuencia(frecuencia.getText().trim());
            seleccionado.setDuracion(duracion.getText().trim());
            seleccionado.setIndicaciones(
                indicaciones.getText().trim()
            );

            service.actualizar(seleccionado);

            mensaje("Tratamiento actualizado correctamente.");

            limpiar();
            cargarDatos();

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    // ELIMINAR
    private void eliminar() {

        Tratamiento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            error("Selecciona un tratamiento.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Eliminar tratamiento");
        alerta.setHeaderText(null);
        alerta.setContentText(
            "¿Deseas eliminar este tratamiento?"
        );

        if (alerta.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                service.eliminar(seleccionado.getId());

                mensaje("Tratamiento eliminado correctamente.");

                limpiar();
                cargarDatos();

            } catch (Exception e) {
                error(e.getMessage());
            }
        }
    }

    // SELECCIONAR FILA
    private void seleccionar() {

        Tratamiento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        consulta.getItems().stream()
            .filter(c -> c.getId() == seleccionado.getConsultaId())
            .findFirst()
            .ifPresent(consulta::setValue);

        medicamento.getItems().stream()
            .filter(m -> m.getId() == seleccionado.getMedicamentoId())
            .findFirst()
            .ifPresent(medicamento::setValue);

        dosis.setText(seleccionado.getDosis());
        frecuencia.setText(seleccionado.getFrecuencia());
        duracion.setText(seleccionado.getDuracion());
        indicaciones.setText(seleccionado.getIndicaciones());
    }

    // LIMPIAR FORMULARIO
    private void limpiar() {

        consulta.setValue(null);
        medicamento.setValue(null);

        dosis.clear();
        frecuencia.clear();
        duracion.clear();
        indicaciones.clear();

        tabla.getSelectionModel().clearSelection();
    }

    // CREAR BOTONES
    private Button boton(String texto, String color) {

        Button b = new Button(texto);

        b.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9 16 9 16;"
        );

        return b;
    }

    // MENSAJE
    private void mensaje(String texto) {

        Alert a = new Alert(Alert.AlertType.INFORMATION);

        a.setTitle("ClinicSystem");
        a.setHeaderText(null);
        a.setContentText(texto);

        a.showAndWait();
    }

    // ERROR
    private void error(String texto) {

        Alert a = new Alert(Alert.AlertType.ERROR);

        a.setTitle("Error");
        a.setHeaderText("No se pudo completar la operación");
        a.setContentText(
            texto == null ? "Error desconocido." : texto
        );

        a.showAndWait();
    }
}
