/// Gravité d'une notification affichée à l'adhérent.
enum NiveauAlerte {
  info,
  avertissement,
  retard;

  static NiveauAlerte depuis(String? valeur) => switch (valeur) {
    'retard' => NiveauAlerte.retard,
    'avertissement' => NiveauAlerte.avertissement,
    _ => NiveauAlerte.info,
  };

  String get libelle => switch (this) {
    NiveauAlerte.info => 'Information',
    NiveauAlerte.avertissement => 'Échéance proche',
    NiveauAlerte.retard => 'Retard',
  };
}

class Alerte {
  const Alerte({
    required this.id,
    required this.niveau,
    required this.message,
    required this.date,
    this.isbn,
  });

  final String id;
  final NiveauAlerte niveau;
  final String message;
  final DateTime date;
  final String? isbn;

  factory Alerte.depuisJson(Map<String, dynamic> json) => Alerte(
    id: json['id'] as String,
    niveau: NiveauAlerte.depuis(json['niveau'] as String?),
    message: json['message'] as String,
    date: DateTime.parse(json['date'] as String),
    isbn: json['isbn'] as String?,
  );

  @override
  String toString() => 'Alerte($id, ${niveau.name})';
}
