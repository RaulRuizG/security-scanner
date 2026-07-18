package org.example;

public class PuertoConocido {
    private final int numero;
    private final String servicio;
    private final Severidad severidad;
    private final String descripcion;

    public PuertoConocido(int numero, String servicio, Severidad severidad, String descripcion) {
        this.numero = numero;
        this.servicio = servicio;
        this.severidad = severidad;
        this.descripcion = descripcion;
    }

    public int getNumero() {
        return numero;
    }

    public String getServicio() {
        return servicio;
    }

    public Severidad getSeveridad() {
        return severidad;
    }

    public String getDescripcion() {
        return descripcion;
    }
}