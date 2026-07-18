package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DetectorSecretosTest {

    @Test
    void testDetectaContraseñaHardcodeada(@TempDir Path carpetaTemporal) throws IOException {
        Path archivo = carpetaTemporal.resolve("Ejemplo.java");
        Files.writeString(archivo, "String password = \"SuperSecreta123\";");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        assertEquals(1, hallazgos.size());
        assertEquals("Posible contraseña hardcodeada", hallazgos.get(0).getTipoProblema());
    }

    @Test
    void testNoDetectaNadaEnCodigoLimpio(@TempDir Path carpetaTemporal) throws IOException {
        Path archivo = carpetaTemporal.resolve("Ejemplo.java");
        Files.writeString(archivo, "int contador = 0;\nSystem.out.println(contador);");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        assertTrue(hallazgos.isEmpty());
    }

    @Test
    void testDetectaEnVariosArchivosDeSubcarpetas(@TempDir Path carpetaTemporal) throws IOException {
        Path subcarpeta = carpetaTemporal.resolve("subpaquete");
        Files.createDirectory(subcarpeta);

        Files.writeString(carpetaTemporal.resolve("A.java"), "String pwd = \"Abcdefgh12345\";");
        Files.writeString(subcarpeta.resolve("B.java"), "String token = \"xyzTOKEN9876543210\";");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        assertEquals(2, hallazgos.size());
    }

    @Test
    void testOcultaElSecretoEnElInforme(@TempDir Path carpetaTemporal) throws IOException {
        Path archivo = carpetaTemporal.resolve("Ejemplo.java");
        Files.writeString(archivo, "String password = \"SuperSecreta123\";");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        String detalle = hallazgos.get(0).getDetalle();
        assertFalse(detalle.contains("SuperSecreta123"));
        assertTrue(detalle.contains("*"));
    }

    @Test
    void testIgnoraArchivosNoAnalizables(@TempDir Path carpetaTemporal) throws IOException {
        Files.writeString(carpetaTemporal.resolve("imagen.png"), "password = \"esto no debería analizarse\"");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        assertTrue(hallazgos.isEmpty());
    }

    @Test
    void testAsignaOrigenYSeveridadCorrectos(@TempDir Path carpetaTemporal) throws IOException {
        Path archivo = carpetaTemporal.resolve("Ejemplo.java");
        Files.writeString(archivo, "String password = \"SuperSecreta123\";");

        DetectorSecretos detector = new DetectorSecretos();
        List<Hallazgo> hallazgos = detector.escanear(carpetaTemporal.toString());

        assertEquals("Detector de secretos", hallazgos.get(0).getOrigen());
        assertEquals(Severidad.ALTA, hallazgos.get(0).getSeveridad());
    }
}