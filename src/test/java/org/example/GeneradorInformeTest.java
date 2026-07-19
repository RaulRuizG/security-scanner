package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class GeneradorInformeTest {

    @Test
    void testGeneraElArchivoHTML(@TempDir Path carpetaTemporal) throws IOException {
        Path rutaSalida = carpetaTemporal.resolve("informe.html");
        GeneradorInforme generador = new GeneradorInforme();

        List<Hallazgo> hallazgos = List.of(
                new Hallazgo("Detector de secretos", "A.java:1", "Contraseña", Severidad.ALTA, "det***lle")
        );

        generador.generar("mi-proyecto", LocalDateTime.now(), hallazgos, rutaSalida.toString());

        assertTrue(Files.exists(rutaSalida));
    }

    @Test
    void testElInformeContieneElObjetivo(@TempDir Path carpetaTemporal) throws IOException {
        Path rutaSalida = carpetaTemporal.resolve("informe.html");
        GeneradorInforme generador = new GeneradorInforme();

        generador.generar("proyecto-especifico-xyz", LocalDateTime.now(), List.of(), rutaSalida.toString());

        String contenido = Files.readString(rutaSalida);
        assertTrue(contenido.contains("proyecto-especifico-xyz"));
    }

    @Test
    void testElInformeContieneLosHallazgos(@TempDir Path carpetaTemporal) throws IOException {
        Path rutaSalida = carpetaTemporal.resolve("informe.html");
        GeneradorInforme generador = new GeneradorInforme();

        List<Hallazgo> hallazgos = List.of(
                new Hallazgo("Detector de secretos", "A.java:1", "Contraseña sospechosa", Severidad.ALTA, "detalle-oculto")
        );

        generador.generar("proyecto", LocalDateTime.now(), hallazgos, rutaSalida.toString());

        String contenido = Files.readString(rutaSalida);
        assertTrue(contenido.contains("Contraseña sospechosa"));
        assertTrue(contenido.contains("detalle-oculto"));
    }

    @Test
    void testInformeSinHallazgosNoFalla(@TempDir Path carpetaTemporal) throws IOException {
        Path rutaSalida = carpetaTemporal.resolve("informe.html");
        GeneradorInforme generador = new GeneradorInforme();

        generador.generar("proyecto-limpio", LocalDateTime.now(), List.of(), rutaSalida.toString());

        assertTrue(Files.exists(rutaSalida));
        String contenido = Files.readString(rutaSalida);
        System.out.println(contenido);
        assertTrue(contenido.contains("Total de hallazgos"));
        assertTrue(contenido.contains("<span>0</span>"));
    }
}