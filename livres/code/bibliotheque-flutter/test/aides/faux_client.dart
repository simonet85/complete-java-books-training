import 'dart:async';

import 'package:bibliotheque_mobile/domaine/alerte.dart';
import 'package:bibliotheque_mobile/domaine/emprunt.dart';
import 'package:bibliotheque_mobile/domaine/livre.dart';
import 'package:bibliotheque_mobile/donnees/client_bibliotheque.dart';

import 'donnees.dart';

/// Doublure de l'API : réponses immédiates, erreurs programmables.
class FauxClient implements ClientBibliotheque {
  FauxClient({
    List<Livre>? livres,
    List<Emprunt>? emprunts,
    List<Alerte>? alertes,
  }) : livres = livres ?? [etranger, miserables],
       emprunts = emprunts ?? [empruntRetard, empruntRendu],
       notifications = alertes ?? alertesDemo;

  List<Livre> livres;
  List<Emprunt> emprunts;
  List<Alerte> notifications;
  double penalitesValeur = 4.5;

  Object? erreurLivres;
  Object? erreurEmprunter;
  Object? erreurRendre;

  int appelsLivres = 0;
  int appelsAlertes = 0;
  int appelsEmprunts = 0;
  String? derniereRecherche;
  Emprunt? dernierEmprunt;
  final List<Completer<List<Livre>>> attentes = [];

  @override
  Future<List<Livre>> listerLivres({String? recherche}) {
    appelsLivres++;
    derniereRecherche = recherche;
    if (erreurLivres != null) return Future.error(erreurLivres!);
    if (attentes.isNotEmpty) return attentes.removeAt(0).future;
    final texte = recherche?.toLowerCase() ?? '';
    return Future.value(
      livres.where((l) => l.titre.toLowerCase().contains(texte)).toList(),
    );
  }

  @override
  Future<Livre> trouverLivre(String isbn) {
    final trouve = livres.where((l) => l.isbn == isbn).toList();
    if (trouve.isEmpty) {
      return Future.error(const ErreurApi(404, 'aucun livre avec cet ISBN'));
    }
    return Future.value(trouve.first);
  }

  @override
  Future<List<Emprunt>> empruntsDuMembre(int idMembre) {
    appelsEmprunts++;
    return Future.value(List.of(emprunts));
  }

  @override
  Future<Emprunt> emprunter(String isbn, int idMembre) {
    if (erreurEmprunter != null) return Future.error(erreurEmprunter!);
    final livre = livres.firstWhere((l) => l.isbn == isbn);
    final emprunt = Emprunt(
      id: 99,
      isbn: isbn,
      titre: livre.titre,
      idMembre: idMembre,
      debut: maintenant,
      finPrevue: maintenant.add(const Duration(days: 21)),
    );
    emprunts = [...emprunts, emprunt];
    livres = [
      for (final l in livres)
        if (l.isbn == isbn) l.avecDisponibilite(false) else l,
    ];
    dernierEmprunt = emprunt;
    return Future.value(emprunt);
  }

  @override
  Future<Emprunt> rendre(int idEmprunt) {
    if (erreurRendre != null) return Future.error(erreurRendre!);
    final ancien = emprunts.firstWhere((e) => e.id == idEmprunt);
    final rendu = Emprunt(
      id: ancien.id,
      isbn: ancien.isbn,
      titre: ancien.titre,
      idMembre: ancien.idMembre,
      debut: ancien.debut,
      finPrevue: ancien.finPrevue,
      retour: maintenant,
    );
    emprunts = [for (final e in emprunts) e.id == idEmprunt ? rendu : e];
    penalitesValeur = 0;
    return Future.value(rendu);
  }

  @override
  Future<double> penalites(int idMembre) => Future.value(penalitesValeur);

  @override
  Future<List<Alerte>> alertes(int idMembre) {
    appelsAlertes++;
    return Future.value(List.of(notifications));
  }
}
