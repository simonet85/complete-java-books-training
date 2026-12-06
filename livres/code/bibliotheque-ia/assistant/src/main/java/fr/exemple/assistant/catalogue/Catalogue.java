package fr.exemple.assistant.catalogue;

import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Le catalogue de la bibliothèque, en mémoire : ce tome parle d'IA, pas de base de données
 * (les tomes 2 et 10 ont la version avec Oracle). Les résumés sont écrits pour ce livre.
 */
@Component
public class Catalogue {

    private final List<Livre> livres = List.of(
            new Livre("9782070360024", "L'Étranger", "Albert Camus", "roman", 1942,
                    "Un employé d'Alger, indifférent à tout, commet un meurtre sur une plage et se retrouve jugé autant pour son caractère que pour son acte.", false),
            new Livre("9782253004226", "Germinal", "Émile Zola", "roman", 1885,
                    "Dans les mines du Nord, un jeune ouvrier mène une grève contre la misère et la compagnie minière.", true),
            new Livre("9782070408504", "Candide", "Voltaire", "conte", 1759,
                    "Un jeune homme naïf parcourt le monde de catastrophe en catastrophe et apprend à se méfier de l'optimisme.", true),
            new Livre("9782253096337", "Les Misérables", "Victor Hugo", "roman", 1862,
                    "Un ancien forçat cherche à se racheter pendant qu'un policier le poursuit, dans la France du XIXe siècle.", true),
            new Livre("9782253009689", "Notre-Dame de Paris", "Victor Hugo", "roman", 1831,
                    "Autour de la cathédrale, au Moyen Âge, un sonneur difforme aime une jeune danseuse que tout le monde convoite.", false),
            new Livre("9782070612758", "Le Petit Prince", "Antoine de Saint-Exupéry", "conte", 1943,
                    "Un aviateur perdu dans le désert rencontre un enfant venu d'une autre planète, qui lui parle d'amitié.", true),
            new Livre("9782253010692", "Vingt mille lieues sous les mers", "Jules Verne", "aventure", 1870,
                    "Trois naufragés deviennent les prisonniers du capitaine Nemo, à bord d'un sous-marin qui fait le tour des océans.", true),
            new Livre("9782253008095", "Les Trois Mousquetaires", "Alexandre Dumas", "aventure", 1844,
                    "Un jeune Gascon monte à Paris, se lie avec trois soldats du roi et déjoue les intrigues du cardinal.", true),
            new Livre("9782266214250", "Une si longue lettre", "Mariama Bâ", "roman", 1979,
                    "Une veuve sénégalaise écrit à son amie et revient sur son mariage, la polygamie et la place des femmes.", true),
            new Livre("9782266156585", "L'Enfant noir", "Camara Laye", "récit", 1953,
                    "Un enfant grandit en Haute-Guinée entre la forge de son père et l'école, puis part étudier loin des siens.", true),
            new Livre("9782020259897", "Les Soleils des indépendances", "Ahmadou Kourouma", "roman", 1968,
                    "Un prince malinké déchu tente de garder sa dignité dans l'Afrique de l'Ouest qui vient d'être indépendante.", false),
            new Livre("9782253004219", "Madame Bovary", "Gustave Flaubert", "roman", 1857,
                    "Une femme de province, nourrie de romans, s'ennuie dans son mariage et se perd en rêves et en dettes.", true));

    public List<Livre> tous() {
        return livres;
    }

    public Optional<Livre> parIsbn(String isbn) {
        return livres.stream().filter(l -> l.isbn().equals(isbn)).findFirst();
    }

    /** Recherche sans tenir compte des majuscules ni des accents : « hugo » trouve « Victor Hugo ». */
    public List<Livre> parAuteur(String auteur) {
        String cherche = simplifier(auteur);
        return livres.stream().filter(l -> simplifier(l.auteur()).contains(cherche)).toList();
    }

    public List<Livre> parGenre(String genre) {
        String cherche = simplifier(genre);
        return livres.stream().filter(l -> simplifier(l.genre()).equals(cherche)).toList();
    }

    static String simplifier(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }
}
