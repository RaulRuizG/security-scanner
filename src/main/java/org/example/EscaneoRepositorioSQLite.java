package org.example;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class EscaneoRepositorioSQLite implements RepositorioEscaneos {
    private final String urlConexion;

    public EscaneoRepositorioSQLite(String rutaBaseDatos) {
        this.urlConexion = "jdbc:sqlite:" + rutaBaseDatos;
        crearTablasSiNoExisten();
    }

    private void crearTablasSiNoExisten() {
        String sqlEscaneos = "CREATE TABLE IF NOT EXISTS escaneos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "fecha TEXT NOT NULL,"
                + "objetivo TEXT NOT NULL"
                + ");";

        String sqlHallazgos = "CREATE TABLE IF NOT EXISTS hallazgos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "escaneo_id INTEGER NOT NULL,"
                + "origen TEXT NOT NULL,"
                + "ubicacion TEXT NOT NULL,"
                + "tipo_problema TEXT NOT NULL,"
                + "severidad TEXT NOT NULL,"
                + "detalle TEXT,"
                + "FOREIGN KEY (escaneo_id) REFERENCES escaneos(id)"
                + ");";

        try (Connection conexion = DriverManager.getConnection(urlConexion);
             Statement stmt = conexion.createStatement()) {
            stmt.execute(sqlEscaneos);
            stmt.execute(sqlHallazgos);
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear las tablas", e);
        }
    }

    @Override
    public Escaneo guardarEscaneo(LocalDateTime fecha, String objetivo, List<Hallazgo> hallazgos) {
        String sqlEscaneo = "INSERT INTO escaneos (fecha, objetivo) VALUES (?, ?)";

        try (Connection conexion = DriverManager.getConnection(urlConexion)) {

            int idEscaneo;
            try (PreparedStatement stmt = conexion.prepareStatement(sqlEscaneo, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, fecha.toString());
                stmt.setString(2, objetivo);
                stmt.executeUpdate();

                try (ResultSet claves = stmt.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new SQLException("No se pudo obtener el id del escaneo generado");
                    }
                    idEscaneo = claves.getInt(1);
                }
            }

            guardarHallazgos(conexion, idEscaneo, hallazgos);

            return new Escaneo(idEscaneo, fecha, objetivo);

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el escaneo", e);
        }
    }

    private void guardarHallazgos(Connection conexion, int idEscaneo, List<Hallazgo> hallazgos) throws SQLException {
        String sql = "INSERT INTO hallazgos (escaneo_id, origen, ubicacion, tipo_problema, severidad, detalle) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            for (Hallazgo hallazgo : hallazgos) {
                stmt.setInt(1, idEscaneo);
                stmt.setString(2, hallazgo.getOrigen());
                stmt.setString(3, hallazgo.getUbicacion());
                stmt.setString(4, hallazgo.getTipoProblema());
                stmt.setString(5, hallazgo.getSeveridad().name());
                stmt.setString(6, hallazgo.getDetalle());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public List<Escaneo> listarEscaneos() {
        List<Escaneo> escaneos = new ArrayList<>();
        String sql = "SELECT id, fecha, objetivo FROM escaneos ORDER BY fecha DESC";

        try (Connection conexion = DriverManager.getConnection(urlConexion);
             Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                escaneos.add(new Escaneo(
                        rs.getInt("id"),
                        LocalDateTime.parse(rs.getString("fecha")),
                        rs.getString("objetivo")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los escaneos", e);
        }

        return escaneos;
    }

    @Override
    public List<Hallazgo> obtenerHallazgosDeEscaneo(int idEscaneo) {
        List<Hallazgo> hallazgos = new ArrayList<>();
        String sql = "SELECT origen, ubicacion, tipo_problema, severidad, detalle "
                + "FROM hallazgos WHERE escaneo_id = ?";

        try (Connection conexion = DriverManager.getConnection(urlConexion);
             PreparedStatement stmt = conexion.prepareStatement(sql)) {

            stmt.setInt(1, idEscaneo);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hallazgos.add(new Hallazgo(
                            rs.getString("origen"),
                            rs.getString("ubicacion"),
                            rs.getString("tipo_problema"),
                            Severidad.valueOf(rs.getString("severidad")),
                            rs.getString("detalle")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener los hallazgos del escaneo", e);
        }

        return hallazgos;
    }
}