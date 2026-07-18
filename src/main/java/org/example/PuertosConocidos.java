package org.example;

import java.util.List;
import java.util.Optional;

public class PuertosConocidos {

    private static final List<PuertoConocido> PUERTOS = List.of(
            new PuertoConocido(21, "FTP", Severidad.ALTA,
                    "Protocolo de transferencia de archivos sin cifrar, credenciales viajan en texto plano"),

            new PuertoConocido(22, "SSH", Severidad.MEDIA,
                    "Acceso remoto seguro, pero expuesto públicamente aumenta la superficie de ataque"),

            new PuertoConocido(23, "Telnet", Severidad.ALTA,
                    "Protocolo de acceso remoto obsoleto y sin cifrar, muy inseguro"),

            new PuertoConocido(80, "HTTP", Severidad.BAJA,
                    "Tráfico web sin cifrar"),

            new PuertoConocido(443, "HTTPS", Severidad.BAJA,
                    "Tráfico web cifrado, es el esperado en producción"),

            new PuertoConocido(3306, "MySQL", Severidad.ALTA,
                    "Base de datos expuesta directamente a la red es un riesgo grave"),

            new PuertoConocido(5432, "PostgreSQL", Severidad.ALTA,
                    "Base de datos expuesta directamente a la red es un riesgo grave"),

            new PuertoConocido(3389, "RDP", Severidad.ALTA,
                    "Escritorio remoto de Windows, objetivo muy común de ataques de fuerza bruta")
    );

    public static Optional<PuertoConocido> buscarPorNumero(int numero) {
        return PUERTOS.stream()
                .filter(p -> p.getNumero() == numero)
                .findFirst();
    }
}