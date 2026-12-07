package pe.edu.utp.clinicsystem.view;

import pe.edu.utp.clinicsystem.model.Paciente;
import pe.edu.utp.clinicsystem.service.PacienteService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;

public class PacientesView extends BorderPane {

    private final PacienteService servicio;
    private final TableView<Paciente> tabla;

    private final TextField txtDni;
    private final TextField txtNombres;
    private final TextField txtApellidos;
    private final TextField txtFechaNacimiento;
    private final TextField txtTelefono;
    private final TextField txtCorreo;
    private final TextField txtDireccion;

    private Paciente pacienteSeleccionado;

    public PacientesView() {

        servicio = new PacienteService();
        tabla = new TableView<>();

        txtDni = new TextField();
        txtNombres = new TextField();
        txtApellidos = new TextField();
        txtFechaNacimiento = new TextField();
        txtTelefono = new TextField();
        txtCorreo = new TextField();
        txtDireccion = new TextField();

        construirInterfaz();
        configurarTabla();
        cargarPacientes();
    }

    // CONSTRUIR LA INTERFAZ
    private void construirInterfaz() {

        Label titulo = new Label("Gestión de pacientes");
        titulo.setStyle(
            "-fx-font-size: 25px; -fx-font-weight: bold;"
            + "-fx-text-fill: #1e293b;"
        );

        Label subtitulo = new Label(
            "Registra, consulta, actualiza y elimina pacientes."
        );

        VBox encabezado = new VBox(5, titulo, subtitulo);

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(15));

        formulario.add(new Label("DNI:"), 0, 0);
        formulario.add(txtDni, 1, 0);

        formulario.add(new Label("Nombres:"), 2, 0);
        formulario.add(txtNombres, 3, 0);

        formulario.add(new Label("Apellidos:"), 0, 1);
        formulario.add(txtApellidos, 1, 1);

        formulario.add(new Label("Fecha de nacimiento:"), 2, 1);
        formulario.add(txtFechaNacimiento, 3, 1);

        formulario.add(new Label("Teléfono:"), 0, 2);
        formulario.add(txtTelefono, 1, 2);

        formulario.add(new Label("Correo:"), 2, 2);
        formulario.add(txtCorreo, 3, 2);

        formulario.add(new Label("Dirección:"), 0, 3);
        formulario.add(txtDireccion, 1, 3, 3, 1);

        txtDni.setPromptText("8 dígitos");
        txtNombres.setPromptText("Nombres del paciente");
        txtApellidos.setPromptText("Apellidos del paciente");
        txtFechaNacimiento.setPromptText("AAAA-MM-DD");
        txtTelefono.setPromptText("Teléfono");
        txtCorreo.setPromptText("correo@ejemplo.com");
        txtDireccion.setPromptText("Dirección");

        for (int i = 1; i < 4; i++) {
            ColumnConstraints columna = new ColumnConstraints();
            columna.setHgrow(Priority.ALWAYS);
            columna.setPercentWidth(25);
            formulario.getColumnConstraints().add(columna);
        }

        Button btnRegistrar = new Button("Registrar");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar = new Button("Eliminar");
        Button btnLimpiar = new Button("Limpiar");
        Button btnBuscar = new Button("Buscar DNI");
        Button btnMostrar = new Button("Mostrar todos");

        btnRegistrar.setOnAction(e -> registrarPaciente());
        btnActualizar.setOnAction(e -> actualizarPaciente());
        btnEliminar.setOnAction(e -> eliminarPaciente());
        btnLimpiar.setOnAction(e -> limpiarFormulario());
        btnBuscar.setOnAction(e -> buscarPaciente());
        btnMostrar.setOnAction(e -> cargarPacientes());

        btnRegistrar.setStyle(
            "-fx-background-color: #2563eb; -fx-text-fill: white;"
        );

        btnActualizar.setStyle(
            "-fx-background-color: #0f766e; -fx-text-fill: white;"
        );

        btnEliminar.setStyle(
            "-fx-background-color: #dc2626; -fx-text-fill: white;"
        );

        HBox botones = new HBox(
            10,
            btnRegistrar,
            btnActualizar,
            btnEliminar,
            btnLimpiar
        );

        HBox busqueda = new HBox(
            10,
            btnBuscar,
            btnMostrar
        );

        Label tituloTabla = new Label("Listado de pacientes");
        tituloTabla.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        VBox contenido = new VBox(
            15,
            encabezado,
            new Separator(),
            new Label("Datos del paciente"),
            formulario,
            botones,
            new Separator(),
            busqueda,
            tituloTabla,
            tabla
        );

        contenido.setPadding(new Insets(25));
        VBox.setVgrow(tabla, Priority.ALWAYS);

        setCenter(contenido);
        setStyle("-fx-background-color: #f8fafc;");
    }

    // CONFIGURAR TABLA
    private void configurarTabla() {

        TableColumn<Paciente, Integer> colId =
            new TableColumn<>("ID");

        colId.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        TableColumn<Paciente, String> colDni =
            new TableColumn<>("DNI");

        colDni.setCellValueFactory(
            new PropertyValueFactory<>("dni")
        );

        TableColumn<Paciente, String> colNombres =
            new TableColumn<>("Nombres");

        colNombres.setCellValueFactory(
            new PropertyValueFactory<>("nombres")
        );

        TableColumn<Paciente, String> colApellidos =
            new TableColumn<>("Apellidos");

        colApellidos.setCellValueFactory(
            new PropertyValueFactory<>("apellidos")
        );

        TableColumn<Paciente, String> colTelefono =
            new TableColumn<>("Teléfono");

        colTelefono.setCellValueFactory(
            new PropertyValueFactory<>("telefono")
        );

        TableColumn<Paciente, String> colCorreo =
            new TableColumn<>("Correo");

        colCorreo.setCellValueFactory(
            new PropertyValueFactory<>("correo")
        );

        tabla.getColumns().addAll(
            colId,
            colDni,
            colNombres,
            colApellidos,
            colTelefono,
            colCorreo
        );

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, seleccionado) -> {

                if (seleccionado != null) {
                    pacienteSeleccionado = seleccionado;
                    mostrarDatos(seleccionado);
                }
            });
    }

    // REGISTRAR PACIENTE
    private void registrarPaciente() {

        try {

            if (pacienteSeleccionado != null) {
                mostrarAlerta(
                    "Seleccionaste un paciente",
                    "Pulsa Limpiar antes de registrar uno nuevo.",
                    Alert.AlertType.INFORMATION
                );
                return;
            }

            Paciente paciente = obtenerDatosFormulario();

            servicio.registrar(paciente);

            mostrarAlerta(
                "Registro exitoso",
                "El paciente fue registrado correctamente.",
                Alert.AlertType.INFORMATION
            );

            cargarPacientes();
            limpiarFormulario();

        } catch (SQLException | IllegalArgumentException e) {

            mostrarAlerta(
                "Error al registrar",
                e.getMessage(),
                Alert.AlertType.ERROR
            );
        }
    }

    // ACTUALIZAR PACIENTE
    private void actualizarPaciente() {

        try {

            if (pacienteSeleccionado == null) {
                mostrarAlerta(
                    "Selecciona un paciente",
                    "Debes seleccionar un paciente de la tabla.",
                    Alert.AlertType.WARNING
                );
                return;
            }

            Paciente paciente = obtenerDatosFormulario();
            paciente.setId(pacienteSeleccionado.getId());

            servicio.actualizar(paciente);

            mostrarAlerta(
                "Actualización exitosa",
                "Los datos fueron actualizados.",
                Alert.AlertType.INFORMATION
            );

            cargarPacientes();
            limpiarFormulario();

        } catch (SQLException | IllegalArgumentException e) {

            mostrarAlerta(
                "Error al actualizar",
                e.getMessage(),
                Alert.AlertType.ERROR
            );
        }
    }

    // ELIMINAR PACIENTE
    private void eliminarPaciente() {

        if (pacienteSeleccionado == null) {
            mostrarAlerta(
                "Selecciona un paciente",
                "Debes seleccionar un paciente de la tabla.",
                Alert.AlertType.WARNING
            );
            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar paciente");
        confirmacion.setContentText(
            "¿Deseas eliminar a "
            + pacienteSeleccionado.getNombres()
            + " " + pacienteSeleccionado.getApellidos() + "?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                servicio.eliminar(pacienteSeleccionado.getId());

                mostrarAlerta(
                    "Eliminación exitosa",
                    "El paciente fue eliminado.",
                    Alert.AlertType.INFORMATION
                );

                cargarPacientes();
                limpiarFormulario();

            } catch (SQLException | IllegalArgumentException e) {

                mostrarAlerta(
                    "Error al eliminar",
                    e.getMessage(),
                    Alert.AlertType.ERROR
                );
            }
        }
    }

    // BUSCAR PACIENTE
    private void buscarPaciente() {

        try {

            String dni = txtDni.getText().trim();

            Paciente paciente = servicio.buscarPorDni(dni);

            if (paciente == null) {

                mostrarAlerta(
                    "Sin resultados",
                    "No se encontró un paciente con ese DNI.",
                    Alert.AlertType.INFORMATION
                );

                return;
            }

            tabla.setItems(
                FXCollections.observableArrayList(paciente)
            );

            tabla.getSelectionModel().select(paciente);

        } catch (SQLException | IllegalArgumentException e) {

            mostrarAlerta(
                "Error en la búsqueda",
                e.getMessage(),
                Alert.AlertType.ERROR
            );
        }
    }

    // CARGAR TODOS LOS PACIENTES
    private void cargarPacientes() {

        try {

            List<Paciente> pacientes = servicio.listar();

            ObservableList<Paciente> datos =
                FXCollections.observableArrayList(pacientes);

            tabla.setItems(datos);

        } catch (SQLException e) {

            mostrarAlerta(
                "Error de base de datos",
                e.getMessage(),
                Alert.AlertType.ERROR
            );
        }
    }

    // OBTENER DATOS DEL FORMULARIO
    private Paciente obtenerDatosFormulario() {

        return new Paciente(
            0,
            txtDni.getText().trim(),
            txtNombres.getText().trim(),
            txtApellidos.getText().trim(),
            txtFechaNacimiento.getText().trim(),
            txtTelefono.getText().trim(),
            txtCorreo.getText().trim(),
            txtDireccion.getText().trim()
        );
    }

    // MOSTRAR DATOS SELECCIONADOS
    private void mostrarDatos(Paciente paciente) {

        txtDni.setText(paciente.getDni());
        txtNombres.setText(paciente.getNombres());
        txtApellidos.setText(paciente.getApellidos());
        txtFechaNacimiento.setText(paciente.getFechaNacimiento());
        txtTelefono.setText(paciente.getTelefono());
        txtCorreo.setText(paciente.getCorreo());
        txtDireccion.setText(paciente.getDireccion());
    }

    // LIMPIAR FORMULARIO
    private void limpiarFormulario() {

        pacienteSeleccionado = null;

        tabla.getSelectionModel().clearSelection();

        txtDni.clear();
        txtNombres.clear();
        txtApellidos.clear();
        txtFechaNacimiento.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
    }

    // MOSTRAR ALERTAS
    private void mostrarAlerta(
            String titulo,
            String mensaje,
            Alert.AlertType tipo) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
