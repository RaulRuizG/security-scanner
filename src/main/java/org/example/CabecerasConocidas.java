package org.example;

import java.util.List;

public class CabecerasConocidas {

    public static List<CabeceraSeguridad> obtenerTodas() {
        return List.of(
                new CabeceraSeguridad("Strict-Transport-Security", Severidad.ALTA,
                        "Obliga al navegador a usar siempre HTTPS con este sitio"),

                new CabeceraSeguridad("Content-Security-Policy", Severidad.ALTA,
                        "Restringe desde dónde se puede cargar contenido, mitigando ataques XSS"),

                new CabeceraSeguridad("X-Frame-Options", Severidad.MEDIA,
                        "Evita que el sitio se cargue dentro de un iframe ajeno (clickjacking)"),

                new CabeceraSeguridad("X-Content-Type-Options", Severidad.MEDIA,
                        "Evita que el navegador adivine el tipo de contenido de un archivo"),

                new CabeceraSeguridad("Referrer-Policy", Severidad.BAJA,
                        "Controla qué información de origen se envía al navegar a otro sitio"),

                new CabeceraSeguridad("Permissions-Policy", Severidad.BAJA,
                        "Restringe el acceso a funciones del navegador (cámara, micrófono, ubicación...)")
        );
    }
}