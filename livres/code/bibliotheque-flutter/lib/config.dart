/// Paramètres d'exécution, fixés à la compilation par --dart-define.
class Config {
  static final Uri apiBaseUrl = Uri.parse(
    const String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'http://127.0.0.1:8093',
    ),
  );

  static const int idMembre = int.fromEnvironment('ID_MEMBRE', defaultValue: 1);

  /// Authentification Keycloak (vide en mode démonstration).
  static const String keycloakUrl = String.fromEnvironment('KEYCLOAK_URL');
  static const String keycloakRealm = String.fromEnvironment(
    'KEYCLOAK_REALM',
    defaultValue: 'bibliotheque',
  );
  static const String keycloakClient = String.fromEnvironment(
    'KEYCLOAK_CLIENT',
    defaultValue: 'bibliotheque-api',
  );
  static const String keycloakUtilisateur = String.fromEnvironment(
    'KEYCLOAK_USER',
  );
  static const String keycloakMotDePasse = String.fromEnvironment(
    'KEYCLOAK_PASSWORD',
  );

  static bool get authentification => keycloakUrl.isNotEmpty;

  /// Active l'arbre d'accessibilité : nécessaire pour piloter l'application web
  /// depuis Playwright (le rendu Flutter web est un canvas sans DOM sinon).
  static const bool semantique = bool.fromEnvironment(
    'ACTIVER_SEMANTIQUE',
    defaultValue: false,
  );

  static const Duration delaiHttp = Duration(seconds: 5);
  static const Duration periodeVeille = Duration(seconds: 30);
}
