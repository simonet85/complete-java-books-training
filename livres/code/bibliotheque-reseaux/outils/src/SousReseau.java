/**
 * Petit outil de calcul de sous-réseaux, pour vérifier à la main ce que le chapitre 1 explique :
 * adresse de réseau, adresse de diffusion, nombre d'hôtes, appartenance d'une adresse.
 *
 *   java -cp outils-reseau.jar SousReseau
 *
 * Le programme vérifie ses propres résultats (il lève une exception si l'un est faux) et affiche
 * les cas du livre : 192.168.1.130/26, 10.20.0.0/8 et le réseau de l'atelier, 172.30.0.0/24.
 */
public class SousReseau {

    record Bloc(long adresse, int prefixe) {

        long masque() {
            return prefixe == 0 ? 0 : (0xFFFFFFFFL << (32 - prefixe)) & 0xFFFFFFFFL;
        }

        long reseau() {
            return adresse & masque();
        }

        long diffusion() {
            return reseau() | (~masque() & 0xFFFFFFFFL);
        }

        long hotes() {
            return prefixe >= 31 ? 0 : (1L << (32 - prefixe)) - 2;
        }

        boolean contient(long ip) {
            return (ip & masque()) == reseau();
        }
    }

    public static void main(String[] args) {
        Bloc a = new Bloc(ip("192.168.1.130"), 26);
        verifier(texte(a.reseau()), "192.168.1.128");
        verifier(texte(a.diffusion()), "192.168.1.191");
        verifier(a.hotes(), 62L);
        afficher("192.168.1.130/26", a);

        Bloc b = new Bloc(ip("10.20.0.0"), 8);
        verifier(texte(b.reseau()), "10.0.0.0");
        verifier(texte(b.diffusion()), "10.255.255.255");
        verifier(b.hotes(), 16_777_214L);
        afficher("10.20.0.0/8", b);

        Bloc atelier = new Bloc(ip("172.30.0.0"), 24);
        verifier(texte(atelier.reseau()), "172.30.0.0");
        verifier(texte(atelier.diffusion()), "172.30.0.255");
        verifier(atelier.hotes(), 254L);
        afficher("172.30.0.0/24", atelier);

        System.out.println("172.30.0.10 appartient à 172.30.0.0/24 : " + (atelier.contient(ip("172.30.0.10")) ? "vrai" : "faux"));
        System.out.println("172.30.1.10 appartient à 172.30.0.0/24 : " + (atelier.contient(ip("172.30.1.10")) ? "vrai" : "faux"));
        verifier(atelier.contient(ip("172.30.0.10")), true);
        verifier(atelier.contient(ip("172.30.1.10")), false);
        System.out.println("tous les contrôles passent");
    }

    /** « 192.168.1.130 » -> 0xC0A80182 (sur 32 bits, dans un long). */
    static long ip(String texte) {
        String[] morceaux = texte.split("\\.");
        if (morceaux.length != 4) {
            throw new IllegalArgumentException("adresse attendue : " + texte);
        }
        long valeur = 0;
        for (String morceau : morceaux) {
            int octet = Integer.parseInt(morceau);
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("octet hors limites : " + texte);
            }
            valeur = (valeur << 8) | octet;
        }
        return valeur;
    }

    /** 0xC0A80182 -> « 192.168.1.130 ». */
    static String texte(long valeur) {
        return ((valeur >> 24) & 255) + "." + ((valeur >> 16) & 255) + "."
                + ((valeur >> 8) & 255) + "." + (valeur & 255);
    }

    static void afficher(String entree, Bloc bloc) {
        System.out.printf("%s -> réseau %s, diffusion %s, %d hôtes%n",
                entree, texte(bloc.reseau()), texte(bloc.diffusion()), bloc.hotes());
    }

    static void verifier(Object obtenu, Object attendu) {
        if (!obtenu.equals(attendu)) {
            throw new AssertionError("attendu " + attendu + ", obtenu " + obtenu);
        }
    }
}
