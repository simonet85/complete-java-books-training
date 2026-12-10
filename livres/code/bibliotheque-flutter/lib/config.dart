/// Paramètres d'exécution, fixés à la compilation par --dart-define.
class Config {
  static final Uri apiBaseUrl = Uri.parse(
    const String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'http://127.0.0.1:8093',
    ),
  );

  static const int idMembre = int.fromEnvironment('ID_MEMBRE', defaultValue: 1);

  /// Active l'arbre d'accessibilité : nécessaire pour piloter l'application web
  /// depuis Playwright (le rendu Flutter web est un canvas sans DOM sinon).
  static const bool semantique = bool.fromEnvironment(
    'ACTIVER_SEMANTIQUE',
    defaultValue: false,
  );

  static const Duration delaiHttp = Duration(seconds: 5);
  static const Duration periodeVeille = Duration(seconds: 30);
}
