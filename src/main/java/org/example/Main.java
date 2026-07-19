package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 5) {
            System.out.println("Uso: java -jar security-scanner.jar <rutaCodigo> <url> <host> <puertoInicial> <puertoFinal> [rutaBaseDatos] [rutaInforme]");
            return;
        }

        String rutaCodigo = args[0];
        String url = args[1];
        String host = args[2];
        int puertoInicial = Integer.parseInt(args[3]);
        int puertoFinal = Integer.parseInt(args[4]);

        String rutaBaseDatos = args.length > 5 ? args[5] : "escaneos.db";
        String rutaInforme = args.length > 6 ? args[6] : "informe.html";

        List<Hallazgo> todosLosHallazgos = new ArrayList<>();

        System.out.println("Ejecutando detector de secretos en: " + rutaCodigo);
        try {
            DetectorSecretos detectorSecretos = new DetectorSecretos();
            todosLosHallazgos.addAll(detectorSecretos.escanear(rutaCodigo));
        } catch (Exception e) {
            System.out.println("Error en el detector de secretos: " + e.getMessage());
        }

        System.out.println("Ejecutando escáner de cabeceras HTTP en: " + url);
        try {
            EscanerCabeceras escanerCabeceras = new EscanerCabeceras();
            todosLosHallazgos.addAll(escanerCabeceras.escanear(url));
        } catch (Exception e) {
            System.out.println("Error en el escáner de cabeceras: " + e.getMessage());
        }

        System.out.println("Ejecutando escáner de puertos en: " + host);
        try {
            EscanerPuertos escanerPuertos = new EscanerPuertos();
            todosLosHallazgos.addAll(escanerPuertos.escanear(host, puertoInicial, puertoFinal));
        } catch (Exception e) {
            System.out.println("Error en el escáner de puertos: " + e.getMessage());
        }

        System.out.println("Total de hallazgos encontrados: " + todosLosHallazgos.size());

        try {
            RepositorioEscaneos repositorio = new EscaneoRepositorioSQLite(rutaBaseDatos);
            Escaneo escaneo = repositorio.guardarEscaneo(LocalDateTime.now(), rutaCodigo, todosLosHallazgos);
            System.out.println("Escaneo guardado con id: " + escaneo.getId());
        } catch (Exception e) {
            System.out.println("Error al guardar en base de datos: " + e.getMessage());
        }

        try {
            GeneradorInforme generador = new GeneradorInforme();
            generador.generar(rutaCodigo, LocalDateTime.now(), todosLosHallazgos, rutaInforme);
            System.out.println("Informe generado en: " + rutaInforme);
        } catch (Exception e) {
            System.out.println("Error al generar el informe: " + e.getMessage());
        }
    }
}