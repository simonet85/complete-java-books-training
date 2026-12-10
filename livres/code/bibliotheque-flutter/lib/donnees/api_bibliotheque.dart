import 'dart:async';
import 'dart:convert';

import 'package:http/http.dart' as http;

import '../domaine/alerte.dart';
import '../domaine/emprunt.dart';
import '../domaine/livre.dart';
import 'client_bibliotheque.dart';

/// Le client HTTP de l'API de la bibliothèque.
///
/// Toutes les erreurs sortent sous deux formes seulement : [ErreurApi] pour une
/// réponse du serveur, [DelaiDepasse] quand le réseau ne répond pas à temps.
class ApiBibliotheque implements ClientBibliotheque {
  ApiBibliotheque({
    required Uri base,
    http.Client? client,
    this.jeton,
    Duration delai = const Duration(seconds: 5),
  }) : _base = base,
       _http = client ?? http.Client(),
       _delai = delai;

  final Uri _base;
  final http.Client _http;
  final Future<String?> Function()? jeton;
  final Duration _delai;

  Future<Map<String, String>> _entetes({bool json = false}) async {
    final entetes = <String, String>{};
    if (json) {
      entetes['Content-Type'] = 'application/json; charset=utf-8';
    }
    final valeur = await jeton?.call();
    if (valeur != null) {
      entetes['Authorization'] = 'Bearer $valeur';
    }
    return entetes;
  }

  Uri _uri(String chemin, [Map<String, String>? requete]) =>
      _base.replace(path: chemin, queryParameters: requete);

  Future<dynamic> _obtenir(
    String chemin, {
    Map<String, String>? requete,
  }) async {
    try {
      final reponse = await _http
          .get(_uri(chemin, requete), headers: await _entetes())
          .timeout(_delai);
      return _lire(reponse);
    } on TimeoutException {
      throw DelaiDepasse(_delai);
    } on http.ClientException catch (e) {
      throw ErreurApi(null, 'API injoignable : ${e.message}');
    }
  }

  Future<dynamic> _envoyer(String chemin, Map<String, Object?> corps) async {
    try {
      final reponse = await _http
          .post(
            _uri(chemin),
            headers: await _entetes(json: true),
            body: jsonEncode(corps),
          )
          .timeout(_delai);
      return _lire(reponse);
    } on TimeoutException {
      throw DelaiDepasse(_delai);
    } on http.ClientException catch (e) {
      throw ErreurApi(null, 'API injoignable : ${e.message}');
    }
  }

  dynamic _lire(http.Response reponse) {
    final corps = utf8.decode(reponse.bodyBytes);
    dynamic json;
    try {
      json = corps.isEmpty ? null : jsonDecode(corps);
    } on FormatException {
      throw ErreurApi(reponse.statusCode, 'réponse illisible du serveur');
    }
    if (reponse.statusCode < 200 || reponse.statusCode >= 300) {
      final message = json is Map && json['detail'] is String
          ? json['detail'] as String
          : 'HTTP ${reponse.statusCode}';
      throw ErreurApi(reponse.statusCode, message);
    }
    return json;
  }

  List<T> _liste<T>(dynamic json, T Function(Map<String, dynamic>) depuis) {
    if (json is! List) {
      throw const ErreurApi(null, 'liste attendue');
    }
    try {
      return json
          .map((element) => depuis(element as Map<String, dynamic>))
          .toList(growable: false);
    } on FormatException catch (e) {
      throw ErreurApi(null, 'fiche illisible : ${e.message}');
    } on TypeError {
      throw const ErreurApi(null, 'fiche illisible : champs manquants');
    }
  }

  @override
  Future<List<Livre>> listerLivres({String? recherche}) async {
    final texte = recherche?.trim() ?? '';
    final json = await _obtenir(
      '/livres',
      requete: texte.isEmpty ? null : {'titre': texte},
    );
    return _liste(json, Livre.depuisJson);
  }

  @override
  Future<Livre> trouverLivre(String isbn) async {
    final json = await _obtenir('/livres/$isbn');
    try {
      return Livre.depuisJson(json as Map<String, dynamic>);
    } on FormatException catch (e) {
      throw ErreurApi(null, 'fiche illisible : ${e.message}');
    }
  }

  @override
  Future<List<Emprunt>> empruntsDuMembre(int idMembre) async {
    final json = await _obtenir('/emprunts/membre/$idMembre');
    return _liste(json, Emprunt.depuisJson);
  }

  @override
  Future<Emprunt> emprunter(String isbn, int idMembre) async {
    final json = await _envoyer('/emprunts', {
      'isbn': isbn,
      'idMembre': idMembre,
    });
    return Emprunt.depuisJson(json as Map<String, dynamic>);
  }

  @override
  Future<Emprunt> rendre(int idEmprunt) async {
    final json = await _envoyer('/emprunts/$idEmprunt/retour', const {});
    return Emprunt.depuisJson(json as Map<String, dynamic>);
  }

  @override
  Future<double> penalites(int idMembre) async {
    final json = await _obtenir('/emprunts/penalites/$idMembre');
    final montant = (json as Map<String, dynamic>)['montant'];
    if (montant is! num) {
      throw const ErreurApi(null, 'montant de pénalités illisible');
    }
    return montant.toDouble();
  }

  @override
  Future<List<Alerte>> alertes(int idMembre) async {
    final json = await _obtenir(
      '/notifications',
      requete: {'idMembre': '$idMembre'},
    );
    return _liste(json, Alerte.depuisJson);
  }
}
