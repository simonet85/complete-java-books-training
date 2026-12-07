import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Un client HTTPS minimal, pour le chapitre 5 : il vérifie le certificat du serveur avec le
 * magasin de confiance donné à la machine virtuelle, puis lit la réponse.
 *
 *   java -Djavax.net.ssl.trustStore=truststore.p12 -Djavax.net.ssl.trustStorePassword=changeit \
 *        -cp outils-reseau.jar ClientHttps https://catalogue.bibliotheque.test/sante
 */
public class ClientHttps {

    public static void main(String[] args) throws Exception {
        URL url = new URL(args[0]);
        HttpsURLConnection connexion = (HttpsURLConnection) url.openConnection();
        connexion.setConnectTimeout(3000);
        connexion.setReadTimeout(3000);
        System.out.println("GET " + url);
        System.out.println("code : " + connexion.getResponseCode());
        System.out.println("type : " + connexion.getContentType());
        System.out.println("chiffrement : " + connexion.getCipherSuite());
        try (BufferedReader entree = new BufferedReader(
                new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8))) {
            String ligne = entree.readLine();
            System.out.println("première ligne du corps : " + ligne);
        }
    }
}
