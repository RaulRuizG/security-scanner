package org.example;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EscanerPuertos {
    private static final int TIMEOUT_MS = 500;

    public List<Hallazgo> escanear(String host, int puertoInicial, int puertoFinal) {
        List<Hallazgo> hallazgos = new ArrayList<>();

        for (int puerto = puertoInicial; puerto <= puertoFinal; puerto++) {
            if (estaAbierto(host, puerto)) {
                hallazgos.add(crearHallazgo(host, puerto));
            }
        }

        return hallazgos;
    }

    @SuppressFBWarnings(
            value = "UNENCRYPTED_SOCKET",
            justification = "Este socket solo comprueba si un puerto responde, no transmite datos sensibles"
    )
    private boolean estaAbierto(String host, int puerto) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, puerto), TIMEOUT_MS);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private Hallazgo crearHallazgo(String host, int puerto) {
        Optional<PuertoConocido> puertoConocido = PuertosConocidos.buscarPorNumero(puerto);

        if (puertoConocido.isPresent()) {
            PuertoConocido conocido = puertoConocido.get();
            return new Hallazgo(
                    "Escáner de puertos",
                    host + ":" + puerto,
                    "Puerto abierto: " + conocido.getServicio(),
                    conocido.getSeveridad(),
                    conocido.getDescripcion()
            );
        } else {
            return new Hallazgo(
                    "Escáner de puertos",
                    host + ":" + puerto,
                    "Puerto abierto sin catalogar",
                    Severidad.BAJA,
                    "Puerto abierto detectado, sin información conocida sobre su propósito"
            );
        }
    }
}