package org.example;

import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        GeneradorInforme generador = new GeneradorInforme();

        List<Hallazgo> hallazgosDePrueba = List.of(
                new Hallazgo("Detector de secretos", "Main.java:10", "Contraseña hardcodeada", Severidad.ALTA, "Supe****a123"),
                new Hallazgo("Escáner de puertos", "localhost:22", "Puerto abierto: SSH", Severidad.MEDIA, "Acceso remoto expuesto"),
                new Hallazgo("Escáner de cabeceras HTTP", "https://ejemplo.com", "Cabecera ausente: Referrer-Policy", Severidad.BAJA, "Controla la información de origen enviada")
        );

        generador.generar("mi-proyecto-de-prueba", LocalDateTime.now(), hallazgosDePrueba, "informe-generado.html");

        System.out.println("Informe generado correctamente");
    }
}