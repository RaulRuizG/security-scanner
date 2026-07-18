package org.example;

import java.util.regex.Pattern;

public class PatronSecreto {
    private final String nombre;
    private final Pattern patron;

    public PatronSecreto(String nombre, String expresionRegular) {
        this.nombre = nombre;
        this.patron = Pattern.compile(expresionRegular);
    }

    public String getNombre() {
        return nombre;
    }

    public Pattern getPatron() {
        return patron;
    }
}