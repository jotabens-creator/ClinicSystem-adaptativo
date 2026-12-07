package pe.edu.utp.clinicsystem.view;

import pe.edu.utp.clinicsystem.model.Pago;
import pe.edu.utp.clinicsystem.model.Cita;
import pe.edu.utp.clinicsystem.service.PagoService;
import pe.edu.utp.clinicsystem.service.CitaService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class PagosView extends BorderPane {

    private final PagoService pagoService = new PagoService();
    private final CitaService citaService = new CitaService();

    private final ComboBox<Cita> cbCitas = new ComboBox<>();
    private final TextField txtMonto = new TextField();
    private final ComboBox<String> cbMetodo = new ComboBox<>();
    private final ComboBox<String> cbEstado = new ComboBox<>();
    private final TextField txtReferencia = new TextField();

    private final TableView<Pago> tabla = new TableView<>();
    private final ObservableList<Pago> listaPagos =
            FXCollections.observableArrayList();

    private Pago pagoSeleccionado;

    public PagosView() {
        construirInterfaz();
        configurarTabla();
        cargarCitas();
        cargarPagos();
    }

    private void construirInterfaz() {

        setPadding(new Insets(20));

        Label titulo = new Label("GESTIÓN DE PAGOS");
        titulo.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        Label lblCita = new Label("Cita:");
        Label lblMonto = new Label("Monto (S/):");
        Label lblMetodo = new Label("Método de pago:");
        Label lblEstado = new Label("Estado:");
        Label lblReferencia = new Label("Referencia:");

        cbCitas.setPromptText("Seleccione una cita");
        cbCitas.setPrefWidth(250);

        cbMetodo.getItems().addAll(
            "Efectivo",
            "Tarjeta",
            "Transferencia",
            "Yape",
            "Plin"
        );
        cbMetodo.setPromptText("Seleccione método");

        cbEstado.getItems().addAll(
            "Pagado",
            "Pendiente",
            "Anulado"
        );
        cbEstado.setValue("Pagado");

        txtMonto.setPromptText("Ejemplo: 50.00");
        txtReferencia.setPromptText("Número de operación (opcional)");

        GridPane formulario = new GridPane();
        formulario.setHgap(15);
        formulario.setVgap(12);
        formulario.setPadding(new Insets(20));

        formulario.add(lblCita, 0, 0);
        formulario.add(cbCitas, 1, 0);

        formulario.add(lblMonto, 2, 0);
        formulario.add(txtMonto, 3, 0);

        formulario.add(lblMetodo, 0, 1);
        formulario.add(cbMetodo, 1, 1);

        formulario.add(lblEstado, 2, 1);
        formulario.add(cbEstado, 3, 1);

        formulario.add(lblReferencia, 0, 2);
        formulario.add(txtReferencia, 1, 2, 3, 1);

        Button btnGuardar = new Button("Registrar pago");
        Button btnActualizar = new Button("Actualizar");
        Button btnEliminar = new Button("Eliminar");
        Button btnLimpiar = new Button("Limpiar");

        btnGuardar.setOnAction(e -> registrarPago());
        btnActualizar.setOnAction(e -> actualizarPago());
        btnEliminar.setOnAction(e -> eliminarPago());
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        HBox botones = new HBox(
            10,
            btnGuardar,
            btnActualizar,
            btnEliminar,
            btnLimpiar
        );

        botones.setPadding(new Insets(10));

        VBox superior = new VBox(
            15,
            titulo,
            formulario,
            botones
        );

        setTop(superior);
        setCenter(tabla);
    }

    private void configurarTabla() {

        TableColumn<Pago, Integer> colId =
                new TableColumn<>("ID");

        colId.setCellValueFactory(
            new PropertyValueFactory<>("id")
        );

        TableColumn<Pago, Integer> colCita =
                new TableColumn<>("ID Cita");

        colCita.setCellValueFactory(
            new PropertyValueFactory<>("citaId")
        );

        TableColumn<Pago, Double> colMonto =
                new TableColumn<>("Monto");

        colMonto.setCellValueFactory(
            new PropertyValueFactory<>("monto")
        );

        TableColumn<Pago, String> colMetodo =
                new TableColumn<>("Método");

        colMetodo.setCellValueFactory(
            new PropertyValueFactory<>("metodoPago")
        );

        TableColumn<Pago, String> colEstado =
                new TableColumn<>("Estado");

        colEstado.setCellValueFactory(
            new PropertyValueFactory<>("estado")
        );

        TableColumn<Pago, String> colReferencia =
                new TableColumn<>("Referencia");

        colReferencia.setCellValueFactory(
            new PropertyValueFactory<>("referencia")
        );

        TableColumn<Pago, String> colFecha =
                new TableColumn<>("Fecha de pago");

        colFecha.setCellValueFactory(
            new PropertyValueFactory<>("fechaPago")
        );

        tabla.getColumns().addAll(
            colId,
            colCita,
            colMonto,
            colMetodo,
            colEstado,
            colReferencia,
            colFecha
        );

        tabla.setItems(listaPagos);
        tabla.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        tabla.getSelectionModel()
             .selectedItemProperty()
             .addListener((obs, anterior, seleccionado) -> {
                 if (seleccionado != null) {
                     seleccionarPago(seleccionado);
                 }
             });
    }

    private void cargarCitas() {

        try {
            cbCitas.getItems().setAll(citaService.listar());

            cbCitas.setCellFactory(param ->
                new ListCell<>() {
                    @Override
                    protected void updateItem(Cita cita, boolean empty) {
                        super.updateItem(cita, empty);

                        if (empty || cita == null) {
                            setText(null);
                        } else {
                            setText("Cita #" + cita.getId());
                        }
                    }
                }
            );

            cbCitas.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Cita cita, boolean empty) {
                    super.updateItem(cita, empty);

                    if (empty || cita == null) {
                        setText("Seleccione una cita");
                    } else {
                        setText("Cita #" + cita.getId());
                    }
                }
            });

        } catch (Exception e) {
            mostrarError("No se pudieron cargar las citas: " + e.getMessage());
        }
    }

    private void cargarPagos() {

        try {
            listaPagos.setAll(pagoService.listar());
        } catch (Exception e) {
            mostrarError("No se pudieron cargar los pagos: " + e.getMessage());
        }
    }

    private void registrarPago() {

        try {
            Cita cita = cbCitas.getValue();

            if (cita == null) {
                mostrarError("Debe seleccionar una cita.");
                return;
            }

            Pago pago = new Pago(
                0,
                cita.getId(),
                Double.parseDouble(txtMonto.getText().trim()),
                cbMetodo.getValue(),
                cbEstado.getValue(),
                txtReferencia.getText().trim(),
                null
            );

            pagoService.registrar(pago);

            mostrarMensaje("Pago registrado correctamente.");
            limpiarFormulario();
            cargarPagos();

        } catch (NumberFormatException e) {
            mostrarError("Ingrese un monto válido.");
        } catch (Exception e) {
            mostrarError("Error al registrar el pago: " + e.getMessage());
        }
    }

    private void actualizarPago() {

        try {
            if (pagoSeleccionado == null) {
                mostrarError("Seleccione un pago de la tabla.");
                return;
            }

            Cita cita = cbCitas.getValue();

            if (cita == null) {
                mostrarError("Debe seleccionar una cita.");
                return;
            }

            Pago pago = new Pago(
                pagoSeleccionado.getId(),
                cita.getId(),
                Double.parseDouble(txtMonto.getText().trim()),
                cbMetodo.getValue(),
                cbEstado.getValue(),
                txtReferencia.getText().trim(),
                pagoSeleccionado.getFechaPago()
            );

            pagoService.actualizar(pago);

            mostrarMensaje("Pago actualizado correctamente.");
            limpiarFormulario();
            cargarPagos();

        } catch (NumberFormatException e) {
            mostrarError("Ingrese un monto válido.");
        } catch (Exception e) {
            mostrarError("Error al actualizar: " + e.getMessage());
        }
    }

    private void eliminarPago() {

        try {
            if (pagoSeleccionado == null) {
                mostrarError("Seleccione un pago de la tabla.");
                return;
            }

            Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
            );

            confirmacion.setTitle("Eliminar pago");
            confirmacion.setHeaderText("¿Desea eliminar este pago?");
            confirmacion.setContentText(
                "Esta acción no se puede deshacer."
            );

            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                    != ButtonType.OK) {
                return;
            }

            pagoService.eliminar(pagoSeleccionado.getId());

            mostrarMensaje("Pago eliminado correctamente.");
            limpiarFormulario();
            cargarPagos();

        } catch (Exception e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }

    private void seleccionarPago(Pago pago) {

        pagoSeleccionado = pago;

        txtMonto.setText(String.valueOf(pago.getMonto()));
        cbMetodo.setValue(pago.getMetodoPago());
        cbEstado.setValue(pago.getEstado());
        txtReferencia.setText(pago.getReferencia());

        for (Cita cita : cbCitas.getItems()) {
            if (cita.getId() == pago.getCitaId()) {
                cbCitas.setValue(cita);
                break;
            }
        }
    }

    private void limpiarFormulario() {

        pagoSeleccionado = null;

        cbCitas.setValue(null);
        txtMonto.clear();
        cbMetodo.setValue(null);
        cbEstado.setValue("Pagado");
        txtReferencia.clear();

        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("ClinicSystem");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Operación no realizada");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
