package org.example;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;

public class EscanerCabecerasTest {

    private HttpServer servidor;

    @AfterEach
    void detenerServidor() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void testDetectaCabecerasAusentes() throws IOException, InterruptedException {
        servidor = HttpServer.create(new InetSocketAddress(0), 0);
        servidor.createContext("/", exchange -> {
            exchange.sendResponseHeaders(200, -1);
        });
        servidor.start();

        int puerto = servidor.getAddress().getPort();
        String url = "http://localhost:" + puerto + "/";

        EscanerCabeceras escaner = new EscanerCabeceras();
        List<Hallazgo> hallazgos = escaner.escanear(url);

        assertEquals(6, hallazgos.size());
    }

    @Test
    void testNoDetectaCabecerasQueSiEstanPresentes() throws IOException, InterruptedException {
        servidor = HttpServer.create(new InetSocketAddress(0), 0);
        servidor.createContext("/", exchange -> {
            exchange.getResponseHeaders().add("Strict-Transport-Security", "max-age=31536000");
            exchange.getResponseHeaders().add("Content-Security-Policy", "default-src 'self'");
            exchange.sendResponseHeaders(200, -1);
        });
        servidor.start();

        int puerto = servidor.getAddress().getPort();
        String url = "http://localhost:" + puerto + "/";

        EscanerCabeceras escaner = new EscanerCabeceras();
        List<Hallazgo> hallazgos = escaner.escanear(url);

        assertEquals(4, hallazgos.size());

        boolean faltaHSTS = hallazgos.stream()
                .anyMatch(h -> h.getTipoProblema().contains("Strict-Transport-Security"));
        assertFalse(faltaHSTS);
    }

    @Test
    void testAsignaSeveridadCorrectaSegunCabecera() throws IOException, InterruptedException {
        servidor = HttpServer.create(new InetSocketAddress(0), 0);
        servidor.createContext("/", exchange -> {
            exchange.sendResponseHeaders(200, -1);
        });
        servidor.start();

        int puerto = servidor.getAddress().getPort();
        String url = "http://localhost:" + puerto + "/";

        EscanerCabeceras escaner = new EscanerCabeceras();
        List<Hallazgo> hallazgos = escaner.escanear(url);

        boolean hayAltaPorHSTS = hallazgos.stream()
                .anyMatch(h -> h.getTipoProblema().contains("Strict-Transport-Security")
                        && h.getSeveridad() == Severidad.ALTA);

        assertTrue(hayAltaPorHSTS);
    }
}