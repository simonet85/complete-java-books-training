import 'package:material_ui/material_ui.dart';
import 'package:flutter/semantics.dart';

import 'app.dart';
import 'config.dart';
import 'donnees/api_bibliotheque.dart';
import 'donnees/auth_keycloak.dart';

// Le handle doit rester vivant pour que la sémantique ne soit pas libérée.
// ignore: unused_element
SemanticsHandle? _semantique;

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  if (Config.semantique) {
    _semantique = SemanticsBinding.instance.ensureSemantics();
  }
  final auth = Config.authentification
      ? AuthKeycloak(
          base: Uri.parse(Config.keycloakUrl),
          realm: Config.keycloakRealm,
          clientId: Config.keycloakClient,
          utilisateur: Config.keycloakUtilisateur,
          motDePasse: Config.keycloakMotDePasse,
        )
      : null;
  runApp(
    BibliothequeApp(
      client: ApiBibliotheque(
        base: Config.apiBaseUrl,
        delai: Config.delaiHttp,
        jeton: auth?.jeton,
      ),
      idMembre: Config.idMembre,
    ),
  );
}
