final _isbn13 = RegExp(r'^\d{13}$');

/// Un livre du catalogue, tel que l'API le publie.
class Livre {
  const Livre({
    required this.isbn,
    required this.titre,
    required this.auteur,
    required this.annee,
    this.genre,
    this.disponible = true,
  });

  final String isbn;
  final String titre;
  final String auteur;
  final int annee;
  final String? genre;
  final bool disponible;

  factory Livre.depuisJson(Map<String, dynamic> json) {
    final isbn = json['isbn'];
    final titre = json['titre'];
    final auteur = json['auteur'];
    final annee = json['annee'];
    if (isbn is! String || !_isbn13.hasMatch(isbn)) {
      throw const FormatException('ISBN attendu : 13 chiffres');
    }
    if (titre is! String || titre.trim().isEmpty) {
      throw const FormatException('titre absent');
    }
    if (auteur is! String || auteur.trim().isEmpty) {
      throw const FormatException('auteur absent');
    }
    if (annee is! int || annee <= 0) {
      throw const FormatException('année invalide');
    }
    return Livre(
      isbn: isbn,
      titre: titre,
      auteur: auteur,
      annee: annee,
      genre: json['genre'] as String?,
      disponible: json['disponible'] as bool? ?? true,
    );
  }

  Livre avecDisponibilite(bool valeur) => Livre(
    isbn: isbn,
    titre: titre,
    auteur: auteur,
    annee: annee,
    genre: genre,
    disponible: valeur,
  );

  @override
  bool operator ==(Object other) =>
      other is Livre &&
      other.isbn == isbn &&
      other.titre == titre &&
      other.auteur == auteur &&
      other.annee == annee &&
      other.genre == genre &&
      other.disponible == disponible;

  @override
  int get hashCode =>
      Object.hash(isbn, titre, auteur, annee, genre, disponible);

  @override
  String toString() => 'Livre($isbn, $titre)';
}
