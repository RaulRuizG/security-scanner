package org.example;

public class CabeceraSeguridad {
    private final String nombre;
    private final Severidad severidadSiFalta;
    private final String descripcion;

    public CabeceraSeguridad(String nombre, Severidad severidadSiFalta, String descripcion) {
        this.nombre = nombre;
        this.severidadSiFalta = severidadSiFalta;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public Severidad getSeveridadSiFalta() {
        return severidadSiFalta;
    }

    public String getDescripcion() {
        return descripcion;
    }
}