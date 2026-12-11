package cl.duoc.granoorigen.model;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

public abstract class LoteTueste implements Catable {
    public static final Pattern FORMATO_CODIGO = Pattern.compile("^CAF-[A-Z]{2}-\\d{4}$");
    public static final double PESO_MIN = 1.0;
    public static final double PESO_MAX = 150.0;
    public static final double PUNTAJE_EXPORTACION = 85.0;

    // Estados en orden (lista cerrada) y su texto para mostrar
    public static final List<String> ESTADOS = List.of("RECEPCION_VERDE", "EN_TOSTADORA", "EN_REPOSO", "EMPAQUETADO");
    public static final List<String> ETIQUETAS_ESTADO = List.of("Recepción en Verde", "En Tostadora", "En Reposo", "Empaquetado");

    protected final String codigoLote;      // inmutable
    protected String variedadGrano;
    protected double pesoVerdeKg;
    protected String estado;
    protected MaestroTostador tostador;
    protected LocalDate fechaConsumoPreferente;

    public LoteTueste(String codigoLote, String variedadGrano, double pesoVerdeKg,
                      MaestroTostador tostador, LocalDate fechaConsumoPreferente) {
        if (codigoLote == null || !FORMATO_CODIGO.matcher(codigoLote).matches()) {
            throw new IllegalArgumentException("El código debe tener el formato CAF-XX-0000 (dos letras mayúsculas y cuatro dígitos)");
        }
        this.codigoLote = codigoLote;
        setVariedadGrano(variedadGrano);
        setPesoVerdeKg(pesoVerdeKg);
        setTostador(tostador);
        setFechaConsumoPreferente(fechaConsumoPreferente);
        this.estado = ESTADOS.get(0); // estado inicial obligatorio
    }

    public abstract double calcularPuntajeCalidad();

    public abstract String getTipo();

    @Override
    public boolean esAptoExportacion() {
        return calcularPuntajeCalidad() >= PUNTAJE_EXPORTACION;
    }

    public void avanzarEstado() {
        int i = ESTADOS.indexOf(estado);
        if (i == ESTADOS.size() - 1) {
            throw new IllegalStateException("El lote ya está en la última etapa (Empaquetado)");
        }
        estado = ESTADOS.get(i + 1);
    }

    protected String cabeceraFicha() {
        return "===== FICHA DE CATA - GranoOrigen Roasters =====\n"
                + "Lote: " + codigoLote + " (" + getTipo() + ")\n"
                + "Variedad: " + variedadGrano + "\n"
                + String.format("Peso verde: %.1f kg%n", pesoVerdeKg)
                + "Maestro tostador: " + tostador.getNombreCompleto()
                + " (Q Grader: " + (tostador.isCertificacionQGrader() ? "Sí" : "No") + ")\n"
                + "Etapa actual: " + getEstadoEtiqueta() + "\n"
                + "Consumo preferente: " + fechaConsumoPreferente + "\n";
    }

    protected String pieFicha() {
        return String.format("Puntaje sensorial: %.1f / 100%n", calcularPuntajeCalidad())
                + "Certificación: " + (esAptoExportacion() ? "APTO PARA EXPORTACIÓN" : "NO APTO PARA EXPORTACIÓN");
    }

    // ---- getters usados por la tabla (PropertyValueFactory) ----
    public String getPuntajeTexto() {
        return String.format("%.1f", calcularPuntajeCalidad());
    }

    public String getAptoExportacion() {
        return esAptoExportacion() ? "Apto" : "No apto";
    }

    public String getNombreTostador() {
        return tostador.getNombreCompleto();
    }

    public String getCodigoLote() {
        return codigoLote;
    }

    public String getVariedadGrano() {
        return variedadGrano;
    }

    public void setVariedadGrano(String variedadGrano) {
        if (variedadGrano == null || variedadGrano.isBlank()) {
            throw new IllegalArgumentException("La variedad de grano es obligatoria");
        }
        this.variedadGrano = variedadGrano.trim();
    }

    public double getPesoVerdeKg() {
        return pesoVerdeKg;
    }

    public void setPesoVerdeKg(double pesoVerdeKg) {
        if (!(pesoVerdeKg >= PESO_MIN && pesoVerdeKg <= PESO_MAX)) {
            throw new IllegalArgumentException("El peso verde debe estar entre 1,0 y 150,0 kg");
        }
        this.pesoVerdeKg = pesoVerdeKg;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado no válido");
        }
        this.estado = estado;
    }

    public String getEstadoEtiqueta() {
        return ETIQUETAS_ESTADO.get(ESTADOS.indexOf(estado));
    }

    public MaestroTostador getTostador() {
        return tostador;
    }

    public void setTostador(MaestroTostador tostador) {
        if (tostador == null) {
            throw new IllegalArgumentException("El maestro tostador es obligatorio");
        }
        this.tostador = tostador;
    }

    public LocalDate getFechaConsumoPreferente() {
        return fechaConsumoPreferente;
    }

    public void setFechaConsumoPreferente(LocalDate fechaConsumoPreferente) {
        if (fechaConsumoPreferente == null) {
            throw new IllegalArgumentException("La fecha de consumo preferente es obligatoria");
        }
        this.fechaConsumoPreferente = fechaConsumoPreferente;
    }

    @Override
    public String toString() {
        return "LoteTueste{" +
                "codigoLote='" + codigoLote + '\'' +
                ", variedadGrano='" + variedadGrano + '\'' +
                ", pesoVerdeKg=" + pesoVerdeKg +
                ", estado=" + estado +
                ", tostador=" + tostador.getNombreCompleto() +
                ", fechaConsumoPreferente=" + fechaConsumoPreferente +
                '}';
    }
}
