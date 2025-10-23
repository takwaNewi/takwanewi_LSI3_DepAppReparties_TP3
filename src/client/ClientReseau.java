package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Client réseau : permet de se connecter à une IP/port précis (utile pour tests sur plusieurs machines).
 * Usage: java client.ClientReseau <ip_serveur> <port>
 */
public class ClientReseau {

    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 1234;
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try { port = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
        }

        System.out.println("Connexion au serveur " + host + ":" + port + " ...");

        try (Socket socket = new Socket()) {
            // connexion avec timeout (optionnel) : 5s
            socket.connect(new InetSocketAddress(host, port), 5000);

            try (BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader userIn = new BufferedReader(new InputStreamReader(System.in))) {

                // lecture des messages d'accueil (quelques lignes)
                for (int i = 0; i < 3; i++) {
                    if (serverIn.ready()) System.out.println(serverIn.readLine());
                    else break;
                }

                String saisie;
                while (true) {
                    System.out.print("> ");
                    saisie = userIn.readLine();
                    if (saisie == null) break;
                    serverOut.println(saisie);

                    String reponse = serverIn.readLine();
                    if (reponse == null) {
                        System.out.println("Le serveur a fermé la connexion.");
                        break;
                    }
                    System.out.println(reponse);

                    if ("quit".equalsIgnoreCase(saisie.trim())) break;
                }
            }

        } catch (IOException e) {
            System.err.println("Erreur ClientReseau : " + e.getMessage());
        }
    }
}
