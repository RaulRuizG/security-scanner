package org.example;

import java.time.LocalDateTime;
import java.util.List;

public interface RepositorioEscaneos {

    Escaneo guardarEscaneo(LocalDateTime fecha, String objetivo, List<Hallazgo> hallazgos);

    List<Escaneo> listarEscaneos();

    List<Hallazgo> obtenerHallazgosDeEscaneo(int idEscaneo);
}