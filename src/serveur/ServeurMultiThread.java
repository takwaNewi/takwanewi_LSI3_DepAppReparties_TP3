package serveur;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Serveur multi-thread qui accepte plusieurs clients et crée un ClientHandler par connexion.
 * Port par défaut : 1234 (modifiable)
 */
public class ServeurMultiThread {

    // compteur atomique pour attribuer un numéro unique à chaque client
    private static final AtomicInteger clientCounter = new AtomicInteger(0);
    private static final int DEFAULT_PORT = 1234;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length >= 1) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== ServeurMultiThread démarré sur le port " + port + " ===");

            while (true) {
                Socket clientSocket = serverSocket.accept(); // bloquant
                int clientNumber = clientCounter.incrementAndGet();

                System.out.println("[Serveur] Connexion #" + clientNumber
                        + " depuis " + clientSocket.getRemoteSocketAddress());

                // Lancer un handler par client
                ClientHandler handler = new ClientHandler(clientSocket, clientNumber);
                Thread t = new Thread(handler, "ClientHandler-" + clientNumber);
                t.start();
            }

        } catch (IOException e) {
            System.err.println("Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
