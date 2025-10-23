package serveur;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Gère la communication (I/O) pour un client connecté.
 * - Envoie un message d'accueil contenant le numéro du client et son adresse.
 * - Echo des messages reçus.
 * - Se termine quand le client ferme la connexion (readLine() retourne null).
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final int clientNumber;

    public ClientHandler(Socket socket, int clientNumber) {
        this.socket = socket;
        this.clientNumber = clientNumber;
    }

    @Override
    public void run() {
        System.out.println("[Handler " + clientNumber + "] Démarrage du handler.");
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // Envoi d'informations initiales au client
            out.println("Bienvenue Client n°" + clientNumber + " !");
            out.println("Votre adresse (remote) : " + socket.getRemoteSocketAddress());
            out.println("Tapez 'quit' pour fermer la connexion.");

            String line;
            while ((line = in.readLine()) != null) {
                // Si client envoie "quit", on ferme proprement côté serveur
                if ("quit".equalsIgnoreCase(line.trim())) {
                    out.println("Au revoir Client n°" + clientNumber + " !");
                    break;
                }
                System.out.println("[Handler " + clientNumber + "] Reçu: " + line);
                out.println("[Echo " + clientNumber + "] " + line);
            }

            System.out.println("[Handler " + clientNumber + "] Client déconnecté.");

        } catch (IOException e) {
            System.err.println("[Handler " + clientNumber + "] Erreur I/O: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}
