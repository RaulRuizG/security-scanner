package org.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class GeneradorInforme {
    private final TemplateEngine motorPlantillas;

    public GeneradorInforme() {
        ClassLoaderTemplateResolver resolvedor = new ClassLoaderTemplateResolver();
        resolvedor.setTemplateMode(TemplateMode.HTML);
        resolvedor.setPrefix("");
        resolvedor.setSuffix(".html");
        resolvedor.setCharacterEncoding("UTF-8");

        this.motorPlantillas = new TemplateEngine();
        this.motorPlantillas.setTemplateResolver(resolvedor);
    }

    public void generar(String objetivo, LocalDateTime fecha, List<Hallazgo> hallazgos, String rutaSalida) throws IOException {
        Context contexto = new Context();
        contexto.setVariable("objetivo", objetivo);
        contexto.setVariable("fecha", fecha.toString());
        contexto.setVariable("hallazgos", hallazgos);

        String htmlGenerado = motorPlantillas.process("informe", contexto);

        Files.writeString(Path.of(rutaSalida), htmlGenerado);
    }
}