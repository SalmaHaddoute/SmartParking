package smartparking.socket;

import java.io.*;
import java.net.*;

public class ParkingClient {

    public static void main(String[] args) {

        try (
                Socket socket = new Socket("localhost", 5000);

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                );

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                BufferedReader clavier = new BufferedReader(
                        new InputStreamReader(System.in)
                )
        ) {

            System.out.print("Entrez une commande : ");
            String commande = clavier.readLine();

            out.println(commande);

            System.out.println("Réponse du serveur :");

            String ligne;

            while ((ligne = in.readLine()) != null) {
                System.out.println(ligne);
            }

        } catch (IOException e) {
            System.out.println("Erreur client : " + e.getMessage());
        }
    }
}
