package pe.edu.utp.clinicsystem.model;

public class Pago {

    private int id;
    private int citaId;
    private double monto;
    private String metodoPago;
    private String estado;
    private String referencia;
    private String fechaPago;

    public Pago() {
    }

    public Pago(int id, int citaId, double monto,
                String metodoPago, String estado,
                String referencia, String fechaPago) {
        this.id = id;
        this.citaId = citaId;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.estado = estado;
        this.referencia = referencia;
        this.fechaPago = fechaPago;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCitaId() {
        return citaId;
    }

    public void setCitaId(int citaId) {
        this.citaId = citaId;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(String fechaPago) {
        this.fechaPago = fechaPago;
    }
}
