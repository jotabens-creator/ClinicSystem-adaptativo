package pe.edu.utp.clinicsystem.view;

import pe.edu.utp.clinicsystem.model.Usuario;
import pe.edu.utp.clinicsystem.service.UsuarioService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class UsuariosView extends BorderPane {

    private final UsuarioService usuarioService;

    private final TextField txtUsername;
    private final PasswordField txtPassword;
    private final TextField txtNombres;
    private final TextField txtApellidos;

    private final ComboBox<String> cbRol;
    private final ComboBox<String> cbEstado;

    private final TableView<Usuario> tabla;
    private final ObservableList<Usuario> listaUsuarios;

    private Usuario usuarioSeleccionado;

    public UsuariosView() {
        usuarioService = new UsuarioService();

        txtUsername = new TextField();
        txtPassword = new PasswordField();
        txtNombres = new TextField();
        txtApellidos = new TextField();

        cbRol = new ComboBox<>();
        cbEstado = new ComboBox<>();

        tabla = new TableView<>();
        listaUsuarios = FXCollections.observableArrayList();

        configurarVista();
        configurarTabla();
        cargarUsuarios();
    }

    private void configurarVista() {
        setPadding(new Insets(20));

        Label titulo = new Label("GESTIÓN DE USUARIOS");
        titulo.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        Label subtitulo = new Label(
            "Registro y administración de cuentas del sistema"
        );

        VBox encabezado = new VBox(5, titulo, subtitulo);
        encabezado.setPadding(new Insets(0, 0, 20, 0));

        setTop(encabezado);

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);

        txtUsername.setPromptText("Nombre de usuario");
        txtPassword.setPromptText("Contraseña");
        txtNombres.setPromptText("Nombres");
        txtApellidos.setPromptText("Apellidos");

        cbRol.getItems().addAll(
            "Administrador",
            "Medico",
            "Recepcionista"
        );

        cbRol.setPromptText("Seleccione un rol");

        cbEstado.getItems().addAll(
            "Activo",
            "Inactivo"
        );

        cbEstado.setValue("Activo");

        formulario.add(new Label("Usuario:"), 0, 0);
        formulario.add(txtUsername, 1, 0);

        formulario.add(new Label("Contraseña:"), 0, 1);
        formulario.add(txtPassword, 1, 1);

        formulario.add(new Label("Nombres:"), 0, 2);
        formulario.add(txtNombres, 1, 2);

        formulario.add(new Label("Apellidos:"), 0, 3);
        formulario.add(txtApellidos, 1, 3);

        formulario.add(new Label("Rol:"), 0, 4);
        formulario.add(cbRol, 1, 4);

        formulario.add(new Label("Estado:"), 0, 5);
        formulario.add(cbEstado, 1, 5);

        Button btnRegistrar = new Button("Registrar");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar = new Button("Eliminar");
        Button btnLimpiar = new Button("Limpiar");

        btnRegistrar.setOnAction(e -> registrarUsuario());
        btnActualizar.setOnAction(e -> actualizarUsuario());
        btnEliminar.setOnAction(e -> eliminarUsuario());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10,
            btnRegistrar,
            btnActualizar,
            btnEliminar,
            btnLimpiar
        );

        VBox panelFormulario = new VBox(
            15,
            new Label("Datos del usuario"),
            formulario,
            botones
        );

        panelFormulario.setPadding(new Insets(15));
        panelFormulario.setStyle(
            "-fx-background-color: #F3F6FA;"
            + "-fx-background-radius: 10;"
        );

        VBox contenido = new VBox(
            20,
            panelFormulario,
            new Label("Usuarios registrados"),
            tabla
        );

        VBox.setVgrow(tabla, Priority.ALWAYS);

        setCenter(contenido);
    }

    private void configurarTabla() {
        TableColumn<Usuario, Integer> colId =
            new TableColumn<>("ID");

        colId.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        TableColumn<Usuario, String> colUsername =
            new TableColumn<>("Usuario");

        colUsername.setCellValueFactory(
            new PropertyValueFactory<>("username")
        );

        TableColumn<Usuario, String> colNombres =
            new TableColumn<>("Nombres");

        colNombres.setCellValueFactory(
            new PropertyValueFactory<>("nombres")
        );

        TableColumn<Usuario, String> colApellidos =
            new TableColumn<>("Apellidos");

        colApellidos.setCellValueFactory(
            new PropertyValueFactory<>("apellidos")
        );

        TableColumn<Usuario, String> colRol =
            new TableColumn<>("Rol");

        colRol.setCellValueFactory(
            new PropertyValueFactory<>("rol")
        );

        TableColumn<Usuario, String> colEstado =
            new TableColumn<>("Estado");

        colEstado.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getActivo() == 1
                    ? "Activo" : "Inactivo"
            )
        );

        tabla.getColumns().addAll(
            colId,
            colUsername,
            colNombres,
            colApellidos,
            colRol,
            colEstado
        );

        tabla.setItems(listaUsuarios);
        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        tabla.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, anterior, seleccionado) -> {
                if (seleccionado != null) {
                    seleccionarUsuario(seleccionado);
                }
            });
    }

    private void cargarUsuarios() {
        try {
            listaUsuarios.setAll(usuarioService.listar());
        } catch (RuntimeException e) {
            mostrarError("No se pudieron cargar los usuarios.");
        }
    }

    private void registrarUsuario() {
        try {
            Usuario usuario = new Usuario();

            usuario.setUsername(txtUsername.getText());
            usuario.setPassword(txtPassword.getText());
            usuario.setNombres(txtNombres.getText());
            usuario.setApellidos(txtApellidos.getText());
            usuario.setRol(cbRol.getValue());
            usuario.setActivo(
                "Activo".equals(cbEstado.getValue()) ? 1 : 0
            );

            usuarioService.registrar(usuario);

            mostrarInformacion("Usuario registrado correctamente.");
            cargarUsuarios();
            limpiarFormulario();

            }            
            catch (RuntimeException e) {
                mostrarError(e.getMessage());
            }
    }

    private void actualizarUsuario() {
        if (usuarioSeleccionado == null) {
            mostrarError("Seleccione un usuario de la tabla.");
            return;
        }

        try {
            Usuario usuario = new Usuario();

            usuario.setId(usuarioSeleccionado.getId());
            usuario.setUsername(txtUsername.getText());
            usuario.setPassword(txtPassword.getText());
            usuario.setNombres(txtNombres.getText());
            usuario.setApellidos(txtApellidos.getText());
            usuario.setRol(cbRol.getValue());
            usuario.setActivo(
                "Activo".equals(cbEstado.getValue()) ? 1 : 0
            );

            usuarioService.actualizar(usuario);

            mostrarInformacion("Usuario actualizado correctamente.");
            cargarUsuarios();
            limpiarFormulario();
        
            } catch (RuntimeException e) {
           mostrarError(e.getMessage());
              }
    }

    private void eliminarUsuario() {
        if (usuarioSeleccionado == null) {
            mostrarError("Seleccione un usuario de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Eliminar usuario");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
            "¿Está seguro de eliminar este usuario?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {
                usuarioService.eliminar(usuarioSeleccionado.getId());

                mostrarInformacion("Usuario eliminado correctamente.");
                cargarUsuarios();
                limpiarFormulario();

            } catch (RuntimeException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void seleccionarUsuario(Usuario usuario) {
        usuarioSeleccionado = usuario;

        txtUsername.setText(usuario.getUsername());

        // No mostrar el hash como si fuera una contraseña.
        txtPassword.clear();

        txtNombres.setText(usuario.getNombres());
        txtApellidos.setText(usuario.getApellidos());

        cbRol.setValue(usuario.getRol());

        cbEstado.setValue(
            usuario.getActivo() == 1 ? "Activo" : "Inactivo"
        );
    }

    private void limpiarFormulario() {
        usuarioSeleccionado = null;

        txtUsername.clear();
        txtPassword.clear();
        txtNombres.clear();
        txtApellidos.clear();

        cbRol.setValue(null);
        cbEstado.setValue("Activo");

        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("ClinicSystem");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
