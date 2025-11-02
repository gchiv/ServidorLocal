package Handlers;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class WriteHandler implements Runnable {

    private final Socket socket;
    private PrintWriter out;
    private Scanner scanner;

    public WriteHandler(Socket socket) {
        this.socket = socket;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

            while (socket.isConnected()) {
                String userInput = scanner.nextLine();

                out.println(userInput);

                if (userInput.equalsIgnoreCase("/exit")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error al enviar mensaje: " + e.getMessage());
        } finally {
            try {
                if (out != null) out.close();
                if (socket != null && !socket.isClosed()) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}