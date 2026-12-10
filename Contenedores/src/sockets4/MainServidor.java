package sockets4;

import java.io.IOException;

public class MainServidor {

    public static void main(String[] args) throws IOException {
        sockets1.Servidor serv = new sockets1.Servidor(); //Se crea el servidor

        System.out.println("Iniciando servidor\n");
        serv.startServer(); //Se inicia el servidor
    }
}