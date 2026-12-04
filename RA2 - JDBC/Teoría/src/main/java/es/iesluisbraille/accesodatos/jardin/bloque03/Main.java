package es.iesluisbraille.accesodatos.jardin.bloque03;

import es.iesluisbraille.accesodatos.Arbol;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: Main <ruta-del-fichero-SQLite>");
            System.err.println("Ejemplo: Main identifier.sqlite");
            return;
        }

        Path archivo = Path.of(args[0]);
        if (!Files.isRegularFile(archivo)) {
            System.err.println("No existe la base de datos: " + archivo.toAbsolutePath());
            return;
        }

        String url = "jdbc:sqlite:" + archivo.toAbsolutePath();
        try (Connection conexion = DriverManager.getConnection(url);
             Statement sentencia = conexion.createStatement()) {

            /* EJERCICIO 1. Consulta sencilla de árboles adultos */
            System.out.println("== Árboles adultos ==");
            String sqlAdultos = """
                    SELECT id, nombre, especie, edad
                    FROM arbol
                    WHERE edad >= 20
                    ORDER BY edad DESC, id ASC
                    LIMIT 10
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlAdultos)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %s | %d años%n",
                            filas.getInt("id"),
                            filas.getString("nombre"),
                            filas.getString("especie"),
                            filas.getInt("edad"));
                }
                if (!hayFilas) {
                    System.out.println("No se encontraron árboles adultos.");
                }
            }

            /* EJERCICIO 2. JOIN: ¿En qué parcela está cada árbol? */
            System.out.println("== Árboles y sus parcelas ==");
            String sqlParcelas = """
                    SELECT arbol.id AS id_arbol,
                           arbol.nombre AS nombre_arbol,
                           parcela.nombre AS nombre_parcela
                    FROM arbol
                    JOIN parcela ON arbol.parcela_id = parcela.id
                    ORDER BY arbol.id
                    LIMIT 10
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlParcelas)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %s%n",
                            filas.getInt("id_arbol"),
                            filas.getString("nombre_arbol"),
                            filas.getString("nombre_parcela"));
                }
                if (!hayFilas) {
                    System.out.println("No se encontraron árboles con parcela.");
                }
            }

            /* EJERCICIO 3. GROUP BY y HAVING: especies abundantes */
            System.out.println("== Especies con al menos 100 árboles ==");
            String sqlEspecies = """
                    SELECT especie, COUNT(*) AS total_arboles
                    FROM arbol
                    GROUP BY especie
                    HAVING COUNT(*) >= 100
                    ORDER BY total_arboles DESC, especie
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlEspecies)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%s | %d árboles%n",
                            filas.getString("especie"),
                            filas.getInt("total_arboles"));
                }
                if (!hayFilas) {
                    System.out.println("No hay especies con 100 árboles o más.");
                }
            }

            /* EJERCICIO 4. Subconsulta: árboles por encima de la media */
            System.out.println("== Árboles por encima de la altura media ==");
            String sqlAlturaMedia = """
                    SELECT id, nombre, altura
                    FROM arbol
                    WHERE altura > (SELECT AVG(altura) FROM arbol)
                    ORDER BY altura DESC, id
                    LIMIT 10
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlAlturaMedia)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %.2f m%n",
                            filas.getInt("id"),
                            filas.getString("nombre"),
                            filas.getDouble("altura"));
                }
                if (!hayFilas) {
                    System.out.println("No hay árboles por encima de la altura media.");
                }
            }

            /* EJERCICIO 5. De una fila a un objeto Arbol */
            System.out.println("== Árbol con id 4 ==");
            Arbol arbol = buscarArbol(conexion);
            if (arbol == null) {
                System.out.println("No se ha encontrado el árbol con id 4.");
            } else {
                System.out.println(arbol.toString());
            }
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }

    static Arbol buscarArbol(Connection conexion) throws SQLException {
        String sql = """
                SELECT id, nombre, especie, edad, altura
                FROM arbol
                WHERE id = 4
                """;
        try (Statement sentencia = conexion.createStatement();
             ResultSet fila = sentencia.executeQuery(sql)) {
            if (fila.next()) {
                return new Arbol(
                        fila.getInt("id"),
                        fila.getString("nombre"),
                        fila.getString("especie"),
                        fila.getInt("edad"),
                        fila.getDouble("altura"));
            }
            return null;
        }
    }
}
