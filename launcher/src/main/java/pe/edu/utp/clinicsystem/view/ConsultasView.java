package pe.edu.utp.clinicsystem.view;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import pe.edu.utp.clinicsystem.model.Consulta;
import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.service.ConsultaService;
import pe.edu.utp.clinicsystem.service.CitaService;

import java.sql.SQLException;

public class ConsultasView extends BorderPane {

    private final ConsultaService consultaService =
            new ConsultaService();

    private final CitaService citaService =
            new CitaService();

    private final ComboBox<Cita> comboCita = new ComboBox<>();

    private final TextField motivo = new TextField();

    private final TextArea sintomas = new TextArea();

    private final TextArea diagnostico = new TextArea();

    private final TextArea observaciones = new TextArea();

    private final TableView<Consulta> tabla = new TableView<>();

    private final String AZUL = "#17365D";

    public ConsultasView() {
        construirInterfaz();
        configurarTabla();
        cargarCitas();
        cargarConsultas();
    }

    // CONSTRUIR INTERFAZ
    private void construirInterfaz() {

        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Consultas e historias clínicas");

        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label descripcion = new Label(
            "Registra y administra las consultas médicas."
        );

        descripcion.setStyle("-fx-text-fill: #718096;");

        VBox encabezado = new VBox(7, titulo, descripcion);

        setTop(encabezado);

        VBox contenido = new VBox(
            20,
            crearFormulario(),
            crearTabla()
        );

        contenido.setPadding(new Insets(20, 0, 0, 0));

        setCenter(contenido);
    }

    // FORMULARIO
    private VBox crearFormulario() {

        Label titulo = new Label("Datos de la consulta");

        titulo.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        comboCita.setPromptText("Seleccionar cita");
        comboCita.setMaxWidth(Double.MAX_VALUE);

        comboCita.setConverter(new StringConverter<>() {

            @Override
            public String toString(Cita cita) {

                if (cita == null) {
                    return "";
                }

                return "Cita #" + cita.getId()
                    + " | " + cita.getFecha()
                    + " | " + cita.getHora()
                    + " | " + cita.getMotivo();
            }

            @Override
            public Cita fromString(String texto) {
                return null;
            }
        });

        motivo.setPromptText("Motivo de la consulta");

        sintomas.setPromptText("Describe los síntomas...");
        sintomas.setPrefRowCount(2);
        sintomas.setWrapText(true);

        diagnostico.setPromptText("Escribe el diagnóstico...");
        diagnostico.setPrefRowCount(2);
        diagnostico.setWrapText(true);

        observaciones.setPromptText("Observaciones adicionales...");
        observaciones.setPrefRowCount(2);
        observaciones.setWrapText(true);

        GridPane formulario = new GridPane();

        formulario.setHgap(15);
        formulario.setVgap(12);

        agregarCampo(formulario, "Cita:", comboCita, 0, 0);
        agregarCampo(formulario, "Motivo:", motivo, 1, 0);
        agregarCampo(formulario, "Síntomas:", sintomas, 0, 1);
        agregarCampo(formulario, "Diagnóstico:", diagnostico, 1, 1);
        agregarCampo(formulario, "Observaciones:", observaciones, 0, 2);

        Button registrar = crearBoton("Registrar", "#198754");
        Button actualizar = crearBoton("Actualizar", "#0D6EFD");
        Button eliminar = crearBoton("Eliminar", "#DC3545");
        Button limpiar = crearBoton("Limpiar", "#6C757D");

        registrar.setOnAction(e -> registrarConsulta());
        actualizar.setOnAction(e -> actualizarConsulta());
        eliminar.setOnAction(e -> eliminarConsulta());
        limpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10, registrar, actualizar, eliminar, limpiar
        );

        VBox contenedor = new VBox(
            15, titulo, formulario, botones
        );

        contenedor.setPadding(new Insets(20));

        contenedor.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        return contenedor;
    }

    // AGREGAR CAMPO AL FORMULARIO
    private void agregarCampo(
            GridPane grid,
            String texto,
            javafx.scene.Node campo,
            int columna,
            int fila) {

        Label etiqueta = new Label(texto);

        etiqueta.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #334155;"
        );

        VBox caja = new VBox(5, etiqueta, campo);

        grid.add(caja, columna, fila);

        GridPane.setHgrow(caja, Priority.ALWAYS);

        if (campo instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
    }

    // TABLA
    private VBox crearTabla() {

        Label titulo = new Label("Historial de consultas");

        titulo.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
            new Label("No hay consultas registradas.")
        );

        tabla.setOnMouseClicked(e -> {

            if (e.getClickCount() == 2) {
                seleccionarConsulta();
            }
        });

        VBox contenedor = new VBox(12, titulo, tabla);

        contenedor.setPadding(new Insets(20));

        contenedor.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        return contenedor;
    }

    // CONFIGURAR COLUMNAS
    private void configurarTabla() {

        TableColumn<Consulta, Number> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            data -> new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getId()
            )
        );

        TableColumn<Consulta, String> colCita =
                new TableColumn<>("Cita");

        colCita.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                String.valueOf(data.getValue().getCitaId())
            )
        );

        TableColumn<Consulta, String> colMotivo =
                new TableColumn<>("Motivo");

        colMotivo.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                data.getValue().getMotivoConsulta()
            )
        );

        TableColumn<Consulta, String> colDiagnostico =
                new TableColumn<>("Diagnóstico");

        colDiagnostico.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                data.getValue().getDiagnostico()
            )
        );

        TableColumn<Consulta, String> colFecha =
                new TableColumn<>("Fecha");

        colFecha.setCellValueFactory(
            data -> new ReadOnlyStringWrapper(
                data.getValue().getFechaConsulta()
            )
        );

        tabla.getColumns().addAll(
            colId,
            colCita,
            colMotivo,
            colDiagnostico,
            colFecha
        );
    }

    // CARGAR CITAS
    private void cargarCitas() {

        try {

            comboCita.setItems(
                FXCollections.observableArrayList(
                    citaService.listar()
                )
            );

        } catch (SQLException e) {

            mostrarError(
                "Error al cargar las citas: " + e.getMessage()
            );
        }
    }

    // CARGAR CONSULTAS
    private void cargarConsultas() {

        try {

            tabla.setItems(
                FXCollections.observableArrayList(
                    consultaService.listar()
                )
            );

        } catch (SQLException e) {

            mostrarError(
                "Error al cargar las consultas: " + e.getMessage()
            );
        }
    }

    // REGISTRAR
    private void registrarConsulta() {

        try {

            Cita cita = comboCita.getValue();

            if (cita == null) {
                mostrarError("Selecciona una cita.");
                return;
            }

            Consulta consulta = new Consulta(
                0,
                cita.getId(),
                motivo.getText().trim(),
                sintomas.getText().trim(),
                diagnostico.getText().trim(),
                observaciones.getText().trim(),
                null
            );

            consultaService.registrar(consulta);

            mostrarMensaje("Consulta registrada correctamente.");

            limpiarFormulario();
            cargarConsultas();

        } catch (Exception e) {

            mostrarError(e.getMessage());
        }
    }

    // ACTUALIZAR
    private void actualizarConsulta() {

        Consulta seleccionada = tabla.getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una consulta de la tabla.");
            return;
        }

        try {

            Cita cita = comboCita.getValue();

            if (cita == null) {
                mostrarError("Selecciona una cita.");
                return;
            }

            seleccionada.setCitaId(cita.getId());
            seleccionada.setMotivoConsulta(motivo.getText().trim());
            seleccionada.setSintomas(sintomas.getText().trim());
            seleccionada.setDiagnostico(diagnostico.getText().trim());
            seleccionada.setObservaciones(
                observaciones.getText().trim()
            );

            consultaService.actualizar(seleccionada);

            mostrarMensaje("Consulta actualizada correctamente.");

            limpiarFormulario();
            cargarConsultas();

        } catch (Exception e) {

            mostrarError(e.getMessage());
        }
    }

    // ELIMINAR
    private void eliminarConsulta() {

        Consulta seleccionada = tabla.getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una consulta de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar consulta");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
            "¿Estás seguro de eliminar esta consulta?"
        );

        if (confirmacion.showAndWait().orElse(
                ButtonType.CANCEL) == ButtonType.OK) {

            try {

                consultaService.eliminar(seleccionada.getId());

                mostrarMensaje("Consulta eliminada correctamente.");

                limpiarFormulario();
                cargarConsultas();

            } catch (Exception e) {

                mostrarError(e.getMessage());
            }
        }
    }

    // SELECCIONAR CONSULTA
    private void seleccionarConsulta() {

        Consulta consulta = tabla.getSelectionModel()
                .getSelectedItem();

        if (consulta == null) {
            return;
        }

        for (Cita cita : comboCita.getItems()) {

            if (cita.getId() == consulta.getCitaId()) {
                comboCita.setValue(cita);
                break;
            }
        }

        motivo.setText(consulta.getMotivoConsulta());
        sintomas.setText(consulta.getSintomas());
        diagnostico.setText(consulta.getDiagnostico());
        observaciones.setText(consulta.getObservaciones());
    }

    // LIMPIAR FORMULARIO
    private void limpiarFormulario() {

        comboCita.setValue(null);
        motivo.clear();
        sintomas.clear();
        diagnostico.clear();
        observaciones.clear();

        tabla.getSelectionModel().clearSelection();
    }

    // CREAR BOTONES
    private Button crearBoton(String texto, String color) {

        Button boton = new Button(texto);

        boton.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9 18 9 18;" +
            "-fx-cursor: hand;"
        );

        return boton;
    }

    // MOSTRAR MENSAJE
    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("ClinicSystem");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    // MOSTRAR ERROR
    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Error");
        alerta.setHeaderText("No se pudo completar la operación");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
