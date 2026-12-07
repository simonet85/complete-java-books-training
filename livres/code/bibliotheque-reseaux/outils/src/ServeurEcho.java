import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Un serveur TCP qui renvoie chaque ligne reçue, précédée de « reçu : » et suivie de « au revoir ».
 * Il sert au chapitre 2 à voir une prise (socket) à l'écoute, une connexion, un échange, une fermeture.
 *
 *   java -cp outils-reseau.jar ServeurEcho 9000
 */
public class ServeurEcho {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(args[0]);
        try (ServerSocket ecoute = new ServerSocket(port)) {
            System.out.println("écoute sur le port " + port + " (adresse locale " + ecoute.getLocalPort() + ")");
            while (true) {
                try (Socket connexion = ecoute.accept()) {
                    System.out.println("connexion de " + connexion.getInetAddress().getHostAddress());
                    BufferedReader entree = new BufferedReader(
                            new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter sortie = new PrintWriter(connexion.getOutputStream(), true, StandardCharsets.UTF_8);
                    String ligne = entree.readLine();
                    System.out.println("reçu : " + ligne);
                    sortie.println("reçu : " + ligne);
                    sortie.println("au revoir");
                    System.out.println("réponse envoyée, connexion fermée");
                }
            }
        }
    }
}
