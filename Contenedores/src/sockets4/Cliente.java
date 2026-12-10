package sockets4;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;

public class Cliente extends sockets1.Conexion {

    public Cliente() throws IOException {
        super("cliente");
    } //Se usa el constructor para cliente de Conexión

    public void startClient() //Método para iniciar el cliente
    {
        try {
            //Flujo de datos hacia el servidor
            salidaServidor = new DataOutputStream(cs.getOutputStream());
            ArrayList<NetworkInterface> interfaces = Collections
                    .list(NetworkInterface.getNetworkInterfaces());
            //Se enviarán dos mensajes
            for (NetworkInterface iface : interfaces) {

                // Debido a la cantidad de interfaces, solo imprimiremos información
                // sobre las interfaces que están realmente en línea
                if (iface.isUp()) {

                    for (InterfaceAddress addr : iface.getInterfaceAddresses()) {
                        System.out.println("\t\t" + addr.getAddress().toString());
                    }
                }
            }
            cs.close();//Fin de la conexión

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}