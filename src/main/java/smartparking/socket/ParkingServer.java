package smartparking.socket;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ParkingServer {

    private static final int PORT = 5000;

    public static void main(String[] args) {

        ExecutorService pool = Executors.newFixedThreadPool(10);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Serveur SmartParking démarré...");
            System.out.println("En attente des clients sur le port " + PORT);

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "Nouveau client connecté : "
                                + clientSocket.getInetAddress()
                );

                pool.execute(() -> {
                    try {
                        traiterClient(clientSocket);
                    } catch (IOException e) {
                        System.out.println(
                                "Erreur client : " + e.getMessage()
                        );
                    }
                });
            }

        } catch (IOException e) {
            System.out.println("Erreur serveur : " + e.getMessage());

        } finally {
            pool.shutdown();
            System.out.println("Pool de Threads arrêté.");
        }
    }

    // Gérer la communication avec un client
    private static void traiterClient(Socket clientSocket)
            throws IOException {

        try (
                Socket socket = clientSocket;

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                )
        ) {

            String commande = in.readLine();

            System.out.println("Commande reçue : " + commande);

            // Déléguer le traitement au Handler
            ParkingCommandHandler handler = new ParkingCommandHandler();

            String reponse = handler.traiterCommande(commande);

            // Envoyer la réponse au client
            out.println(reponse);
        }
    }
}