import '../domaine/alerte.dart';
import '../domaine/emprunt.dart';
import '../domaine/livre.dart';

/// Le contrat dont l'interface dépend. Les tests fournissent une doublure.
abstract interface class ClientBibliotheque {
  Future<List<Livre>> listerLivres({String? recherche});

  Future<Livre> trouverLivre(String isbn);

  Future<List<Emprunt>> empruntsDuMembre(int idMembre);

  Future<Emprunt> emprunter(String isbn, int idMembre);

  Future<Emprunt> rendre(int idEmprunt);

  Future<double> penalites(int idMembre);

  Future<List<Alerte>> alertes(int idMembre);
}

/// Une réponse d'erreur de l'API, déjà traduite en message lisible.
class ErreurApi implements Exception {
  const ErreurApi(this.statut, this.message);

  final int? statut; // null quand la requête n'a pas abouti
  final String message;

  @override
  String toString() => message;
}

class DelaiDepasse implements Exception {
  const DelaiDepasse(this.delai);

  final Duration delai;

  @override
  String toString() =>
      'pas de réponse après ${delai.inSeconds} s : vérifiez le réseau ou l\'API';
}
