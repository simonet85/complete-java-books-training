import 'dart:async';

import 'package:bibliotheque_mobile/domaine/livre.dart';
import 'package:bibliotheque_mobile/donnees/client_bibliotheque.dart';
import 'package:bibliotheque_mobile/etat/alertes_etat.dart';
import 'package:bibliotheque_mobile/etat/catalogue_etat.dart';
import 'package:bibliotheque_mobile/etat/emprunts_etat.dart';
import 'package:flutter_test/flutter_test.dart';

import '../aides/donnees.dart';
import '../aides/faux_client.dart';

void main() {
  group('CatalogueEtat', () {
    test('charge les livres et retombe le drapeau de chargement', () async {
      final etat = CatalogueEtat(FauxClient());
      final futur = etat.charger();
      expect(etat.chargement, isTrue);
      await futur;
      expect(etat.livres, hasLength(2));
      expect(etat.chargement, isFalse);
      expect(etat.erreur, isNull);
    });

    test('garde le message d\'erreur de l\'API', () async {
      final faux = FauxClient()
        ..erreurLivres = const ErreurApi(null, 'API injoignable : refus');
      final etat = CatalogueEtat(faux);
      await etat.charger();
      expect(etat.erreur, 'API injoignable : refus');
      expect(etat.livres, isEmpty);
      expect(etat.chargement, isFalse);
    });

    test('transmet la recherche au client', () async {
      final faux = FauxClient();
      final etat = CatalogueEtat(faux);
      await etat.charger(recherche: 'mis');
      expect(faux.derniereRecherche, 'mis');
      expect(etat.recherche, 'mis');
    });

    test(
      'ignore une réponse ancienne arrivée après une plus récente',
      () async {
        final faux = FauxClient();
        final ancienne = Completer<List<Livre>>();
        final recente = Completer<List<Livre>>();
        faux.attentes.addAll([ancienne, recente]);
        final etat = CatalogueEtat(faux);

        final premier = etat.charger(recherche: '');
        final second = etat.charger(recherche: 'mis');
        recente.complete([miserables]);
        await second;
        ancienne.complete([etranger]);
        await premier;

        expect(etat.livres, [miserables]);
        expect(etat.recherche, 'mis');
        expect(etat.chargement, isFalse);
      },
    );
  });

  group('EmpruntsEtat', () {
    test('charge les prêts et les pénalités', () async {
      final etat = EmpruntsEtat(FauxClient(), 1, horloge: () => maintenant);
      await etat.charger();
      expect(etat.emprunts, hasLength(2));
      expect(etat.penalites, 4.5);
      expect(etat.enRetard.single.id, 1);
      expect(etat.joursDeRetard(etat.emprunts.first), 9);
    });

    test('emprunte puis recharge la liste', () async {
      final faux = FauxClient();
      final etat = EmpruntsEtat(faux, 1, horloge: () => maintenant);
      await etat.charger();
      final emprunt = await etat.emprunter(miserables.isbn);
      expect(emprunt.id, 99);
      expect(etat.emprunts.any((e) => e.id == 99), isTrue);
      expect(faux.dernierEmprunt?.titre, 'Les Misérables');
    });

    test('rend un livre et remet les pénalités à zéro', () async {
      final etat = EmpruntsEtat(FauxClient(), 1, horloge: () => maintenant);
      await etat.charger();
      await etat.rendre(1);
      expect(etat.emprunts.firstWhere((e) => e.id == 1).enCours, isFalse);
      expect(etat.penalites, 0);
      expect(etat.enRetard, isEmpty);
    });

    test('garde l\'erreur quand le serveur refuse un emprunt', () async {
      final faux = FauxClient()
        ..erreurEmprunter = const ErreurApi(409, 'déjà emprunté');
      final etat = EmpruntsEtat(faux, 1, horloge: () => maintenant);
      await expectLater(
        etat.emprunter(miserables.isbn),
        throwsA(isA<ErreurApi>()),
      );
    });
  });

  group('AlertesEtat', () {
    test('charge les notifications et compte les retards', () async {
      final etat = AlertesEtat(FauxClient(), 1);
      await etat.charger();
      expect(etat.nombre, 3);
      expect(etat.retards, 1);
    });

    test('interroge l\'API à chaque battement de la veille', () async {
      final faux = FauxClient();
      final etat = AlertesEtat(faux, 1);
      await etat.charger();
      final avant = faux.appelsAlertes;
      etat.demarrerVeille(periode: const Duration(milliseconds: 40));
      await Future<void>.delayed(const Duration(milliseconds: 130));
      etat.dispose();
      expect(faux.appelsAlertes, greaterThan(avant));
    });
  });
}
