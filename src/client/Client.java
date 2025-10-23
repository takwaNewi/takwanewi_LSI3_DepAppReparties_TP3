package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Client simple qui se connecte à localhost:1234 par défaut.
 * Interaction via la console (stdin). Tapez 'quit' pour terminer.
 */
public class Client {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 1234;

        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try { port = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
        }

        System.out.println("Connexion au serveur " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))) {

            // Lire les messages d'accueil (peut être 2-3 lignes selon le serveur)
            for (int i = 0; i < 3; i++) {
                if (serverIn.ready()) System.out.println(serverIn.readLine());
                else break;
            }

            // Boucle d'envoi / réception
            String saisie;
            while (true) {
                System.out.print("> ");
                saisie = userIn.readLine();
                if (saisie == null) break;
                serverOut.println(saisie); // envoie au serveur

                // lecture de la réponse (bloc)
                String reponse = serverIn.readLine();
                if (reponse == null) { // serveur a fermé la connexion
                    System.out.println("Serveur fermé la connexion.");
                    break;
                }
                System.out.println(reponse);

                if ("quit".equalsIgnoreCase(saisie.trim())) break;
            }

        } catch (IOException e) {
            System.err.println("Erreur client : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
