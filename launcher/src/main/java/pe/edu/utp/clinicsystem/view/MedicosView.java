package pe.edu.utp.clinicsystem.view;

import pe.edu.utp.clinicsystem.model.Medico;
import pe.edu.utp.clinicsystem.model.Especialidad;
import pe.edu.utp.clinicsystem.service.MedicoService;
import pe.edu.utp.clinicsystem.service.EspecialidadService;

import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class MedicosView extends BorderPane {

    private final String AZUL = "#17365D";

    private final MedicoService servicio = new MedicoService();

    private final EspecialidadService servicioEspecialidad =
            new EspecialidadService();

    private final TableView<Medico> tabla = new TableView<>();

    private final TextField txtDni = new TextField();
    private final TextField txtNombres = new TextField();
    private final TextField txtApellidos = new TextField();

    private final ComboBox<String> cmbEspecialidad =
            new ComboBox<>();

    private final TextField txtTelefono = new TextField();
    private final TextField txtCorreo = new TextField();

    private Medico medicoSeleccionado;

    // CONSTRUCTOR
    public MedicosView() {

        construirInterfaz();
        configurarTabla();
        cargarEspecialidades();
        cargarMedicos();
    }

    // CONSTRUIR INTERFAZ
    private void construirInterfaz() {

        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Gestión de Médicos");

        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label descripcion = new Label(
            "Registra, consulta, actualiza y elimina médicos."
        );

        descripcion.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #718096;"
        );

        VBox encabezado = new VBox(8, titulo, descripcion);

        // FORMULARIO
        GridPane formulario = new GridPane();

        formulario.setHgap(15);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(20));

        txtDni.setPromptText("Ingrese DNI");
        txtNombres.setPromptText("Ingrese nombres");
        txtApellidos.setPromptText("Ingrese apellidos");
        txtTelefono.setPromptText("Ingrese teléfono");
        txtCorreo.setPromptText("Ingrese correo");

        formulario.add(crearLabel("DNI:"), 0, 0);
        formulario.add(txtDni, 1, 0);

        formulario.add(crearLabel("Nombres:"), 2, 0);
        formulario.add(txtNombres, 3, 0);

        formulario.add(crearLabel("Apellidos:"), 0, 1);
        formulario.add(txtApellidos, 1, 1);

        formulario.add(crearLabel("Especialidad:"), 2, 1);
        formulario.add(cmbEspecialidad, 3, 1);

        cmbEspecialidad.setPromptText(
            "Seleccionar especialidad"
        );

        cmbEspecialidad.setMaxWidth(Double.MAX_VALUE);

        formulario.add(crearLabel("Teléfono:"), 0, 2);
        formulario.add(txtTelefono, 1, 2);

        formulario.add(crearLabel("Correo:"), 2, 2);
        formulario.add(txtCorreo, 3, 2);

        formulario.add(crearBotones(), 0, 3, 4, 1);

        formulario.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        VBox.setMargin(
            formulario,
            new Insets(20, 0, 20, 0)
        );

        // TABLA
        crearColumnas();

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
            new Label("No hay médicos registrados.")
        );

        VBox contenido = new VBox(
            15,
            encabezado,
            formulario,
            tabla
        );

        setCenter(contenido);
    }

    // CREAR LABEL
    private Label crearLabel(String texto) {

        Label label = new Label(texto);

        label.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #526579;"
        );

        return label;
    }

    // CREAR BOTONES
    private HBox crearBotones() {

        Button btnRegistrar =
                crearBoton("Registrar", "#198754");

        Button btnActualizar =
                crearBoton("Actualizar", "#0D6EFD");

        Button btnEliminar =
                crearBoton("Eliminar", "#DC3545");

        Button btnBuscar =
                crearBoton("Buscar DNI", "#6F42C1");

        Button btnMostrar =
                crearBoton("Mostrar todos", "#526579");

        Button btnLimpiar =
                crearBoton("Limpiar", "#718096");

        btnRegistrar.setOnAction(e -> registrarMedico());
        btnActualizar.setOnAction(e -> actualizarMedico());
        btnEliminar.setOnAction(e -> eliminarMedico());
        btnBuscar.setOnAction(e -> buscarMedico());
        btnMostrar.setOnAction(e -> cargarMedicos());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10,
            btnRegistrar,
            btnActualizar,
            btnEliminar,
            btnBuscar,
            btnMostrar,
            btnLimpiar
        );

        botones.setAlignment(Pos.CENTER_LEFT);

        return botones;
    }

    // ESTILO DE BOTONES
    private Button crearBoton(String texto, String color) {

        Button boton = new Button(texto);

        boton.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 15;" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );

        return boton;
    }

    // CONFIGURAR TABLA
    private void configurarTabla() {

        tabla.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, seleccionado) -> {

                if (seleccionado != null) {

                    medicoSeleccionado = seleccionado;

                    txtDni.setText(seleccionado.getDni());
                    txtNombres.setText(seleccionado.getNombres());
                    txtApellidos.setText(seleccionado.getApellidos());

                    cmbEspecialidad.setValue(
                        seleccionado.getEspecialidad()
                    );

                    txtTelefono.setText(seleccionado.getTelefono());
                    txtCorreo.setText(seleccionado.getCorreo());
                }
            });
    }

    // CREAR COLUMNAS
    private void crearColumnas() {

        TableColumn<Medico, Integer> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        TableColumn<Medico, String> colDni =
                new TableColumn<>("DNI");

        colDni.setCellValueFactory(
            new PropertyValueFactory<>("dni")
        );

        TableColumn<Medico, String> colNombres =
                new TableColumn<>("Nombres");

        colNombres.setCellValueFactory(
            new PropertyValueFactory<>("nombres")
        );

        TableColumn<Medico, String> colApellidos =
                new TableColumn<>("Apellidos");

        colApellidos.setCellValueFactory(
            new PropertyValueFactory<>("apellidos")
        );

        TableColumn<Medico, String> colEspecialidad =
                new TableColumn<>("Especialidad");

        colEspecialidad.setCellValueFactory(
            new PropertyValueFactory<>("especialidad")
        );

        TableColumn<Medico, String> colTelefono =
                new TableColumn<>("Teléfono");

        colTelefono.setCellValueFactory(
            new PropertyValueFactory<>("telefono")
        );

        TableColumn<Medico, String> colCorreo =
                new TableColumn<>("Correo");

        colCorreo.setCellValueFactory(
            new PropertyValueFactory<>("correo")
        );

        tabla.getColumns().addAll(
            colId,
            colDni,
            colNombres,
            colApellidos,
            colEspecialidad,
            colTelefono,
            colCorreo
        );
    }

    // CARGAR ESPECIALIDADES
    private void cargarEspecialidades() {

        try {

            List<Especialidad> especialidades =
                    servicioEspecialidad.listar();

            cmbEspecialidad.getItems().clear();

            for (Especialidad especialidad : especialidades) {

                cmbEspecialidad.getItems().add(
                    especialidad.getNombre()
                );
            }

        } catch (SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error",
                "No se pudieron cargar las especialidades: "
                + e.getMessage()
            );
        }
    }

    // OBTENER DATOS DEL FORMULARIO
    private Medico obtenerDatosFormulario() {

        return new Medico(
            0,
            txtDni.getText().trim(),
            txtNombres.getText().trim(),
            txtApellidos.getText().trim(),
            cmbEspecialidad.getValue(),
            txtTelefono.getText().trim(),
            txtCorreo.getText().trim()
        );
    }

    // REGISTRAR
    private void registrarMedico() {

        try {

            Medico medico = obtenerDatosFormulario();

            if (servicio.registrar(medico)) {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Médico registrado correctamente."
                );

                cargarMedicos();
                limpiarFormulario();
            }

        } catch (IllegalArgumentException | SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error al registrar",
                e.getMessage()
            );
        }
    }

    // ACTUALIZAR
    private void actualizarMedico() {

        if (medicoSeleccionado == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un médico",
                "Debes seleccionar un médico de la tabla."
            );

            return;
        }

        try {

            Medico medico = obtenerDatosFormulario();

            medico.setId(medicoSeleccionado.getId());

            if (servicio.actualizar(medico)) {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Médico actualizado correctamente."
                );

                cargarMedicos();
                limpiarFormulario();
            }

        } catch (IllegalArgumentException | SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error al actualizar",
                e.getMessage()
            );
        }
    }

    // ELIMINAR
    private void eliminarMedico() {

        if (medicoSeleccionado == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona un médico",
                "Debes seleccionar un médico de la tabla."
            );

            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION,
            "¿Deseas eliminar este médico?",
            ButtonType.YES,
            ButtonType.NO
        );

        confirmacion.setHeaderText(
            "Confirmar eliminación"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.NO)
                == ButtonType.YES) {

            try {

                if (servicio.eliminar(medicoSeleccionado.getId())) {

                    mostrarAlerta(
                        Alert.AlertType.INFORMATION,
                        "Éxito",
                        "Médico eliminado correctamente."
                    );

                    cargarMedicos();
                    limpiarFormulario();
                }

            } catch (SQLException e) {

                mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    e.getMessage()
                );
            }
        }
    }

    // BUSCAR
    private void buscarMedico() {

        try {

            String dni = txtDni.getText().trim();

            Medico medico = servicio.buscarPorDni(dni);

            if (medico != null) {

                ObservableList<Medico> resultado =
                    FXCollections.observableArrayList(medico);

                tabla.setItems(resultado);

                tabla.getSelectionModel().selectFirst();

            } else {

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Búsqueda",
                    "No se encontró ningún médico con ese DNI."
                );
            }

        } catch (IllegalArgumentException | SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de búsqueda",
                e.getMessage()
            );
        }
    }

    // CARGAR TODOS LOS MEDICOS
    private void cargarMedicos() {

        try {

            List<Medico> medicos = servicio.listar();

            ObservableList<Medico> datos =
                FXCollections.observableArrayList(medicos);

            tabla.setItems(datos);

        } catch (SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error",
                "No se pudieron cargar los médicos: "
                + e.getMessage()
            );
        }
    }

    // LIMPIAR FORMULARIO
    private void limpiarFormulario() {

        medicoSeleccionado = null;

        tabla.getSelectionModel().clearSelection();

        txtDni.clear();
        txtNombres.clear();
        txtApellidos.clear();

        cmbEspecialidad.getSelectionModel().clearSelection();

        txtTelefono.clear();
        txtCorreo.clear();
    }

    // MOSTRAR ALERTAS
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
