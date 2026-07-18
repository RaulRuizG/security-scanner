package org.example;

import java.util.List;

public class PatronesConocidos {

    public static List<PatronSecreto> obtenerTodos() {
        return List.of(
                new PatronSecreto("Posible contraseña hardcodeada",
                        "(password|pwd|pass)\\s*=\\s*\"[^\"]+\""),

                new PatronSecreto("Posible API Key de AWS",
                        "AKIA[0-9A-Z]{16}"),

                new PatronSecreto("Cadena de conexión con credenciales",
                        "jdbc:\\w+://\\w+:\\S+@"),

                new PatronSecreto("Posible token o API Key genérica",
                        "(api[_-]?key|token|secret)\\s*=\\s*\"[^\"]{16,}\"")
        );
    }
}