package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;

public class EscanerPuertosTest {

    private ServerSocket servidorAbierto;

    @AfterEach
    void cerrarServidor() throws IOException {
        if (servidorAbierto != null && !servidorAbierto.isClosed()) {
            servidorAbierto.close();
        }
    }

    @Test
    void testDetectaPuertoAbierto() throws IOException {
        servidorAbierto = new ServerSocket(0);
        int puertoAbierto = servidorAbierto.getLocalPort();

        EscanerPuertos escaner = new EscanerPuertos();
        List<Hallazgo> hallazgos = escaner.escanear("localhost", puertoAbierto, puertoAbierto);

        assertEquals(1, hallazgos.size());
        assertEquals("localhost:" + puertoAbierto, hallazgos.get(0).getUbicacion());
    }

    @Test
    void testNoDetectaPuertoCerrado() throws IOException {
        ServerSocket temporal = new ServerSocket(0);
        int puertoLibre = temporal.getLocalPort();
        temporal.close();

        EscanerPuertos escaner = new EscanerPuertos();
        List<Hallazgo> hallazgos = escaner.escanear("localhost", puertoLibre, puertoLibre);

        assertTrue(hallazgos.isEmpty());
    }

    @Test
    void testAsignaSeveridadDePuertoConocido() throws IOException {
        servidorAbierto = new ServerSocket(3306);

        EscanerPuertos escaner = new EscanerPuertos();
        List<Hallazgo> hallazgos = escaner.escanear("localhost", 3306, 3306);

        assertEquals(1, hallazgos.size());
        assertEquals(Severidad.ALTA, hallazgos.get(0).getSeveridad());
        assertTrue(hallazgos.get(0).getTipoProblema().contains("MySQL"));
    }

    @Test
    void testPuertoDesconocidoUsaValoresPorDefecto() throws IOException {
        servidorAbierto = new ServerSocket(0);
        int puertoAbierto = servidorAbierto.getLocalPort();

        EscanerPuertos escaner = new EscanerPuertos();
        List<Hallazgo> hallazgos = escaner.escanear("localhost", puertoAbierto, puertoAbierto);

        assertEquals("Puerto abierto sin catalogar", hallazgos.get(0).getTipoProblema());
        assertEquals(Severidad.BAJA, hallazgos.get(0).getSeveridad());
    }

    @Test
    void testEscaneaRangoDeVariosPuertos() throws IOException {
        servidorAbierto = new ServerSocket(0);
        int puertoAbierto = servidorAbierto.getLocalPort();

        EscanerPuertos escaner = new EscanerPuertos();
        List<Hallazgo> hallazgos = escaner.escanear("localhost", puertoAbierto - 2, puertoAbierto + 2);

        assertEquals(1, hallazgos.size());
    }
}