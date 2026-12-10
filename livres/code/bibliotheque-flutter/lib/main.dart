import 'package:material_ui/material_ui.dart';
import 'package:flutter/semantics.dart';

import 'app.dart';
import 'config.dart';
import 'donnees/api_bibliotheque.dart';

// Le handle doit rester vivant pour que la sémantique ne soit pas libérée.
// ignore: unused_element
SemanticsHandle? _semantique;

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  if (Config.semantique) {
    _semantique = SemanticsBinding.instance.ensureSemantics();
  }
  runApp(
    BibliothequeApp(
      client: ApiBibliotheque(base: Config.apiBaseUrl, delai: Config.delaiHttp),
      idMembre: Config.idMembre,
    ),
  );
}
