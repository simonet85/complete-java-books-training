import 'package:flutter/foundation.dart';

import '../domaine/livre.dart';
import '../donnees/client_bibliotheque.dart';

/// L'état du catalogue : données, chargement, erreur et recherche courante.
class CatalogueEtat extends ChangeNotifier {
  CatalogueEtat(this._client);

  final ClientBibliotheque _client;

  List<Livre> _livres = const [];
  bool _chargement = false;
  String? _erreur;
  String _recherche = '';
  int _version = 0;

  List<Livre> get livres => _livres;
  bool get chargement => _chargement;
  String? get erreur => _erreur;
  String get recherche => _recherche;

  Future<void> charger({String? recherche}) async {
    final texte = recherche ?? _recherche;
    _recherche = texte;
    final version = ++_version;
    _chargement = true;
    _erreur = null;
    notifyListeners();

    try {
      final livres = await _client.listerLivres(recherche: texte);
      if (version != _version) {
        return; // une réponse plus récente a pris la main
      }
      _livres = livres;
    } on ErreurApi catch (e) {
      if (version != _version) return;
      _erreur = e.message;
    } on DelaiDepasse catch (e) {
      if (version != _version) return;
      _erreur = e.toString();
    } finally {
      if (version == _version) {
        _chargement = false;
        notifyListeners();
      }
    }
  }
}
