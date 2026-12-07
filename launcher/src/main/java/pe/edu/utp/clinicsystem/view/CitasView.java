package pe.edu.utp.clinicsystem.view;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.model.Paciente;
import pe.edu.utp.clinicsystem.model.Medico;
import pe.edu.utp.clinicsystem.service.CitaService;
import pe.edu.utp.clinicsystem.service.PacienteService;
import pe.edu.utp.clinicsystem.service.MedicoService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CitasView extends BorderPane {

    private final CitaService citaService = new CitaService();
    private final PacienteService pacienteService = new PacienteService();
    private final MedicoService medicoService = new MedicoService();

    private final ComboBox<Paciente> comboPaciente = new ComboBox<>();
    private final ComboBox<Medico> comboMedico = new ComboBox<>();
    private final DatePicker fecha = new DatePicker();
    private final TextField hora = new TextField();
    private final TextArea motivo = new TextArea();
    private final ComboBox<String> estado = new ComboBox<>();

    private final TableView<Cita> tabla = new TableView<>();

    private final Map<Integer, String> nombresPacientes = new HashMap<>();
    private final Map<Integer, String> nombresMedicos = new HashMap<>();

    private final String AZUL = "#17365D";

    public CitasView() {
        construirInterfaz();
        configurarTabla();
        cargarDatos();
    }

    private void construirInterfaz() {

        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Gestión de citas");
        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label descripcion = new Label(
            "Registra y administra las citas médicas."
        );

        descripcion.setStyle("-fx-text-fill: #718096;");

        VBox encabezado = new VBox(7, titulo, descripcion);

        setTop(encabezado);

        configurarFormulario();

        VBox contenido = new VBox(
            20,
            crearFormulario(),
            crearTabla()
        );

        contenido.setPadding(new Insets(20, 0, 0, 0));

        setCenter(contenido);
    }

    private void configurarFormulario() {

        comboPaciente.setPromptText("Seleccionar paciente");
        comboMedico.setPromptText("Seleccionar médico");

        comboPaciente.setMaxWidth(Double.MAX_VALUE);
        comboMedico.setMaxWidth(Double.MAX_VALUE);

        comboPaciente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Paciente p) {
                if (p == null) return "";
                return p.getDni() + " - "
                    + p.getNombres() + " " + p.getApellidos();
            }

            @Override
            public Paciente fromString(String texto) {
                return null;
            }
        });

        comboMedico.setConverter(new StringConverter<>() {
            @Override
            public String toString(Medico m) {
                if (m == null) return "";
                return m.getNombres() + " " + m.getApellidos()
                    + " - " + m.getEspecialidad();
            }

            @Override
            public Medico fromString(String texto) {
                return null;
            }
        });

        fecha.setValue(LocalDate.now());
        fecha.setMaxWidth(Double.MAX_VALUE);

        hora.setPromptText("Ejemplo: 09:30");

        motivo.setPromptText("Escribe el motivo de la cita...");
        motivo.setPrefRowCount(2);
        motivo.setWrapText(true);

        estado.setItems(FXCollections.observableArrayList(
            "Pendiente",
            "Confirmada",
            "Cancelada"
        ));

        estado.setValue("Pendiente");
        estado.setMaxWidth(Double.MAX_VALUE);
    }

    private VBox crearFormulario() {

        Label titulo = new Label("Datos de la cita");
        titulo.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);

        agregarCampo(formulario, "Paciente:", comboPaciente, 0, 0);
        agregarCampo(formulario, "Médico:", comboMedico, 1, 0);
        agregarCampo(formulario, "Fecha:", fecha, 0, 1);
        agregarCampo(formulario, "Hora:", hora, 1, 1);
        agregarCampo(formulario, "Estado:", estado, 0, 2);
        agregarCampo(formulario, "Motivo:", motivo, 1, 2);

        Button registrar = crearBoton("Registrar", "#198754");
        Button actualizar = crearBoton("Actualizar", "#2563EB");
        Button eliminar = crearBoton("Eliminar", "#DC3545");
        Button limpiar = crearBoton("Limpiar", "#64748B");

        registrar.setOnAction(e -> registrarCita());
        actualizar.setOnAction(e -> actualizarCita());
        eliminar.setOnAction(e -> eliminarCita());
        limpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10, registrar, actualizar, eliminar, limpiar
        );

        botones.setAlignment(Pos.CENTER_LEFT);

        VBox panel = new VBox(
            15, titulo, formulario, botones
        );

        panel.setPadding(new Insets(20));
        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 10;"
        );

        return panel;
    }

    private void agregarCampo(
            GridPane grid,
            String etiqueta,
            javafx.scene.Node control,
            int columna,
            int fila) {

        VBox campo = new VBox(5);

        Label label = new Label(etiqueta);
        label.setStyle("-fx-font-weight: bold;");

        control.setStyle(
            "-fx-background-radius: 5;"
        );

        campo.getChildren().addAll(label, control);

        grid.add(campo, columna, fila);

        GridPane.setHgrow(campo, Priority.ALWAYS);
        campo.setMaxWidth(Double.MAX_VALUE);
    }

    private Button crearBoton(String texto, String color) {

        Button boton = new Button(texto);

        boton.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 18 10 18;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        return boton;
    }

    private VBox crearTabla() {

        Label titulo = new Label("Citas registradas");

        titulo.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        VBox panel = new VBox(12, titulo, tabla);
        panel.setPadding(new Insets(20));
        panel.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        VBox.setVgrow(tabla, Priority.ALWAYS);

        return panel;
    }

    private void configurarTabla() {

        TableColumn<Cita, String> colId =
            new TableColumn<>("ID");

        colId.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(
                String.valueOf(d.getValue().getId())
            )
        );

        TableColumn<Cita, String> colPaciente =
            new TableColumn<>("Paciente");

        colPaciente.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(
                nombresPacientes.getOrDefault(
                    d.getValue().getPacienteId(), "No encontrado"
                )
            )
        );

        TableColumn<Cita, String> colMedico =
            new TableColumn<>("Médico");

        colMedico.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(
                nombresMedicos.getOrDefault(
                    d.getValue().getMedicoId(), "No encontrado"
                )
            )
        );

        TableColumn<Cita, String> colFecha =
            new TableColumn<>("Fecha");

        colFecha.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(d.getValue().getFecha())
        );

        TableColumn<Cita, String> colHora =
            new TableColumn<>("Hora");

        colHora.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(d.getValue().getHora())
        );

        TableColumn<Cita, String> colEstado =
            new TableColumn<>("Estado");

        colEstado.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(d.getValue().getEstado())
        );

        tabla.getColumns().addAll(
            colId, colPaciente, colMedico,
            colFecha, colHora, colEstado
        );

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        tabla.setPlaceholder(
            new Label("No hay citas registradas.")
        );

        tabla.setPrefHeight(300);

        tabla.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, anterior, seleccionada) -> {
                if (seleccionada != null) {
                    mostrarCitaSeleccionada(seleccionada);
                }
            });
    }

    private void cargarDatos() {

        try {
            List<Paciente> pacientes = pacienteService.listar();
            List<Medico> medicos = medicoService.listar();

            comboPaciente.setItems(
                FXCollections.observableArrayList(pacientes)
            );

            comboMedico.setItems(
                FXCollections.observableArrayList(medicos)
            );

            nombresPacientes.clear();
            nombresMedicos.clear();

            for (Paciente p : pacientes) {
                nombresPacientes.put(
                    p.getId(),
                    p.getNombres() + " " + p.getApellidos()
                );
            }

            for (Medico m : medicos) {
                nombresMedicos.put(
                    m.getId(),
                    m.getNombres() + " " + m.getApellidos()
                );
            }

            tabla.refresh();
            cargarCitas();

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los datos: "
                + e.getMessage());
        }
    }

    private void cargarCitas() {

        try {
            tabla.setItems(
                FXCollections.observableArrayList(
                    citaService.listar()
                )
            );
        } catch (SQLException e) {
            mostrarError("Error al cargar las citas: "
                + e.getMessage());
        }
    }

    private Cita obtenerCitaFormulario(int id) {

        Paciente paciente = comboPaciente.getValue();
        Medico medico = comboMedico.getValue();

        if (paciente == null || medico == null) {
            throw new IllegalArgumentException(
                "Selecciona un paciente y un médico."
            );
        }

        if (fecha.getValue() == null) {
            throw new IllegalArgumentException(
                "Selecciona una fecha."
            );
        }

        String horaTexto = hora.getText().trim();

        if (!horaTexto.matches("([01]\\d|2[0-3]):[0-5]\\d")) {
            throw new IllegalArgumentException(
                "La hora debe tener formato HH:MM."
            );
        }

        return new Cita(
            id,
            paciente.getId(),
            medico.getId(),
            fecha.getValue().toString(),
            horaTexto,
            motivo.getText().trim(),
            estado.getValue()
        );
    }

    private void registrarCita() {

        try {
            Cita cita = obtenerCitaFormulario(0);

            citaService.registrar(cita);

            mostrarInformacion("La cita se registró correctamente.");

            cargarCitas();
            limpiarFormulario();

        } catch (SQLException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarCita() {

        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una cita de la tabla.");
            return;
        }

        try {
            Cita cita = obtenerCitaFormulario(seleccionada.getId());

            citaService.actualizar(cita);

            mostrarInformacion("La cita se actualizó correctamente.");

            cargarCitas();
            limpiarFormulario();

        } catch (SQLException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarCita() {

        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Selecciona una cita de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar cita");
        confirmacion.setHeaderText("¿Deseas eliminar esta cita?");
        confirmacion.setContentText(
            "Esta acción no se puede deshacer."
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {
                citaService.eliminar(seleccionada.getId());

                mostrarInformacion("La cita fue eliminada.");

                cargarCitas();
                limpiarFormulario();

            } catch (SQLException | IllegalArgumentException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void mostrarCitaSeleccionada(Cita cita) {

        for (Paciente p : comboPaciente.getItems()) {
            if (p.getId() == cita.getPacienteId()) {
                comboPaciente.setValue(p);
                break;
            }
        }

        for (Medico m : comboMedico.getItems()) {
            if (m.getId() == cita.getMedicoId()) {
                comboMedico.setValue(m);
                break;
            }
        }

        fecha.setValue(LocalDate.parse(cita.getFecha()));
        hora.setText(cita.getHora());
        motivo.setText(cita.getMotivo());
        estado.setValue(cita.getEstado());
    }

    private void limpiarFormulario() {

        tabla.getSelectionModel().clearSelection();

        comboPaciente.setValue(null);
        comboMedico.setValue(null);
        fecha.setValue(LocalDate.now());
        hora.clear();
        motivo.clear();
        estado.setValue("Pendiente");
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("ClinicSystem");
        alerta.setHeaderText("No se pudo completar la operación");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("ClinicSystem");
        alerta.setHeaderText("Operación completada");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
