package org.example;

public class Hallazgo {
    private final String archivo;
    private final int numeroLinea;
    private final String tipoPatron;
    private final String fragmentoOcultado;

    public Hallazgo(String archivo, int numeroLinea, String tipoPatron, String textoEncontrado) {
        this.archivo = archivo;
        this.numeroLinea = numeroLinea;
        this.tipoPatron = tipoPatron;
        this.fragmentoOcultado = ocultarParcialmente(textoEncontrado);
    }

    private String ocultarParcialmente(String texto) {
        int longitud = texto.length();

        if (longitud <= 8) {
            return "*".repeat(longitud);
        }

        String inicio = texto.substring(0, 4);
        String fin = texto.substring(longitud - 4);
        String relleno = "*".repeat(longitud - 8);

        return inicio + relleno + fin;
    }

    public String getArchivo() {
        return archivo;
    }

    public int getNumeroLinea() {
        return numeroLinea;
    }

    public String getTipoPatron() {
        return tipoPatron;
    }

    public String getFragmentoOcultado() {
        return fragmentoOcultado;
    }

    @Override
    public String toString() {
        return "[" + tipoPatron + "] " + archivo + ":" + numeroLinea + " -> " + fragmentoOcultado;
    }
}