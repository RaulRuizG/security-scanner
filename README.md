# Security Scanner

Herramienta de línea de comandos en Java que combina tres tipos de análisis de seguridad — detección de secretos en código, cabeceras HTTP y puertos abiertos — junto con persistencia relacional, generación de informes HTML y análisis estático (SAST) de su propio código.

Proyecto personal orientado a practicar conceptos de DevSecOps aplicados: no solo automatizar builds y despliegues, sino integrar comprobaciones de seguridad en distintas capas del propio desarrollo.

## Funcionalidades

- **Detector de secretos**: escanea recursivamente código fuente en busca de contraseñas, API keys y credenciales hardcodeadas, usando expresiones regulares. Los secretos encontrados se muestran parcialmente ocultos en el informe.
- **Escáner de cabeceras HTTP**: comprueba si una URL responde con las cabeceras de seguridad recomendadas (HSTS, CSP, X-Frame-Options, X-Content-Type-Options, Referrer-Policy, Permissions-Policy).
- **Escáner de puertos**: analiza un rango de puertos de un host, identificando servicios comunes (SSH, MySQL, RDP...) y asignando severidad según el riesgo.
- **Persistencia**: cada ejecución se guarda como un escaneo en SQLite, con sus hallazgos asociados mediante una relación de clave foránea.
- **Informe HTML**: genera un informe visual con los hallazgos categorizados por severidad (alta, media, baja), usando Thymeleaf como motor de plantillas.
- **Análisis estático de código (SAST)**: el propio código del proyecto se analiza con SpotBugs y FindSecBugs en cada build.

## Tecnologías

- **Java 21** (Eclipse Temurin)
- **Maven** para gestión de dependencias y build
- **JUnit 5** para tests unitarios
- **SQLite** (JDBC) para persistencia relacional
- **Thymeleaf** (modo standalone, sin Spring Boot) para generación de informes HTML
- **SpotBugs + FindSecBugs** para análisis estático de seguridad (SAST)
- **Docker** (multi-stage build) para containerización
- **GitHub Actions** para integración continua

## Arquitectura

Cada tipo de análisis es un componente independiente que produce una lista de `Hallazgo`, un modelo común que unifica el resultado de los tres escáneres (origen, ubicación, tipo de problema, severidad y detalle). Esto permite consolidar todos los resultados en un único informe, independientemente de qué escáner los haya generado.

```
Main
 ├── DetectorSecretos      → List<Hallazgo>
 ├── EscanerCabeceras      → List<Hallazgo>
 ├── EscanerPuertos        → List<Hallazgo>
 │
 ├── RepositorioEscaneos (interfaz)
 │     └── EscaneoRepositorioSQLite   (persistencia en SQLite)
 │
 └── GeneradorInforme       → informe.html (vía Thymeleaf)
```

La persistencia usa dos tablas relacionadas (`escaneos` y `hallazgos`), con `escaneo_id` como clave foránea, en vez de una única tabla plana.

## Cómo ejecutarlo

### Con Docker

```bash
docker build -t security-scanner .
docker run --rm -v "/ruta/a/tu/codigo:/codigo" security-scanner /codigo http://ejemplo.com localhost 20 100
```

### Con Maven, en local

```bash
mvn package
java -jar target/security-scanner-1.0-SNAPSHOT.jar <rutaCodigo> <url> <host> <puertoInicial> <puertoFinal> [rutaBaseDatos] [rutaInforme]
```

**Argumentos:**

| Argumento | Descripción | Obligatorio |
|---|---|---|
| `rutaCodigo` | Carpeta a analizar en busca de secretos | Sí |
| `url` | URL a analizar en busca de cabeceras de seguridad | Sí |
| `host` | Host a analizar en busca de puertos abiertos | Sí |
| `puertoInicial` / `puertoFinal` | Rango de puertos a escanear | Sí |
| `rutaBaseDatos` | Ruta del archivo SQLite (por defecto: `escaneos.db`) | No |
| `rutaInforme` | Ruta del informe HTML de salida (por defecto: `informe.html`) | No |

### Ejecutar los tests

```bash
mvn test
```

### Ejecutar el análisis estático (SpotBugs + FindSecBugs)

```bash
mvn compile spotbugs:check
```

## CI/CD

Cada push a la rama principal dispara un workflow de GitHub Actions que:

1. Compila el proyecto y ejecuta la suite de tests
2. Ejecuta el análisis estático de seguridad con SpotBugs y FindSecBugs

## Estructura del proyecto

```
src/main/java/org/example/
├── Main.java                       # Orquesta los tres escáneres y genera el informe
├── Hallazgo.java                    # Modelo unificado de resultado
├── Severidad.java                    # Enum: ALTA, MEDIA, BAJA
│
├── PatronSecreto.java / PatronesConocidos.java
├── DetectorSecretos.java              # Detección de secretos con regex
│
├── CabeceraSeguridad.java / CabecerasConocidas.java
├── EscanerCabeceras.java               # Comprobación de cabeceras HTTP
│
├── PuertoConocido.java / PuertosConocidos.java
├── EscanerPuertos.java                  # Escaneo de puertos con sockets
│
├── Escaneo.java / RepositorioEscaneos.java
├── EscaneoRepositorioSQLite.java          # Persistencia con SQLite
│
└── GeneradorInforme.java                   # Generación de informe HTML con Thymeleaf

src/main/resources/
└── informe.html                              # Plantilla del informe (Thymeleaf)
```
