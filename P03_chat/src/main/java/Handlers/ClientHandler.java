package Handlers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Set<ClientHandler> clients;
    private BufferedReader in;
    private PrintWriter out;

    String username = "";

    public ClientHandler(Socket clientSocket, Set<ClientHandler> clients) {
        this.socket = clientSocket;
        this.clients = clients;
    }

    @Override
    public void run() {

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

            out.println("introduce tu nombre de usuario:");
            String desiredUsername;

            while (true) {
                desiredUsername = in.readLine();
                if (desiredUsername == null || desiredUsername.isBlank()) {
                    out.println("Nombre inválido. Intenta de nuevo:");
                } else if (isUsernameTaken(desiredUsername)) {
                    out.println("Ese nombre ya está en uso. Elige otro:");
                } else {
                    this.username = desiredUsername;
                    break;
                }
            }

            System.out.println(this.username + " se ha unido al chat.");
            broadcast("SERVIDOR: " + this.username + " se ha unido al chat.");

            String clientMessage;

            while ((clientMessage = in.readLine()) != null) {

                if (clientMessage.equalsIgnoreCase("/exit")) {
                    break;
                }

                else if (clientMessage.startsWith("/name ")) {
                    String newName = clientMessage.substring(6).trim();
                    changeName(newName);
                }

                else if (clientMessage.startsWith("/w ")) {
                    try {
                        String[] parts = clientMessage.split(" ", 3);
                        String targetUser = parts[1];
                        String msg = parts[2];
                        privateMessage(targetUser, msg);
                    } catch (ArrayIndexOutOfBoundsException e) {
                        out.println("SERVIDOR: Uso incorrecto. Formato: /w <usuario> <mensaje>");
                    }
                }

                else if (clientMessage.equalsIgnoreCase("/list")) {
                    listUsers();
                }

                else {
                    globalMessage(clientMessage);
                }
            }

        } catch (IOException ex) {
            System.out.println("Conexión perdida con " + (username.isEmpty() ? "un cliente" : username));
        } finally {
            clients.remove(this);
            if (!username.isEmpty()) {
                System.out.println(username + " se ha desconectado.");
                broadcast("SERVIDOR: " + username + " ha abandonado el chat.");
            }

            try {
                if (out != null) out.close();
                if (in != null) in.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void globalMessage(String message) {
        String formattedMessage = "[" + this.username + "]: " + message;

        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.out.println(formattedMessage);
            }
        }
    }

    public void privateMessage(String targetUsername, String message) {
        String formattedMessage = "(Privado) [" + this.username + "]: " + message;
        ClientHandler targetClient = null;

        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.username.equalsIgnoreCase(targetUsername)) {
                    targetClient = client;
                    break;
                }
            }
        }

        if (targetClient != null) {
            targetClient.out.println(formattedMessage);
            this.out.println("(Mensaje enviado a " + targetUsername + "): " + message);
        } else {
            this.out.println("SERVIDOR: Usuario '" + targetUsername + "' no encontrado.");
        }
    }

    public void changeName(String newName) {
        if (newName == null || newName.isBlank() || newName.contains(" ")) {
            out.println("SERVIDOR: Nombre inválido. No puede estar vacío ni contener espacios.");
            return;
        }

        if (isUsernameTaken(newName)) {
            out.println("SERVIDOR: El nombre '" + newName + "' ya está en uso.");
        } else {
            String oldName = this.username;
            this.username = newName;
            out.println("SERVIDOR: Tu nombre ha sido cambiado a " + this.username);
            broadcast("SERVIDOR: " + oldName + " ahora es " + this.username);
        }
    }

    private void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.out.println(message);
            }
        }
    }

    private boolean isUsernameTaken(String name) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client.username.equalsIgnoreCase(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void listUsers() {
        out.println("--- USUARIOS CONECTADOS ---");

        synchronized (clients) {
            int count = 0;
            for (ClientHandler client : clients) {
                if (!client.username.isEmpty()) {
                    out.println("- " + client.username);
                    count++;
                }
            }
            out.println("Total: " + count + " usuarios.");
        }
        out.println("-----------------------------");
    }
}