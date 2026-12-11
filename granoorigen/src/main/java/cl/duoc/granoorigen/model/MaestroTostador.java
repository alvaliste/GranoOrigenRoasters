package cl.duoc.granoorigen.model;

import java.util.ArrayList;

public class MaestroTostador {
    private String codigoTostador;
    private String nombreCompleto;
    private boolean certificacionQGrader;
    private ArrayList<LoteTueste> lotesSupervisados = new ArrayList<>();

    public MaestroTostador() {
    }

    public MaestroTostador(String codigoTostador, String nombreCompleto, boolean certificacionQGrader) {
        if (codigoTostador == null || codigoTostador.isBlank()) {
            throw new IllegalArgumentException("El código del tostador es obligatorio");
        }
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del tostador es obligatorio");
        }
        this.codigoTostador = codigoTostador.trim();
        this.nombreCompleto = nombreCompleto.trim();
        this.certificacionQGrader = certificacionQGrader;
    }

    /** Relación uno a muchos: el maestro tostador supervisa varios lotes. */
    public void agregarLote(LoteTueste lote) {
        if (lote != null && !lotesSupervisados.contains(lote)) {
            lotesSupervisados.add(lote);
        }
    }

    public String getCodigoTostador() {
        return codigoTostador;
    }

    public void setCodigoTostador(String codigoTostador) {
        this.codigoTostador = codigoTostador;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public boolean isCertificacionQGrader() {
        return certificacionQGrader;
    }

    public void setCertificacionQGrader(boolean certificacionQGrader) {
        this.certificacionQGrader = certificacionQGrader;
    }

    public ArrayList<LoteTueste> getLotesSupervisados() {
        return lotesSupervisados;
    }

    public void setLotesSupervisados(ArrayList<LoteTueste> lotesSupervisados) {
        this.lotesSupervisados = lotesSupervisados;
    }

    @Override
    public String toString() {
        return codigoTostador + " - " + nombreCompleto;
    }
}
