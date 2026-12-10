import 'dart:async';

import 'package:flutter/foundation.dart';

import '../domaine/alerte.dart';
import '../donnees/client_bibliotheque.dart';

/// Les notifications de l'adhérent, rafraîchies périodiquement.
class AlertesEtat extends ChangeNotifier {
  AlertesEtat(this._client, this.idMembre);

  final ClientBibliotheque _client;
  final int idMembre;

  List<Alerte> _alertes = const [];
  bool _chargement = false;
  String? _erreur;
  Timer? _minuterie;
  int _version = 0;

  List<Alerte> get alertes => _alertes;
  bool get chargement => _chargement;
  String? get erreur => _erreur;
  int get nombre => _alertes.length;
  int get retards =>
      _alertes.where((a) => a.niveau == NiveauAlerte.retard).length;

  Future<void> charger({bool silencieux = false}) async {
    final version = ++_version;
    if (!silencieux) {
      _chargement = true;
      _erreur = null;
      notifyListeners();
    }
    try {
      final alertes = await _client.alertes(idMembre);
      if (version != _version) return;
      _alertes = alertes;
      _erreur = null;
    } on ErreurApi catch (e) {
      if (version == _version) _erreur = e.message;
    } on DelaiDepasse catch (e) {
      if (version == _version) _erreur = e.toString();
    } finally {
      if (version == _version) {
        _chargement = false;
        notifyListeners();
      }
    }
  }

  /// Interroge l'API toutes les [periode] : c'est le seul moyen simple de
  /// recevoir un rappel sans service de notifications push.
  void demarrerVeille({Duration periode = const Duration(seconds: 30)}) {
    _minuterie?.cancel();
    _minuterie = Timer.periodic(periode, (_) => charger(silencieux: true));
  }

  @override
  void dispose() {
    _minuterie?.cancel();
    super.dispose();
  }
}
