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

        String url = "jdbc:sqlite:" + archivo.toAbsolutePath(); //url de la ruta del archivo
        try (Connection conexion = DriverManager.getConnection(url); //Se trata de iniciar la conexión antes de realizar las consultas
             Statement sentencia = conexion.createStatement()) {

            /* EJERCICIO 1. Consulta sencilla de árboles adultos */
            System.out.println("== ÁRBOLES ADULTOS ==");
            String sqlAdultos = """
                    SELECT id, nombre, especie, edad
                    FROM arbol
                    WHERE edad >= 20 -- Edad en la que un árbol es considerado adulto y debería salir por pantalla
                    ORDER BY edad DESC, id ASC -- De está manera los árboles saldrán ordenados de manera descendente por edad y en caso de tener varios la misma edad se ordenan de manera ascendente por id
                    LIMIT 10 --Límite de 10 porque sino salian muchisimos y para las pruebas de si funcionaba o no era demasiada información
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlAdultos)) { //Convierte las filas de la tabla en frases para mostrar por pantalla
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %s | %d años%n", //Ordén en el que se mostrarán por pantalla
                            filas.getInt("id"), //los getters toman la información de la tabla
                            filas.getString("nombre"),
                            filas.getString("especie"),
                            filas.getInt("edad"));
                }
                if (!hayFilas) {
                    System.out.println("No se encontraron árboles adultos."); //En caso de que no haya árboles adultos se mostrará este mensaje por pantalla
                }
            }

            System.out.println("\n====================================================================================\n"); //Separador de ejercicios

            /* EJERCICIO 2. JOIN: ¿En qué parcela está cada árbol? */
            System.out.println("== ÁRBOLES Y SUS PARCELAS ==");
            String sqlParcelas = """
                    SELECT arbol.id AS id_arbol, --Toma la información de la tabl árbol
                           arbol.nombre AS nombre_arbol,
                           parcela.nombre AS nombre_parcela
                    FROM arbol
                    JOIN parcela ON arbol.parcela_id = parcela.id --Este campo se mostrará junto con el resto de datos de la tabla datos como una tabla "nueva" donde se unen ambas tablas
                    ORDER BY arbol.id --Los árboles son ordenados por id
                    LIMIT 10 --Límite de 10 porque sino salian muchisimos y para las pruebas de si funcionaba o no era demasiada información
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlParcelas)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %s%n", //Orden en el que se mostrarán los datos de la tabla por pantalla
                            filas.getInt("id_arbol"), //Toman los datos de la tabla correspondiente
                            filas.getString("nombre_arbol"),
                            filas.getString("nombre_parcela"));
                }
                if (!hayFilas) {
                    System.out.println("No se encontraron árboles con parcela."); //En caso de que haya algún error con relacionar árboles con parcelas
                }
            }

            System.out.println("\n====================================================================================\n"); //Separador de ejercicios

            /* EJERCICIO 3. GROUP BY y HAVING: especies abundantes */
            System.out.println("== ESPECIES CON AL MENOS 100 ÁRBOLES ==");
            String sqlEspecies = """
                    SELECT especie, COUNT(*) AS total_arboles -- muestra la especie y a su lado el total de árboles de esa especie registrados
                    FROM arbol
                    GROUP BY especie
                    HAVING COUNT(*) >= 100 -- Para solo mostrar por pantalla las especies con al menos 100 árboles por pantalla
                    ORDER BY total_arboles DESC, especie -- Se ordenan de manera descendiente por especie
                    LIMIT 10 --Límite de 10 porque sino salian muchisimos y para las pruebas de si funcionaba o no era demasiada información
                    """;
            try (ResultSet filas = sentencia.executeQuery(sqlEspecies)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%s | %d árboles%n", //Orden en el que se mostrarán los datos de la tabla por pantalla
                            filas.getString("especie"), //Toman los nombres de las especies de la tabla de árbol
                            filas.getInt("total_arboles")); //Cuentan el total de arboles de cada especie registrada
                }
                if (!hayFilas) {
                    System.out.println("No hay especies con 100 árboles o más."); //Mensaje que se mostrará en caso de que no se logren encontrar especies que cumplan los requisitos
                }
            }

            System.out.println("\n====================================================================================\n"); //Separador de ejercicios

            /* EJERCICIO 4. Subconsulta: árboles por encima de la media */
            System.out.println("== ÁRBOLES POR ENCIMA DE LA ALTURA MEDIA ==");
            String sqlAlturaMedia = """
                    SELECT id, nombre, altura
                    FROM arbol
                    WHERE altura > (SELECT AVG(altura) FROM arbol) -- AVG(altura) calcula la altura media de todos los arboles registrados, si algún árbol supera la media, se muestra por pantalla
                    ORDER BY altura DESC, id --se ordenan por altura descendiente, pero si dos o más arboles tienen la misma altura, se ordenan de manera descendiente por id
                    LIMIT 10 --Límite de 10 porque sino salian muchisimos y para las pruebas de si funcionaba o no era demasiada información
                    """;

            try (ResultSet filas = sentencia.executeQuery(sqlAlturaMedia)) {
                boolean hayFilas = false;
                while (filas.next()) {
                    hayFilas = true;
                    System.out.printf("%d | %s | %.2f m%n", //Orden en el que se mostrarán los datos de la tabla por pantalla
                            filas.getInt("id"), //Datos que se toman directamente de la tabla
                            filas.getString("nombre"),
                            filas.getDouble("altura"));
                }
                if (!hayFilas) {
                    System.out.println("No hay árboles por encima de la altura media."); //En caso de que no haya arboles superiores a la media
                }
            }

            System.out.println("\n====================================================================================\n"); //Separador de ejercicios

            /* EJERCICIO 5. De una fila a un objeto Arbol */
            System.out.println("== ÁRBOL CON ID 4 ==");
            Arbol arbol = buscarArbol(conexion); //Creamos un objeto de tipo árbol
            if (arbol == null) { //En caso de que el id no exista, no podemos pasarlo de fila a objeto
                System.out.println("No se ha encontrado el árbol con id 4.");
            } else {
                System.out.println(arbol.toString()); //Si el id si existe, se deberían poder mostrar los datos del árbol por pantalla
            }
        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage()); //En caso de tener problemas con la conexión de la tabla
        }
    }

    static Arbol buscarArbol(Connection conexion) throws SQLException {
        String sql = """
                SELECT id, nombre, especie, edad, altura --Selecciona todos los datos a mostrar
                FROM arbol
                WHERE id = 4 --Id del árbol que se mostrará por pantalla
                """;
        try (Statement sentencia = conexion.createStatement();
             ResultSet fila = sentencia.executeQuery(sql)) {
            if (fila.next()) {
                return new Arbol( //Si no hay problemas con la fila o la conexión, el objeto arbol se crea con los datos que obtenemos de la tabla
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
