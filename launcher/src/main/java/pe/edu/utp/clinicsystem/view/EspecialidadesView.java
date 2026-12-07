package pe.edu.utp.clinicsystem.view;

import pe.edu.utp.clinicsystem.model.Especialidad;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class EspecialidadesView extends VBox {

    private final String AZUL = "#17365D";

    private final EspecialidadService servicio =
            new EspecialidadService();

    private final TableView<Especialidad> tabla =
            new TableView<>();

    private final TextField txtNombre = new TextField();
    private final TextField txtDescripcion = new TextField();

    private Especialidad especialidadSeleccionada;

    public EspecialidadesView() {
        construirInterfaz();
        configurarTabla();
        cargarEspecialidades();
    }

    // CONSTRUIR INTERFAZ
    private void construirInterfaz() {

        setSpacing(20);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Gestión de Especialidades");

        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label descripcion = new Label(
            "Registra, consulta, actualiza y elimina especialidades médicas."
        );

        descripcion.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #718096;"
        );

        VBox encabezado = new VBox(8, titulo, descripcion);

        // FORMULARIO
        GridPane formulario = new GridPane();

        formulario.setHgap(15);
        formulario.setVgap(15);
        formulario.setPadding(new Insets(20));

        txtNombre.setPromptText("Ejemplo: Cardiología");
        txtDescripcion.setPromptText("Descripción de la especialidad");

        formulario.add(crearLabel("Nombre:"), 0, 0);
        formulario.add(txtNombre, 1, 0);

        formulario.add(crearLabel("Descripción:"), 0, 1);
        formulario.add(txtDescripcion, 1, 1);

        formulario.add(crearBotones(), 0, 2, 2, 1);

        formulario.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        // TABLA
        crearColumnas();

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
            new Label("No hay especialidades registradas.")
        );

        VBox.setVgrow(tabla, javafx.scene.layout.Priority.ALWAYS);

        Label tituloTabla = new Label("Listado de especialidades");

        tituloTabla.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        getChildren().addAll(
            encabezado,
            formulario,
            tituloTabla,
            tabla
        );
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

        Button btnMostrar =
                crearBoton("Mostrar todos", "#526579");

        Button btnLimpiar =
                crearBoton("Limpiar", "#718096");

        btnRegistrar.setOnAction(e -> registrarEspecialidad());
        btnActualizar.setOnAction(e -> actualizarEspecialidad());
        btnEliminar.setOnAction(e -> eliminarEspecialidad());
        btnMostrar.setOnAction(e -> cargarEspecialidades());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10,
            btnRegistrar,
            btnActualizar,
            btnEliminar,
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

    // CREAR COLUMNAS
    private void crearColumnas() {

        TableColumn<Especialidad, Integer> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        TableColumn<Especialidad, String> colNombre =
                new TableColumn<>("Nombre");

        colNombre.setCellValueFactory(
            new PropertyValueFactory<>("nombre")
        );

        TableColumn<Especialidad, String> colDescripcion =
                new TableColumn<>("Descripción");

        colDescripcion.setCellValueFactory(
            new PropertyValueFactory<>("descripcion")
        );

        tabla.getColumns().addAll(
            colId,
            colNombre,
            colDescripcion
        );
    }

    // CONFIGURAR SELECCION DE TABLA
    private void configurarTabla() {

        tabla.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, anterior, seleccionado) -> {

                if (seleccionado != null) {

                    especialidadSeleccionada = seleccionado;

                    txtNombre.setText(seleccionado.getNombre());

                    txtDescripcion.setText(
                        seleccionado.getDescripcion() == null
                        ? ""
                        : seleccionado.getDescripcion()
                    );
                }
            });
    }

    // OBTENER DATOS DEL FORMULARIO
    private Especialidad obtenerDatosFormulario() {

        return new Especialidad(
            0,
            txtNombre.getText().trim(),
            txtDescripcion.getText().trim()
        );
    }

    // REGISTRAR
    private void registrarEspecialidad() {

        try {

            if (especialidadSeleccionada != null) {

                mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Especialidad seleccionada",
                    "Pulsa Limpiar antes de registrar una nueva."
                );

                return;
            }

            Especialidad especialidad = obtenerDatosFormulario();

            servicio.registrar(especialidad);

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Registro exitoso",
                "La especialidad fue registrada correctamente."
            );

            cargarEspecialidades();
            limpiarFormulario();

        } catch (IllegalArgumentException | SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error al registrar",
                e.getMessage()
            );
        }
    }

    // ACTUALIZAR
    private void actualizarEspecialidad() {

        if (especialidadSeleccionada == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona una especialidad",
                "Debes seleccionar una especialidad de la tabla."
            );

            return;
        }

        try {

            Especialidad especialidad = obtenerDatosFormulario();

            especialidad.setId(especialidadSeleccionada.getId());

            servicio.actualizar(especialidad);

            mostrarAlerta(
                Alert.AlertType.INFORMATION,
                "Actualización exitosa",
                "La especialidad fue actualizada correctamente."
            );

            cargarEspecialidades();
            limpiarFormulario();

        } catch (IllegalArgumentException | SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error al actualizar",
                e.getMessage()
            );
        }
    }

    // ELIMINAR
    private void eliminarEspecialidad() {

        if (especialidadSeleccionada == null) {

            mostrarAlerta(
                Alert.AlertType.WARNING,
                "Selecciona una especialidad",
                "Debes seleccionar una especialidad de la tabla."
            );

            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION,
            "¿Deseas eliminar la especialidad "
            + especialidadSeleccionada.getNombre() + "?",
            ButtonType.YES,
            ButtonType.NO
        );

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar especialidad");

        if (confirmacion.showAndWait().orElse(ButtonType.NO)
                == ButtonType.YES) {

            try {

                servicio.eliminar(especialidadSeleccionada.getId());

                mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Eliminación exitosa",
                    "La especialidad fue eliminada correctamente."
                );

                cargarEspecialidades();
                limpiarFormulario();

            } catch (SQLException | IllegalArgumentException e) {

                mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al eliminar",
                    e.getMessage()
                );
            }
        }
    }

    // CARGAR ESPECIALIDADES
    private void cargarEspecialidades() {

        try {

            List<Especialidad> especialidades = servicio.listar();

            ObservableList<Especialidad> datos =
                    FXCollections.observableArrayList(especialidades);

            tabla.setItems(datos);

        } catch (SQLException e) {

            mostrarAlerta(
                Alert.AlertType.ERROR,
                "Error de base de datos",
                e.getMessage()
            );
        }
    }

    // LIMPIAR FORMULARIO
    private void limpiarFormulario() {

        especialidadSeleccionada = null;

        tabla.getSelectionModel().clearSelection();

        txtNombre.clear();
        txtDescripcion.clear();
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
