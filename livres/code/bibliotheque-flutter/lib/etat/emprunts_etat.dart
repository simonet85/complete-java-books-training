import 'package:flutter/foundation.dart';

import '../domaine/emprunt.dart';
import '../donnees/client_bibliotheque.dart';

/// Les prêts de l'adhérent connecté et ses pénalités.
class EmpruntsEtat extends ChangeNotifier {
  EmpruntsEtat(this._client, this.idMembre, {DateTime Function()? horloge})
    : _horloge = horloge ?? DateTime.now;

  final ClientBibliotheque _client;
  final int idMembre;
  final DateTime Function() _horloge;

  List<Emprunt> _emprunts = const [];
  double _penalites = 0;
  bool _chargement = false;
  String? _erreur;

  List<Emprunt> get emprunts => _emprunts;
  double get penalites => _penalites;
  bool get chargement => _chargement;
  String? get erreur => _erreur;

  int joursDeRetard(Emprunt emprunt) => emprunt.joursDeRetard(_horloge());

  List<Emprunt> get enRetard =>
      _emprunts.where((e) => joursDeRetard(e) > 0).toList();

  Future<void> charger() async {
    _chargement = true;
    _erreur = null;
    notifyListeners();
    try {
      final resultats = await Future.wait([
        _client.empruntsDuMembre(idMembre),
        _client.penalites(idMembre),
      ]);
      _emprunts = resultats[0] as List<Emprunt>;
      _penalites = resultats[1] as double;
    } on ErreurApi catch (e) {
      _erreur = e.message;
    } on DelaiDepasse catch (e) {
      _erreur = e.toString();
    } finally {
      _chargement = false;
      notifyListeners();
    }
  }

  Future<Emprunt> emprunter(String isbn) async {
    final emprunt = await _client.emprunter(isbn, idMembre);
    await charger();
    return emprunt;
  }

  Future<void> rendre(int idEmprunt) async {
    await _client.rendre(idEmprunt);
    await charger();
  }
}
