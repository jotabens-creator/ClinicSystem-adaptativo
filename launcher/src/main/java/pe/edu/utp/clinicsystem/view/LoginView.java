package pe.edu.utp.clinicsystem.view;

import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import pe.edu.utp.clinicsystem.model.Usuario;
import pe.edu.utp.clinicsystem.service.AuthService;
import pe.edu.utp.clinicsystem.service.UsuarioService;

public class LoginView extends BorderPane {

    private final UsuarioService usuarioService;
    private final AuthService authService;
    private final Consumer<Usuario> alAutenticar;

    private final String AZUL = "#17365D";
    private final String FONDO = "#F3F6FA";

    public LoginView(Consumer<Usuario> alAutenticar) {

        this.usuarioService = new UsuarioService();
        this.authService = new AuthService();
        this.alAutenticar = alAutenticar;

        setStyle("-fx-background-color: " + FONDO + ";");

        comprobarUsuarios();
    }

    private void comprobarUsuarios() {

        try {
            if (usuarioService.listar().isEmpty()) {
                mostrarRegistroAdministrador();
            } else {
                mostrarLogin();
            }

        } catch (RuntimeException e) {
            mostrarError("No se pudo consultar la base de datos: "
                    + e.getMessage());
        }
    }

    // PANTALLA DE INICIO DE SESION
    private void mostrarLogin() {

        Label titulo = new Label("CLINICSYSTEM");
        titulo.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label subtitulo = new Label("Inicio de sesión");
        subtitulo.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-text-fill: #526579;"
        );

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Nombre de usuario");
        txtUsername.setMaxWidth(280);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");
        txtPassword.setMaxWidth(280);

        Button btnIngresar = crearBoton("Ingresar");

        btnIngresar.setOnAction(e -> {

            try {
                Usuario usuario = authService.autenticar(
                    txtUsername.getText(),
                    txtPassword.getText()
                );

                if (usuario == null) {
                    mostrarError(
                        "Usuario o contraseña incorrectos, "
                        + "o la cuenta está inactiva."
                    );
                    return;
                }

                alAutenticar.accept(usuario);

            } catch (RuntimeException ex) {
                mostrarError(
                    "No se pudo iniciar sesión: " + ex.getMessage()
                );
            }
        });

        VBox formulario = new VBox(
            15,
            titulo,
            subtitulo,
            txtUsername,
            txtPassword,
            btnIngresar
        );

        formulario.setAlignment(Pos.CENTER);
        formulario.setPadding(new Insets(35));
        formulario.setMaxWidth(380);
        formulario.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        setCenter(formulario);
    }

    // CONFIGURACION DEL PRIMER ADMINISTRADOR
    private void mostrarRegistroAdministrador() {

        Label titulo = new Label("CONFIGURACIÓN INICIAL");
        titulo.setStyle(
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label subtitulo = new Label(
            "Registre la cuenta del administrador principal."
        );

        TextField txtNombres = new TextField();
        txtNombres.setPromptText("Nombres");
        txtNombres.setMaxWidth(300);

        TextField txtApellidos = new TextField();
        txtApellidos.setPromptText("Apellidos");
        txtApellidos.setMaxWidth(300);

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Nombre de usuario");
        txtUsername.setMaxWidth(300);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Crear contraseña");
        txtPassword.setMaxWidth(300);

        PasswordField txtConfirmar = new PasswordField();
        txtConfirmar.setPromptText("Confirmar contraseña");
        txtConfirmar.setMaxWidth(300);

        Button btnCrear = crearBoton("Crear administrador");

        btnCrear.setOnAction(e -> {

            if (!txtPassword.getText().equals(
                    txtConfirmar.getText())) {

                mostrarError("Las contraseñas no coinciden.");
                return;
            }

            try {
                Usuario administrador = new Usuario();

                administrador.setNombres(txtNombres.getText().trim());
                administrador.setApellidos(txtApellidos.getText().trim());
                administrador.setUsername(txtUsername.getText().trim());
                administrador.setPassword(txtPassword.getText());
                administrador.setRol("Administrador");
                administrador.setActivo(1);

                usuarioService.registrar(administrador);

                mostrarInformacion(
                    "Administrador creado correctamente. "
                    + "Ahora puede iniciar sesión."
                );

                mostrarLogin();

            } catch (RuntimeException ex) {
                mostrarError(
                    "No se pudo crear el administrador: "
                    + ex.getMessage()
                );
            }
        });

        VBox formulario = new VBox(
            13,
            titulo,
            subtitulo,
            txtNombres,
            txtApellidos,
            txtUsername,
            txtPassword,
            txtConfirmar,
            btnCrear
        );

        formulario.setAlignment(Pos.CENTER);
        formulario.setPadding(new Insets(30));
        formulario.setMaxWidth(400);
        formulario.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;"
        );

        setCenter(formulario);
    }

    private Button crearBoton(String texto) {

        Button boton = new Button(texto);

        boton.setMaxWidth(300);
        boton.setPadding(new Insets(12));
        boton.setStyle(
            "-fx-background-color: " + AZUL + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        return boton;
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
