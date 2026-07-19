package org.example;

import java.time.LocalDateTime;

public class Escaneo {
    private final int id;
    private final LocalDateTime fecha;
    private final String objetivo;

    public Escaneo(int id, LocalDateTime fecha, String objetivo) {
        this.id = id;
        this.fecha = fecha;
        this.objetivo = objetivo;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getObjetivo() {
        return objetivo;
    }

    @Override
    public String toString() {
        return "Escaneo #" + id + " - " + objetivo + " (" + fecha + ")";
    }
}