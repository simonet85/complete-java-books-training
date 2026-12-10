import 'dart:convert';

import 'package:bibliotheque_mobile/donnees/api_bibliotheque.dart';
import 'package:bibliotheque_mobile/donnees/client_bibliotheque.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

http.Response _json(Object? corps, [int statut = 200]) => http.Response.bytes(
  utf8.encode(jsonEncode(corps)),
  statut,
  headers: {'content-type': 'application/json; charset=utf-8'},
);

Map<String, Object?> _livreJson({bool disponible = true}) => {
  'isbn': '9782253096337',
  'titre': 'Les Misérables',
  'auteur': 'Victor Hugo',
  'genre': 'roman',
  'annee': 1862,
  'disponible': disponible,
};

void main() {
  final base = Uri.parse('http://api.test');

  test('liste les livres et transmet la recherche', () async {
    late Uri vue;
    final api = ApiBibliotheque(
      base: base,
      client: MockClient((requete) async {
        vue = requete.url;
        return _json([_livreJson()]);
      }),
    );
    final livres = await api.listerLivres(recherche: 'mis');
    expect(vue.path, '/livres');
    expect(vue.queryParameters['titre'], 'mis');
    expect(livres.single.titre, 'Les Misérables');
  });

  test('traduit un 404 et son ProblemDetail', () async {
    final api = ApiBibliotheque(
      base: base,
      client: MockClient(
        (_) async => _json({
          'status': 404,
          'detail': 'aucun livre avec l\'ISBN 978',
        }, 404),
      ),
    );
    await expectLater(
      api.trouverLivre('978'),
      throwsA(
        isA<ErreurApi>()
            .having((e) => e.statut, 'statut', 404)
            .having(
              (e) => e.message,
              'message',
              'aucun livre avec l\'ISBN 978',
            ),
      ),
    );
  });

  test('traduit un 409 d\'emprunt', () async {
    late String corps;
    final api = ApiBibliotheque(
      base: base,
      client: MockClient((requete) async {
        corps = requete.body;
        return _json({
          'status': 409,
          'detail': '« Les Misérables » est déjà emprunté',
        }, 409);
      }),
    );
    await expectLater(
      api.emprunter('9782253096337', 1),
      throwsA(
        isA<ErreurApi>()
            .having((e) => e.statut, 'statut', 409)
            .having(
              (e) => e.message,
              'message',
              '« Les Misérables » est déjà emprunté',
            ),
      ),
    );
    final envoye = jsonDecode(corps) as Map<String, dynamic>;
    expect(envoye['isbn'], '9782253096337');
    expect(envoye['idMembre'], 1);
  });

  test('refuse une réponse qui n\'est pas du JSON', () async {
    final api = ApiBibliotheque(
      base: base,
      client: MockClient((_) async => http.Response('pas du json', 200)),
    );
    await expectLater(
      api.listerLivres(),
      throwsA(
        isA<ErreurApi>().having(
          (e) => e.message,
          'message',
          'réponse illisible du serveur',
        ),
      ),
    );
  });

  test('abandonne après le délai', () async {
    final api = ApiBibliotheque(
      base: base,
      delai: const Duration(milliseconds: 30),
      client: MockClient((_) async {
        await Future<void>.delayed(const Duration(milliseconds: 200));
        return _json([]);
      }),
    );
    await expectLater(api.listerLivres(), throwsA(isA<DelaiDepasse>()));
  });

  test('lit les pénalités et les notifications', () async {
    final api = ApiBibliotheque(
      base: base,
      client: MockClient((requete) async {
        if (requete.url.path == '/emprunts/penalites/1') {
          return _json({'idMembre': 1, 'montant': 4.5});
        }
        return _json([
          {
            'id': 'retard-1',
            'niveau': 'retard',
            'message': '« L\'Étranger » : 9 jours de retard',
            'date': '2026-12-01',
            'isbn': '9782070360024',
          },
        ]);
      }),
    );
    expect(await api.penalites(1), 4.5);
    final alertes = await api.alertes(1);
    expect(alertes.single.message, '« L\'Étranger » : 9 jours de retard');
  });

  test('ajoute le jeton du compte aux requêtes', () async {
    String? entete;
    final api = ApiBibliotheque(
      base: base,
      jeton: () async => 'jeton-de-test',
      client: MockClient((requete) async {
        entete = requete.headers['Authorization'];
        return _json([]);
      }),
    );
    await api.listerLivres();
    expect(entete, 'Bearer jeton-de-test');
  });

  test('signale une API injoignable', () async {
    final api = ApiBibliotheque(
      base: base,
      client: MockClient(
        (_) async => throw http.ClientException('connexion refusée'),
      ),
    );
    await expectLater(
      api.listerLivres(),
      throwsA(
        isA<ErreurApi>()
            .having((e) => e.statut, 'statut', isNull)
            .having((e) => e.message, 'message', contains('API injoignable')),
      ),
    );
  });
}
