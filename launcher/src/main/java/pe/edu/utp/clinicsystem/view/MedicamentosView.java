package pe.edu.utp.clinicsystem.view;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import pe.edu.utp.clinicsystem.model.Medicamento;
import pe.edu.utp.clinicsystem.service.MedicamentoService;

public class MedicamentosView extends BorderPane {

    private final MedicamentoService service =
            new MedicamentoService();

    private final TextField nombre = new TextField();
    private final TextField presentacion = new TextField();
    private final TextArea descripcion = new TextArea();

    private final TableView<Medicamento> tabla = new TableView<>();

    public MedicamentosView() {
        construirInterfaz();
        configurarTabla();
        cargarDatos();
    }

    private void construirInterfaz() {

        setPadding(new Insets(25));
        setStyle("-fx-background-color: #F3F6FA;");

        Label titulo = new Label("Medicamentos");

        titulo.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #17365D;"
        );

        Label subtitulo = new Label(
            "Administración del catálogo de medicamentos."
        );

        VBox encabezado = new VBox(7, titulo, subtitulo);
        setTop(encabezado);

        nombre.setPromptText("Nombre del medicamento");
        presentacion.setPromptText("Ejemplo: Tableta, jarabe, cápsula");

        descripcion.setPromptText("Descripción del medicamento");
        descripcion.setWrapText(true);
        descripcion.setPrefRowCount(2);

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
            12,
            new Label("Nombre:"), nombre,
            new Label("Presentación:"), presentacion,
            new Label("Descripción:"), descripcion,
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

    private void configurarTabla() {

        TableColumn<Medicamento, Number> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            d -> new javafx.beans.property.SimpleIntegerProperty(
                d.getValue().getId()
            )
        );

        TableColumn<Medicamento, String> colNombre =
                new TableColumn<>("Nombre");

        colNombre.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNombre()
            )
        );

        TableColumn<Medicamento, String> colPresentacion =
                new TableColumn<>("Presentación");

        colPresentacion.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getPresentacion()
            )
        );

        TableColumn<Medicamento, String> colDescripcion =
                new TableColumn<>("Descripción");

        colDescripcion.setCellValueFactory(
            d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDescripcion()
            )
        );

        tabla.getColumns().addAll(
            colId, colNombre, colPresentacion, colDescripcion
        );

        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        tabla.setPlaceholder(
            new Label("No hay medicamentos registrados.")
        );

        tabla.setOnMouseClicked(e -> {

            if (e.getClickCount() == 2) {
                seleccionar();
            }
        });
    }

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

    private void registrar() {

        try {

            Medicamento medicamento = new Medicamento(
                0,
                nombre.getText().trim(),
                presentacion.getText().trim(),
                descripcion.getText().trim(),
                null
            );

            service.registrar(medicamento);

            mensaje("Medicamento registrado correctamente.");

            limpiar();
            cargarDatos();

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    private void actualizar() {

        Medicamento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            error("Selecciona un medicamento.");
            return;
        }

        try {

            seleccionado.setNombre(nombre.getText().trim());
            seleccionado.setPresentacion(
                presentacion.getText().trim()
            );
            seleccionado.setDescripcion(
                descripcion.getText().trim()
            );

            service.actualizar(seleccionado);

            mensaje("Medicamento actualizado.");

            limpiar();
            cargarDatos();

        } catch (Exception e) {
            error(e.getMessage());
        }
    }

    private void eliminar() {

        Medicamento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            error("Selecciona un medicamento.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Eliminar medicamento");
        alerta.setHeaderText(null);
        alerta.setContentText(
            "¿Deseas eliminar este medicamento?"
        );

        if (alerta.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                service.eliminar(seleccionado.getId());

                mensaje("Medicamento eliminado.");

                limpiar();
                cargarDatos();

            } catch (Exception e) {
                error(e.getMessage());
            }
        }
    }

    private void seleccionar() {

        Medicamento seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado != null) {

            nombre.setText(seleccionado.getNombre());
            presentacion.setText(
                seleccionado.getPresentacion()
            );
            descripcion.setText(
                seleccionado.getDescripcion()
            );
        }
    }

    private void limpiar() {

        nombre.clear();
        presentacion.clear();
        descripcion.clear();

        tabla.getSelectionModel().clearSelection();
    }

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

    private void mensaje(String texto) {

        Alert a = new Alert(Alert.AlertType.INFORMATION);

        a.setTitle("ClinicSystem");
        a.setHeaderText(null);
        a.setContentText(texto);

        a.showAndWait();
    }

    private void error(String texto) {

        Alert a = new Alert(Alert.AlertType.ERROR);

        a.setTitle("Error");
        a.setHeaderText("No se pudo completar la operación");
        a.setContentText(texto);

        a.showAndWait();
    }
}
