import 'dart:convert';

import 'package:bibliotheque_mobile/donnees/auth_keycloak.dart';
import 'package:bibliotheque_mobile/donnees/client_bibliotheque.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

AuthKeycloak _auth(http.Client client) => AuthKeycloak(
  base: Uri.parse('http://keycloak.test'),
  realm: 'bibliotheque',
  clientId: 'bibliotheque-api',
  utilisateur: 'koffi',
  motDePasse: 'koffi',
  client: client,
);

http.Response _json(Object corps, int statut) => http.Response.bytes(
  utf8.encode(jsonEncode(corps)),
  statut,
  headers: {'content-type': 'application/json; charset=utf-8'},
);

void main() {
  test('échange le couple contre un jeton et le met en cache', () async {
    var appels = 0;
    var corps = <String, String>{};
    final auth = _auth(
      MockClient((requete) async {
        appels++;
        corps = requete.bodyFields;
        return _json({'access_token': 'jeton-1', 'expires_in': 300}, 200);
      }),
    );

    expect(await auth.jeton(), 'jeton-1');
    expect(await auth.jeton(), 'jeton-1');
    expect(appels, 1);
    expect(corps['grant_type'], 'password');
    expect(corps['client_id'], 'bibliotheque-api');
    expect(corps['username'], 'koffi');
  });

  test('rapporte le refus de Keycloak', () async {
    final auth = _auth(
      MockClient(
        (_) async =>
            _json({'error_description': 'Invalid user credentials'}, 401),
      ),
    );

    await expectLater(
      auth.jeton(),
      throwsA(
        isA<ErreurApi>()
            .having((e) => e.statut, 'statut', 401)
            .having(
              (e) => e.message,
              'message',
              contains('Invalid user credentials'),
            ),
      ),
    );
  });
}
