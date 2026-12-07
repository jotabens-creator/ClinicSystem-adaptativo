package pe.edu.utp.clinicsystem.view;

import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import pe.edu.utp.clinicsystem.model.Usuario;

public class DashboardView extends BorderPane {

    private static final String AZUL = "#17365D";
    private static final String FONDO = "#F3F6FA";

    private final Usuario usuario;
    private final Consumer<String> cerrarSesion;

    private VBox menuLateral;
    private Label lblUsuario;
    private Label lblRol;

    public DashboardView(Usuario usuario, Consumer<String> cerrarSesion) {

        this.usuario = usuario;
        this.cerrarSesion = cerrarSesion;

        setStyle("-fx-background-color: " + FONDO + ";");

        crearMenuLateral();
        mostrarInicio();
    }

    private void crearMenuLateral() {

        menuLateral = new VBox(12);
        menuLateral.setPadding(new Insets(25, 15, 20, 15));
        menuLateral.setPrefWidth(230);
        menuLateral.setStyle(
            "-fx-background-color: " + AZUL + ";"
        );

        Label titulo = new Label("CLINICSYSTEM");
        titulo.setStyle(
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label subtitulo = new Label("Sistema de gestión clínica");
        subtitulo.setStyle(
            "-fx-text-fill: #DCE6F1;" +
            "-fx-font-size: 11px;"
        );

        lblUsuario = new Label(
            usuario.getNombres() + " " + usuario.getApellidos()
        );

        lblUsuario.setWrapText(true);
        lblUsuario.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        lblRol = new Label("Rol: " + usuario.getRol());
        lblRol.setStyle(
            "-fx-text-fill: #DCE6F1;" +
            "-fx-font-size: 12px;"
        );

        VBox datosUsuario = new VBox(5, lblUsuario, lblRol);
        datosUsuario.setPadding(new Insets(15, 0, 15, 0));

        Label lblModulos = new Label("MENÚ PRINCIPAL");
        lblModulos.setStyle(
            "-fx-text-fill: #AFC5DC;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        menuLateral.getChildren().addAll(
            titulo,
            subtitulo,
            datosUsuario,
            lblModulos
        );

        for (String modulo : obtenerModulosPermitidos()) {
            Button boton = crearBotonMenu(modulo);
            menuLateral.getChildren().add(boton);
        }

        javafx.scene.layout.Region espacio = new javafx.scene.layout.Region();
        VBox.setVgrow(espacio, javafx.scene.layout.Priority.ALWAYS);

        Button btnCerrarSesion = new Button("Cerrar sesión");
        btnCerrarSesion.setMaxWidth(Double.MAX_VALUE);
        btnCerrarSesion.setStyle(
            "-fx-background-color: #A93226;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11;" +
            "-fx-cursor: hand;"
        );

        btnCerrarSesion.setOnAction(e -> {
            if (cerrarSesion != null) {
                cerrarSesion.accept("cerrar");
            }
        });

        menuLateral.getChildren().addAll(
            espacio,
            btnCerrarSesion
        );

        setLeft(menuLateral);
    }

    private List<String> obtenerModulosPermitidos() {

        return switch (usuario.getRol()) {

            case "Administrador" -> List.of(
                "Dashboard",
                "Pacientes",
                "Médicos",
                "Especialidades",
                "Citas",
                "Consultas",
                "Medicamentos",
                "Tratamientos",
                "Pagos",
                "Cola adaptable",
                "Usuarios"
            );

            case "Medico" -> List.of(
                "Dashboard",
                "Pacientes",
                "Citas",
                "Consultas",
                "Medicamentos",
                "Tratamientos",
                "Cola adaptable"
            );

            case "Recepcionista" -> List.of(
                "Dashboard",
                "Pacientes",
                "Médicos",
                "Especialidades",
                "Citas",
                "Cola adaptable",
                "Pagos"
            );

            default -> List.of("Dashboard");
        };
    }

    private Button crearBotonMenu(String modulo) {

        Button boton = new Button(modulo);

        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setAlignment(Pos.CENTER_LEFT);

        boton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 10 12 10 12;" +
            "-fx-cursor: hand;"
        );

        boton.setOnMouseEntered(e ->
            boton.setStyle(
                "-fx-background-color: #31577F;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 10 12 10 12;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
            )
        );

        boton.setOnMouseExited(e ->
            boton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 10 12 10 12;" +
                "-fx-cursor: hand;"
            )
        );

        boton.setOnAction(e -> abrirModulo(modulo));

        return boton;
    }

    private void abrirModulo(String modulo) {

        // Verificación adicional de permisos.
        if (!obtenerModulosPermitidos().contains(modulo)) {
            mostrarAccesoDenegado();
            return;
        }

        switch (modulo) {

            case "Dashboard" ->
                mostrarInicio();

            case "Pacientes" ->
                setCenter(new PacientesView());

            case "Médicos" ->
                setCenter(new MedicosView());

            case "Especialidades" ->
                setCenter(new EspecialidadesView());

            case "Citas" ->
                setCenter(new CitasView());

            case "Consultas" ->
                setCenter(new ConsultasView());

            case "Medicamentos" ->
                setCenter(new MedicamentosView());

            case "Tratamientos" ->
                setCenter(new TratamientosView());

            case "Pagos" ->
                setCenter(new PagosView());

            case "Cola adaptable" ->
                setCenter(new ColaAtencionView());

            case "Usuarios" ->
                setCenter(new UsuariosView());

            default ->
                mostrarInicio();
        }
    }

    private void mostrarInicio() {

        Label titulo = new Label("Bienvenido a ClinicSystem");

        titulo.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + AZUL + ";"
        );

        Label mensaje = new Label(
            "Hola, " + usuario.getNombres() + ".\n"
            + "Has iniciado sesión correctamente."
        );

        mensaje.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-text-fill: #526579;"
        );

        Label informacion = new Label(
            "Utiliza el menú lateral para acceder a los módulos "
            + "disponibles según tu rol."
        );

        informacion.setWrapText(true);
        informacion.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #526579;"
        );

        VBox contenido = new VBox(
            18,
            titulo,
            mensaje,
            informacion
        );

        contenido.setPadding(new Insets(45));
        contenido.setAlignment(Pos.TOP_LEFT);

        setCenter(contenido);
    }

    private void mostrarAccesoDenegado() {

        Label mensaje = new Label(
            "No tienes permiso para acceder a este módulo."
        );

        mensaje.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-text-fill: #A93226;"
        );

        setCenter(mensaje);
    }
}
