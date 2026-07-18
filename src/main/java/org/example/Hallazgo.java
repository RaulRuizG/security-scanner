package org.example;

public class Hallazgo {
    private final String origen;
    private final String ubicacion;
    private final String tipoProblema;
    private final Severidad severidad;
    private final String detalle;

    public Hallazgo(String origen, String ubicacion, String tipoProblema, Severidad severidad, String detalle) {
        this.origen = origen;
        this.ubicacion = ubicacion;
        this.tipoProblema = tipoProblema;
        this.severidad = severidad;
        this.detalle = detalle;
    }

    public String getOrigen() {
        return origen;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public String getTipoProblema() {
        return tipoProblema;
    }

    public Severidad getSeveridad() {
        return severidad;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public String toString() {
        return "[" + severidad + "] " + origen + " - " + tipoProblema + " (" + ubicacion + "): " + detalle;
    }
}