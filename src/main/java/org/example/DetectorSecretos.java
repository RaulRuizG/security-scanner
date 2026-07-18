package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.stream.Stream;

public class DetectorSecretos {
    private final List<PatronSecreto> patrones;

    public DetectorSecretos() {
        this.patrones = PatronesConocidos.obtenerTodos();
    }

    public List<Hallazgo> escanear(String rutaBase) throws IOException {
        List<Hallazgo> hallazgos = new ArrayList<>();
        Path base = Path.of(rutaBase);

        try (Stream<Path> archivos = Files.walk(base)) {
            List<Path> archivosDeTexto = archivos
                    .filter(Files::isRegularFile)
                    .filter(this::esArchivoAnalizable)
                    .toList();

            for (Path archivo : archivosDeTexto) {
                hallazgos.addAll(escanearArchivo(archivo));
            }
        }

        return hallazgos;
    }

    private boolean esArchivoAnalizable(Path archivo) {
        String nombre = archivo.toString().toLowerCase();
        return nombre.endsWith(".java")
                || nombre.endsWith(".properties")
                || nombre.endsWith(".xml")
                || nombre.endsWith(".yml")
                || nombre.endsWith(".yaml");
    }

    private List<Hallazgo> escanearArchivo(Path archivo) throws IOException {
        List<Hallazgo> hallazgosDelArchivo = new ArrayList<>();
        List<String> lineas = Files.readAllLines(archivo);

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            int numeroLinea = i + 1;

            for (PatronSecreto patron : patrones) {
                Matcher matcher = patron.getPatron().matcher(linea);
                if (matcher.find()) {
                    hallazgosDelArchivo.add(new Hallazgo(
                            "Detector de secretos",
                            archivo.toString() + ":" + numeroLinea,
                            patron.getNombre(),
                            Severidad.ALTA,
                            ocultarParcialmente(matcher.group())
                    ));
                }
            }
        }

        return hallazgosDelArchivo;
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
}