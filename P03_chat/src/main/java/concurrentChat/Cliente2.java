package concurrentChat;

import Handlers.WriteHandler;
import Handlers.ReadHandler;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente2 {

    public static Socket conection = null;

    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);

        System.out.println("CLIENTE 2 - Escribe 'start-conection' para iniciar:");
        String commands = scanner.nextLine();

        switch (commands) {
            case "start-conection":
                System.out.print("Introduce la IP o Address: ");
                String dynamicAddress = scanner.nextLine();

                System.out.print("Introduce el Puerto: ");
                try {
                    int dynamicPort = Integer.parseInt(scanner.nextLine());
                    StartConection(dynamicPort, dynamicAddress);

                } catch (NumberFormatException e) {
                    System.err.println("Error: El puerto debe ser un número.");
                    return;
                }
                break;
            default:
                System.out.println("Comando no reconocido. Saliendo.");
                return;
        }

        if (conection == null) {
            System.err.println("No se pudo establecer la conexión. El programa terminará.");
            return;
        }

        System.out.println("\n¡Conexión exitosa! Ya puedes empezar a chatear.");
        System.out.println("Comandos implementados:");
        System.out.println("  (Mensaje global): Escribe tu mensaje y presiona Enter.");
        System.out.println("  (Cambiar nombre): /name <nuevoNombre>");
        System.out.println("  (Mensaje privado): /w <usuario> <mensaje>");
        System.out.println("  (Ver usuarios): /list");
        System.out.println("  (Salir): /exit\n");

        WriteHandler writer = new WriteHandler(conection);
        ReadHandler reader = new ReadHandler(conection);

        Thread writeThread = new Thread(writer);
        Thread readThread = new Thread(reader);

        writeThread.start();
        readThread.start();

    }

    public static void StartConection(int port, String address) {
        try {
            conection = new Socket(address, port);
        } catch (IOException ex) {
            System.err.println("Error al intentar conectar a " + address + ":" + port);
            System.err.println("Mensaje: " + ex.getMessage());
        }
    }
}