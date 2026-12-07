import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Résout un nom en adresses IP avec la bibliothèque Java (la même résolution que le système).
 * Sert au chapitre 3 à montrer le rôle du résolveur, puis du serveur DNS de l'atelier.
 *
 *   java -cp outils-reseau.jar Resolveur catalogue.bibliotheque.test
 */
public class Resolveur {

    public static void main(String[] args) throws UnknownHostException {
        for (String nom : args) {
            InetAddress[] adresses = InetAddress.getAllByName(nom);
            System.out.println(nom + " -> " + adresses.length + " adresse(s), nom canonique "
                    + adresses[0].getCanonicalHostName());
            for (InetAddress adresse : adresses) {
                System.out.println("  " + adresse.getHostAddress());
            }
        }
    }
}
