package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class EscaneoRepositorioSQLiteTest {

    private EscaneoRepositorioSQLite repositorio;

    @AfterEach
    void limpiar() {
        repositorio = null;
    }

    @Test
    void testGuardarEscaneoDevuelveIdAsignado(@TempDir Path carpetaTemporal) {
        Path baseDatos = carpetaTemporal.resolve("test.db");
        repositorio = new EscaneoRepositorioSQLite(baseDatos.toString());

        List<Hallazgo> hallazgos = List.of(
                new Hallazgo("Detector de secretos", "Main.java:10", "Contraseña", Severidad.ALTA, "det***lle")
        );

        Escaneo escaneo = repositorio.guardarEscaneo(LocalDateTime.now(), "mi-proyecto", hallazgos);

        assertTrue(escaneo.getId() > 0);
        assertEquals("mi-proyecto", escaneo.getObjetivo());
    }

    @Test
    void testListarEscaneosDevuelveLosGuardados(@TempDir Path carpetaTemporal) {
        Path baseDatos = carpetaTemporal.resolve("test.db");
        repositorio = new EscaneoRepositorioSQLite(baseDatos.toString());

        repositorio.guardarEscaneo(LocalDateTime.now(), "proyecto-1", List.of());
        repositorio.guardarEscaneo(LocalDateTime.now(), "proyecto-2", List.of());

        List<Escaneo> escaneos = repositorio.listarEscaneos();

        assertEquals(2, escaneos.size());
    }

    @Test
    void testObtenerHallazgosDeEscaneoDevuelveLosCorrectos(@TempDir Path carpetaTemporal) {
        Path baseDatos = carpetaTemporal.resolve("test.db");
        repositorio = new EscaneoRepositorioSQLite(baseDatos.toString());

        List<Hallazgo> hallazgosOriginales = List.of(
                new Hallazgo("Detector de secretos", "Main.java:10", "Contraseña", Severidad.ALTA, "det***lle"),
                new Hallazgo("Escáner de puertos", "localhost:22", "Puerto abierto: SSH", Severidad.MEDIA, "descripcion")
        );

        Escaneo escaneo = repositorio.guardarEscaneo(LocalDateTime.now(), "mi-proyecto", hallazgosOriginales);

        List<Hallazgo> hallazgosRecuperados = repositorio.obtenerHallazgosDeEscaneo(escaneo.getId());

        assertEquals(2, hallazgosRecuperados.size());
    }

    @Test
    void testHallazgosDeEscaneosDistintosNoSeMezclan(@TempDir Path carpetaTemporal) {
        Path baseDatos = carpetaTemporal.resolve("test.db");
        repositorio = new EscaneoRepositorioSQLite(baseDatos.toString());

        List<Hallazgo> hallazgosEscaneo1 = List.of(
                new Hallazgo("Detector de secretos", "A.java:1", "Contraseña", Severidad.ALTA, "det1")
        );
        List<Hallazgo> hallazgosEscaneo2 = List.of(
                new Hallazgo("Escáner de puertos", "localhost:22", "SSH", Severidad.MEDIA, "det2"),
                new Hallazgo("Escáner de puertos", "localhost:80", "HTTP", Severidad.BAJA, "det3")
        );

        Escaneo escaneo1 = repositorio.guardarEscaneo(LocalDateTime.now(), "proyecto-1", hallazgosEscaneo1);
        Escaneo escaneo2 = repositorio.guardarEscaneo(LocalDateTime.now(), "proyecto-2", hallazgosEscaneo2);

        List<Hallazgo> resultado1 = repositorio.obtenerHallazgosDeEscaneo(escaneo1.getId());
        List<Hallazgo> resultado2 = repositorio.obtenerHallazgosDeEscaneo(escaneo2.getId());

        assertEquals(1, resultado1.size());
        assertEquals(2, resultado2.size());
    }

    @Test
    void testSeveridadSeGuardaYRecuperaCorrectamente(@TempDir Path carpetaTemporal) {
        Path baseDatos = carpetaTemporal.resolve("test.db");
        repositorio = new EscaneoRepositorioSQLite(baseDatos.toString());

        List<Hallazgo> hallazgos = List.of(
                new Hallazgo("Detector de secretos", "A.java:1", "Contraseña", Severidad.ALTA, "detalle")
        );

        Escaneo escaneo = repositorio.guardarEscaneo(LocalDateTime.now(), "proyecto", hallazgos);
        List<Hallazgo> recuperados = repositorio.obtenerHallazgosDeEscaneo(escaneo.getId());

        assertEquals(Severidad.ALTA, recuperados.get(0).getSeveridad());
    }
}