package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class EscanerCabeceras {
    private final HttpClient cliente;

    public EscanerCabeceras() {
        this.cliente = HttpClient.newHttpClient();
    }

    public List<Hallazgo> escanear(String url) throws IOException, InterruptedException {
        List<Hallazgo> hallazgos = new ArrayList<>();

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<Void> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.discarding());

        for (CabeceraSeguridad cabecera : CabecerasConocidas.obtenerTodas()) {
            boolean presente = respuesta.headers().firstValue(cabecera.getNombre()).isPresent();

            if (!presente) {
                hallazgos.add(new Hallazgo(
                        "Escáner de cabeceras HTTP",
                        url,
                        "Cabecera ausente: " + cabecera.getNombre(),
                        cabecera.getSeveridadSiFalta(),
                        cabecera.getDescripcion()
                ));
            }
        }

        return hallazgos;
    }
}