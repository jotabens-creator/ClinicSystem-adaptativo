package pe.edu.utp.clinicsystem.model;

public class Consulta {

    private int id;
    private int citaId;
    private String motivoConsulta;
    private String sintomas;
    private String diagnostico;
    private String observaciones;
    private String fechaConsulta;

    public Consulta() {
    }

    public Consulta(int id, int citaId, String motivoConsulta,
                    String sintomas, String diagnostico,
                    String observaciones, String fechaConsulta) {

        this.id = id;
        this.citaId = citaId;
        this.motivoConsulta = motivoConsulta;
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
        this.fechaConsulta = fechaConsulta;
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

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getSintomas() {
        return sintomas;
    }

    public void setSintomas(String sintomas) {
        this.sintomas = sintomas;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getFechaConsulta() {
        return fechaConsulta;
    }

    public void setFechaConsulta(String fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }
}
