import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Le client du serveur d'écho du chapitre 2 : il ouvre une connexion TCP, envoie un message,
 * lit les deux lignes de réponse, puis ferme.
 *
 *   java -cp outils-reseau.jar ClientEcho 172.30.0.10 9000 bonjour
 */
public class ClientEcho {

    public static void main(String[] args) throws IOException {
        String hote = args[0];
        int port = Integer.parseInt(args[1]);
        String message = args[2];
        try (Socket connexion = new Socket(hote, port)) {
            System.out.println("connecté à " + connexion.getRemoteSocketAddress()
                    + " depuis " + connexion.getLocalAddress().getHostAddress());
            PrintWriter sortie = new PrintWriter(connexion.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader entree = new BufferedReader(
                    new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8));
            sortie.println(message);
            System.out.println("envoyé : " + message);
            String ligne;
            while ((ligne = entree.readLine()) != null) {
                System.out.println("reçu : " + ligne);
            }
            System.out.println("connexion fermée par le serveur");
        }
    }
}
