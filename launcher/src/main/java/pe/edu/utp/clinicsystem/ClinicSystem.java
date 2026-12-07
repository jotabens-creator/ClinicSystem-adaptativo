package pe.edu.utp.clinicsystem;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import pe.edu.utp.clinicsystem.config.ConexionDB;
import pe.edu.utp.clinicsystem.model.Usuario;
import pe.edu.utp.clinicsystem.view.DashboardView;
import pe.edu.utp.clinicsystem.view.LoginView;

public class ClinicSystem extends Application {

    private Stage escenarioPrincipal;

    @Override
    public void start(Stage stage) {

        this.escenarioPrincipal = stage;

        try {
            ConexionDB.inicializarBD();

            escenarioPrincipal.setTitle(
                "CLINICSYSTEM | Sistema de Gestión Clínica"
            );

            escenarioPrincipal.setMinWidth(1050);
            escenarioPrincipal.setMinHeight(700);

            mostrarLogin();

            escenarioPrincipal.show();

        } catch (Exception e) {

            e.printStackTrace();

            javafx.scene.control.Alert alerta =
                new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR
                );

            alerta.setTitle("ClinicSystem");
            alerta.setHeaderText("Error al iniciar el sistema");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();

            escenarioPrincipal.close();
        }
    }

    private void mostrarLogin() {

        LoginView loginView = new LoginView(
            this::mostrarDashboard
        );

        Scene escena = new Scene(loginView, 1280, 800);

        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.centerOnScreen();
    }

    private void mostrarDashboard(Usuario usuario) {

        DashboardView dashboard = new DashboardView(
            usuario,
            accion -> mostrarLogin()
        );

        Scene escena = new Scene(dashboard, 1280, 800);

        escenarioPrincipal.setScene(escena);
        escenarioPrincipal.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
