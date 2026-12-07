package pe.edu.utp.clinicsystem.service;

import pe.edu.utp.clinicsystem.model.Pago;
import pe.edu.utp.clinicsystem.repository.PagoRepository;
import pe.edu.utp.clinicsystem.repository.CitaRepository;

import java.sql.SQLException;
import java.util.List;

public class PagoService {

    private final PagoRepository pagoRepository;
    private final CitaRepository citaRepository;

    public PagoService() {
        this.pagoRepository = new PagoRepository();
        this.citaRepository = new CitaRepository();
    }

    public void registrar(Pago pago) {

        validarPago(pago);

        try {
            if (citaRepository.buscarPorId(pago.getCitaId()) == null) {
                throw new IllegalArgumentException(
                    "La cita seleccionada no existe."
                );
            }

            pagoRepository.guardar(pago);

        } catch (SQLException e) {
            throw new RuntimeException(
                "Error al verificar la cita.", e
            );
        }
    }

    public List<Pago> listar() {
        return pagoRepository.listarTodos();
    }

    public Pago buscarPorId(int id) {
        return pagoRepository.buscarPorId(id);
    }

    public void actualizar(Pago pago) {

        validarPago(pago);

        if (pago.getId() <= 0 ||
            pagoRepository.buscarPorId(pago.getId()) == null) {
            throw new IllegalArgumentException(
                "El pago que desea actualizar no existe."
            );
        }

        try {
            if (citaRepository.buscarPorId(pago.getCitaId()) == null) {
                throw new IllegalArgumentException(
                    "La cita seleccionada no existe."
                );
            }

            pagoRepository.actualizar(pago);

        } catch (SQLException e) {
            throw new RuntimeException(
                "Error al verificar la cita.", e
            );
        }
    }

    public void eliminar(int id) {

        if (pagoRepository.buscarPorId(id) == null) {
            throw new IllegalArgumentException(
                "El pago no existe."
            );
        }

        pagoRepository.eliminar(id);
    }

    private void validarPago(Pago pago) {

        if (pago == null) {
            throw new IllegalArgumentException(
                "El pago no puede estar vacío."
            );
        }

        if (pago.getCitaId() <= 0) {
            throw new IllegalArgumentException(
                "Debe seleccionar una cita."
            );
        }

        if (!Double.isFinite(pago.getMonto()) ||
            pago.getMonto() <= 0) {
            throw new IllegalArgumentException(
                "El monto debe ser mayor que cero."
            );
        }

        if (pago.getMetodoPago() == null ||
            pago.getMetodoPago().isBlank()) {
            throw new IllegalArgumentException(
                "Debe seleccionar un método de pago."
            );
        }

        if (pago.getEstado() == null ||
            pago.getEstado().isBlank()) {
            throw new IllegalArgumentException(
                "Debe seleccionar el estado del pago."
            );
        }
    }
}
