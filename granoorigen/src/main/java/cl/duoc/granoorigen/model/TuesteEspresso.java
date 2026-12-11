package cl.duoc.granoorigen.model;

import java.time.LocalDate;

public class TuesteEspresso extends LoteTueste {
    private int porcentajeRobusta;     // 0 a 50
    private int tiempoDesarrolloSeg;   // 15 a 300
    private boolean descafeinadoNatural;

    public TuesteEspresso(String codigoLote, String variedadGrano, double pesoVerdeKg,
                          MaestroTostador tostador, LocalDate fechaConsumoPreferente,
                          int porcentajeRobusta, int tiempoDesarrolloSeg, boolean descafeinadoNatural) {
        super(codigoLote, variedadGrano, pesoVerdeKg, tostador, fechaConsumoPreferente);
        setPorcentajeRobusta(porcentajeRobusta);
        setTiempoDesarrolloSeg(tiempoDesarrolloSeg);
        this.descafeinadoNatural = descafeinadoNatural;
    }

    public int getPorcentajeRobusta() {
        return porcentajeRobusta;
    }

    public void setPorcentajeRobusta(int porcentajeRobusta) {
        if (porcentajeRobusta < 0 || porcentajeRobusta > 50) {
            throw new IllegalArgumentException("El porcentaje de robusta debe estar entre 0 y 50");
        }
        this.porcentajeRobusta = porcentajeRobusta;
    }

    public int getTiempoDesarrolloSeg() {
        return tiempoDesarrolloSeg;
    }

    public void setTiempoDesarrolloSeg(int tiempoDesarrolloSeg) {
        if (tiempoDesarrolloSeg < 15 || tiempoDesarrolloSeg > 300) {
            throw new IllegalArgumentException("El tiempo de desarrollo debe estar entre 15 y 300 segundos");
        }
        this.tiempoDesarrolloSeg = tiempoDesarrolloSeg;
    }

    public boolean isDescafeinadoNatural() {
        return descafeinadoNatural;
    }

    public void setDescafeinadoNatural(boolean descafeinadoNatural) {
        this.descafeinadoNatural = descafeinadoNatural;
    }

    @Override
    public String getTipo() {
        return "ESPRESSO";
    }

    @Override
    public double calcularPuntajeCalidad() {
        boolean bono = tiempoDesarrolloSeg >= 60 && tiempoDesarrolloSeg <= 90;
        return 84.0 - (0.15 * porcentajeRobusta) + (bono ? 1.5 : 0.0);
    }

    @Override
    public String generarFichaCata() {
        return cabeceraFicha()
                + "--- Parámetros de espresso ---\n"
                + "Robusta: " + porcentajeRobusta + " %\n"
                + "Tiempo de desarrollo: " + tiempoDesarrolloSeg + " s\n"
                + "Descafeinado natural: " + (descafeinadoNatural ? "Sí" : "No") + "\n"
                + pieFicha();
    }

    @Override
    public String toString() {
        return super.toString() + "TuesteEspresso{" +
                "porcentajeRobusta=" + porcentajeRobusta +
                ", tiempoDesarrolloSeg=" + tiempoDesarrolloSeg +
                ", descafeinadoNatural=" + descafeinadoNatural +
                '}';
    }
}
