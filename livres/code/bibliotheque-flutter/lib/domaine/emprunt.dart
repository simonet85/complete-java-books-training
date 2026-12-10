import 'dates.dart';

/// Un prêt en cours ou rendu. Les dates arrivent en ISO 8601.
class Emprunt {
  const Emprunt({
    required this.id,
    required this.isbn,
    required this.titre,
    required this.idMembre,
    required this.debut,
    required this.finPrevue,
    this.retour,
  });

  final int id;
  final String isbn;
  final String titre;
  final int idMembre;
  final DateTime debut;
  final DateTime finPrevue;
  final DateTime? retour;

  bool get enCours => retour == null;

  int joursDeRetard(DateTime maintenant) {
    if (!enCours) return 0;
    final jours = Dates.joursEntre(finPrevue, maintenant);
    return jours > 0 ? jours : 0;
  }

  factory Emprunt.depuisJson(Map<String, dynamic> json) {
    final retour = json['retour'] as String?;
    return Emprunt(
      id: json['id'] as int,
      isbn: json['isbn'] as String,
      titre: json['titre'] as String,
      idMembre: json['idMembre'] as int,
      debut: DateTime.parse(json['debut'] as String),
      finPrevue: DateTime.parse(json['finPrevue'] as String),
      retour: retour == null ? null : DateTime.parse(retour),
    );
  }

  @override
  String toString() =>
      'Emprunt($id, $titre, ${enCours ? "en cours" : "rendu"})';
}
