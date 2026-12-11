package cl.duoc.granoorigen.model;

import java.time.LocalDate;
import java.util.List;

public class TuesteFiltro extends LoteTueste {
    public static final List<String> PERFILES = List.of("Claro", "Medio Claro");

    private int nivelAcidez;       // 1 a 10
    private String perfilTueste;   // Claro o Medio Claro
    private boolean notasFlorales;

    public TuesteFiltro(String codigoLote, String variedadGrano, double pesoVerdeKg,
                        MaestroTostador tostador, LocalDate fechaConsumoPreferente,
                        int nivelAcidez, String perfilTueste, boolean notasFlorales) {
        super(codigoLote, variedadGrano, pesoVerdeKg, tostador, fechaConsumoPreferente);
        setNivelAcidez(nivelAcidez);
        setPerfilTueste(perfilTueste);
        this.notasFlorales = notasFlorales;
    }

    public int getNivelAcidez() {
        return nivelAcidez;
    }

    public void setNivelAcidez(int nivelAcidez) {
        if (nivelAcidez < 1 || nivelAcidez > 10) {
            throw new IllegalArgumentException("El nivel de acidez debe estar entre 1 y 10");
        }
        this.nivelAcidez = nivelAcidez;
    }

    public String getPerfilTueste() {
        return perfilTueste;
    }

    public void setPerfilTueste(String perfilTueste) {
        if (perfilTueste == null || !PERFILES.contains(perfilTueste)) {
            throw new IllegalArgumentException("El perfil de tueste debe ser Claro o Medio Claro");
        }
        this.perfilTueste = perfilTueste;
    }

    public boolean isNotasFlorales() {
        return notasFlorales;
    }

    public void setNotasFlorales(boolean notasFlorales) {
        this.notasFlorales = notasFlorales;
    }

    @Override
    public String getTipo() {
        return "FILTRO";
    }

    @Override
    public double calcularPuntajeCalidad() {
        return 80.0 + (0.6 * nivelAcidez) + (notasFlorales ? 2.5 : 0.0);
    }

    @Override
    public String generarFichaCata() {
        return cabeceraFicha()
                + "--- Parámetros de filtro ---\n"
                + "Nivel de acidez: " + nivelAcidez + " / 10\n"
                + "Perfil de tueste: " + perfilTueste + "\n"
                + "Notas florales: " + (notasFlorales ? "Sí" : "No") + "\n"
                + pieFicha();
    }

    @Override
    public String toString() {
        return super.toString() + "TuesteFiltro{" +
                "nivelAcidez=" + nivelAcidez +
                ", perfilTueste='" + perfilTueste + '\'' +
                ", notasFlorales=" + notasFlorales +
                '}';
    }
}
