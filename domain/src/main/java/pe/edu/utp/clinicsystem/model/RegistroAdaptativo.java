package pe.edu.utp.clinicsystem.model;

/**
 * Fila de la tabla {@code adaptive_log}: qué plugin se usó y por qué.
 */
public class RegistroAdaptativo {

    private int id;
    private String fecha;
    private String strategyId;
    private String clase;
    private String lenguaje;
    private String regla;
    private String motivo;
    private int carga;
    private double tasaError;
    private boolean modoPrecision;
    private double tiempoMs;
    private boolean exito;
    private boolean fallback;
    private String mensaje;

    public RegistroAdaptativo() {
    }

    public RegistroAdaptativo(int id, String fecha, String strategyId, String clase,
                              String lenguaje, String regla, String motivo, int carga,
                              double tasaError, boolean modoPrecision, double tiempoMs,
                              boolean exito, boolean fallback, String mensaje) {
        this.id = id;
        this.fecha = fecha;
        this.strategyId = strategyId;
        this.clase = clase;
        this.lenguaje = lenguaje;
        this.regla = regla;
        this.motivo = motivo;
        this.carga = carga;
        this.tasaError = tasaError;
        this.modoPrecision = modoPrecision;
        this.tiempoMs = tiempoMs;
        this.exito = exito;
        this.fallback = fallback;
        this.mensaje = mensaje;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getStrategyId() { return strategyId; }
    public void setStrategyId(String strategyId) { this.strategyId = strategyId; }
    public String getClase() { return clase; }
    public void setClase(String clase) { this.clase = clase; }
    public String getLenguaje() { return lenguaje; }
    public void setLenguaje(String lenguaje) { this.lenguaje = lenguaje; }
    public String getRegla() { return regla; }
    public void setRegla(String regla) { this.regla = regla; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public int getCarga() { return carga; }
    public void setCarga(int carga) { this.carga = carga; }
    public double getTasaError() { return tasaError; }
    public void setTasaError(double tasaError) { this.tasaError = tasaError; }
    public boolean isModoPrecision() { return modoPrecision; }
    public void setModoPrecision(boolean modoPrecision) { this.modoPrecision = modoPrecision; }
    public double getTiempoMs() { return tiempoMs; }
    public void setTiempoMs(double tiempoMs) { this.tiempoMs = tiempoMs; }
    public boolean isExito() { return exito; }
    public void setExito(boolean exito) { this.exito = exito; }
    public boolean isFallback() { return fallback; }
    public void setFallback(boolean fallback) { this.fallback = fallback; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
