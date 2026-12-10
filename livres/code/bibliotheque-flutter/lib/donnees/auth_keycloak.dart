import 'dart:convert';

import 'package:http/http.dart' as http;

import 'client_bibliotheque.dart';

/// Échange le couple utilisateur/mot de passe contre un jeton OAuth2 Keycloak.
///
/// Le jeton est gardé en mémoire et renouvelé un peu avant son expiration.
/// En production, on préférerait le flux avec redirection et PKCE ; le flux
/// « mot de passe » suffit à un atelier et reste limité à un client public.
class AuthKeycloak {
  AuthKeycloak({
    required this.base,
    required this.realm,
    required this.clientId,
    required this.utilisateur,
    required this.motDePasse,
    http.Client? client,
    this.marge = const Duration(seconds: 30),
  }) : _http = client ?? http.Client();

  final Uri base;
  final String realm;
  final String clientId;
  final String utilisateur;
  final String motDePasse;
  final Duration marge;
  final http.Client _http;

  String? _jeton;
  DateTime? _expire;

  Future<String> jeton() async {
    final maintenant = DateTime.now();
    if (_jeton != null && _expire != null && maintenant.isBefore(_expire!)) {
      return _jeton!;
    }

    final uri = base.replace(
      path: '/realms/$realm/protocol/openid-connect/token',
    );
    final reponse = await _http.post(
      uri,
      headers: const {'Content-Type': 'application/x-www-form-urlencoded'},
      body: {
        'grant_type': 'password',
        'client_id': clientId,
        'username': utilisateur,
        'password': motDePasse,
        'scope': 'openid',
      },
    );
    final corps = utf8.decode(reponse.bodyBytes);
    final json = corps.isEmpty ? null : jsonDecode(corps);
    if (reponse.statusCode < 200 || reponse.statusCode >= 300) {
      final detail = json is Map && json['error_description'] is String
          ? json['error_description'] as String
          : 'HTTP ${reponse.statusCode}';
      throw ErreurApi(reponse.statusCode, 'Keycloak : $detail');
    }
    if (json is! Map || json['access_token'] is! String) {
      throw const ErreurApi(null, 'Keycloak : jeton absent de la réponse');
    }
    final secondes = json['expires_in'];
    final duree = secondes is num ? secondes.toInt() : 300;
    _jeton = json['access_token'] as String;
    _expire = maintenant.add(Duration(seconds: duree)).subtract(marge);
    return _jeton!;
  }
}
