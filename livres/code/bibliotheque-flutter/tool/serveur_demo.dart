// Serveur de démonstration de l'API de la bibliothèque.
//
// Usage : dart run tool/serveur_demo.dart [--port 8093] [--date 2026-12-10]
//
// Il reprend le contrat du tome 10 (/livres, /emprunts, /notifications) avec
// deux ajouts utiles au mobile : le champ disponible et la liste des emprunts
// d'un membre. Aucune base : l'état vit en mémoire et se remet à zéro par
// POST /admin/reset.
import 'dart:async';
import 'dart:convert';
import 'dart:io';

const _livres = [
  <String, Object?>{
    'isbn': '9782070360024',
    'titre': 'L\'Étranger',
    'auteur': 'Albert Camus',
    'genre': 'roman',
    'annee': 1942,
  },
  <String, Object?>{
    'isbn': '9782253004226',
    'titre': 'Germinal',
    'auteur': 'Émile Zola',
    'genre': 'roman',
    'annee': 1885,
  },
  <String, Object?>{
    'isbn': '9782070408504',
    'titre': 'Candide',
    'auteur': 'Voltaire',
    'genre': 'conte',
    'annee': 1759,
  },
  <String, Object?>{
    'isbn': '9782253096337',
    'titre': 'Les Misérables',
    'auteur': 'Victor Hugo',
    'genre': 'roman',
    'annee': 1862,
  },
  <String, Object?>{
    'isbn': '9782253009689',
    'titre': 'Notre-Dame de Paris',
    'auteur': 'Victor Hugo',
    'genre': 'roman',
    'annee': 1831,
  },
  <String, Object?>{
    'isbn': '9782070612758',
    'titre': 'Le Petit Prince',
    'auteur': 'Antoine de Saint-Exupéry',
    'genre': 'conte',
    'annee': 1943,
  },
  <String, Object?>{
    'isbn': '9782253010692',
    'titre': 'Vingt mille lieues sous les mers',
    'auteur': 'Jules Verne',
    'genre': 'aventure',
    'annee': 1870,
  },
  <String, Object?>{
    'isbn': '9782253008095',
    'titre': 'Les Trois Mousquetaires',
    'auteur': 'Alexandre Dumas',
    'genre': 'aventure',
    'annee': 1844,
  },
  <String, Object?>{
    'isbn': '9782266214250',
    'titre': 'Une si longue lettre',
    'auteur': 'Mariama Bâ',
    'genre': 'roman',
    'annee': 1979,
  },
  <String, Object?>{
    'isbn': '9782266156585',
    'titre': 'L\'Enfant noir',
    'auteur': 'Camara Laye',
    'genre': 'récit',
    'annee': 1953,
  },
  <String, Object?>{
    'isbn': '9782020259897',
    'titre': 'Les Soleils des indépendances',
    'auteur': 'Ahmadou Kourouma',
    'genre': 'roman',
    'annee': 1968,
  },
  <String, Object?>{
    'isbn': '9782253004219',
    'titre': 'Madame Bovary',
    'auteur': 'Gustave Flaubert',
    'genre': 'roman',
    'annee': 1857,
  },
];

final _membres = <int, String>{1: 'Awa Koné', 2: 'Koffi Yao'};

const _accents = {
  'à': 'a',
  'â': 'a',
  'ä': 'a',
  'ç': 'c',
  'é': 'e',
  'è': 'e',
  'ê': 'e',
  'ë': 'e',
  'î': 'i',
  'ï': 'i',
  'ô': 'o',
  'ö': 'o',
  'ù': 'u',
  'û': 'u',
  'ü': 'u',
  'œ': 'oe',
  'æ': 'ae',
  '’': '\'',
};

String _normaliser(String texte) =>
    texte.toLowerCase().split('').map((c) => _accents[c] ?? c).join();

String _iso(DateTime d) =>
    '${d.year.toString().padLeft(4, '0')}-${d.month.toString().padLeft(2, '0')}-'
    '${d.day.toString().padLeft(2, '0')}';

class Options {
  Options(this.port, this.aujourdhui);

  final int port;
  final DateTime aujourdhui;

  static Options lire(List<String> args) {
    var port = 8093;
    var jour = DateTime(2026, 12, 10);
    for (var i = 0; i < args.length - 1; i++) {
      if (args[i] == '--port') port = int.parse(args[i + 1]);
      if (args[i] == '--date') jour = DateTime.parse(args[i + 1]);
    }
    return Options(port, DateTime(jour.year, jour.month, jour.day));
  }
}

class ApiDemo {
  ApiDemo(this.aujourdhui) {
    _remettreAZero();
  }

  final DateTime aujourdhui;
  late List<Map<String, Object?>> _emprunts;
  late int _prochainId;

  void _remettreAZero() {
    _emprunts = [
      <String, Object?>{
        'id': 1,
        'isbn': '9782070360024',
        'idMembre': 1,
        'debut': '2026-11-10',
        'finPrevue': '2026-12-01',
        'retour': null,
      },
      <String, Object?>{
        'id': 2,
        'isbn': '9782253096337',
        'idMembre': 1,
        'debut': '2026-11-23',
        'finPrevue': '2026-12-14',
        'retour': null,
      },
      <String, Object?>{
        'id': 3,
        'isbn': '9782253009689',
        'idMembre': 2,
        'debut': '2026-11-21',
        'finPrevue': '2026-12-12',
        'retour': null,
      },
      <String, Object?>{
        'id': 4,
        'isbn': '9782253004226',
        'idMembre': 2,
        'debut': '2026-10-20',
        'finPrevue': '2026-11-10',
        'retour': '2026-11-08',
      },
    ];
    _prochainId = 5;
  }

  Map<String, Object?> _livre(String isbn) =>
      _livres.firstWhere((l) => l['isbn'] == isbn);

  bool _disponible(String isbn) =>
      !_emprunts.any((e) => e['isbn'] == isbn && e['retour'] == null);

  int _retard(Map<String, Object?> emprunt) {
    if (emprunt['retour'] != null) return 0;
    final fin = DateTime.parse(emprunt['finPrevue'] as String);
    final jours = aujourdhui.difference(fin).inDays;
    return jours > 0 ? jours : 0;
  }

  Map<String, Object?> _livreJson(Map<String, Object?> livre) => {
    ...livre,
    'disponible': _disponible(livre['isbn'] as String),
  };

  Map<String, Object?> _empruntJson(Map<String, Object?> emprunt) => {
    ...emprunt,
    'titre': _livre(emprunt['isbn'] as String)['titre'],
  };

  List<Map<String, Object?>> _duMembre(int idMembre) {
    final liste = _emprunts.where((e) => e['idMembre'] == idMembre).toList();
    liste.sort((a, b) {
      final enCours =
          (b['retour'] == null ? 1 : 0) - (a['retour'] == null ? 1 : 0);
      if (enCours != 0) return enCours;
      return (b['debut'] as String).compareTo(a['debut'] as String);
    });
    return liste;
  }

  double _penalites(int idMembre) {
    var total = 0.0;
    for (final emprunt in _emprunts) {
      if (emprunt['idMembre'] == idMembre) total += 0.50 * _retard(emprunt);
    }
    return total;
  }

  List<Map<String, Object?>> _notifications(int idMembre) {
    final alertes = <Map<String, Object?>>[];
    for (final emprunt in _duMembre(idMembre)) {
      if (emprunt['retour'] != null) continue;
      final titre = _livre(emprunt['isbn'] as String)['titre'];
      final fin = DateTime.parse(emprunt['finPrevue'] as String);
      final retard = _retard(emprunt);
      if (retard > 0) {
        alertes.add({
          'id': 'retard-${emprunt['id']}',
          'niveau': 'retard',
          'message': '« $titre » : $retard jours de retard',
          'date': emprunt['finPrevue'],
          'isbn': emprunt['isbn'],
        });
      } else if (fin.difference(aujourdhui).inDays <= 5) {
        alertes.add({
          'id': 'echeance-${emprunt['id']}',
          'niveau': 'avertissement',
          'message':
              '« $titre » est à rendre avant le ${fin.day} ${_mois(fin)}',
          'date': emprunt['finPrevue'],
          'isbn': emprunt['isbn'],
        });
      }
    }
    alertes.add({
      'id': 'bienvenue-$idMembre',
      'niveau': 'info',
      'message':
          '${_membres[idMembre]} : ${_duMembre(idMembre).where((e) => e['retour'] == null).length} emprunts en cours',
      'date': _iso(aujourdhui),
      'isbn': null,
    });
    return alertes;
  }

  String _mois(DateTime d) => const [
    'janv.',
    'févr.',
    'mars',
    'avr.',
    'mai',
    'juin',
    'juil.',
    'août',
    'sept.',
    'oct.',
    'nov.',
    'déc.',
  ][d.month - 1];

  Future<void> traiter(HttpRequest requete) async {
    final debut = DateTime.now();
    var statut = 500;
    var octets = 0;
    try {
      requete.response.headers
        ..set('Access-Control-Allow-Origin', '*')
        ..set('Access-Control-Allow-Methods', 'GET, POST, OPTIONS')
        ..set('Access-Control-Allow-Headers', 'Content-Type')
        ..set('Access-Control-Max-Age', '600');

      if (requete.method == 'OPTIONS') {
        statut = 204;
        requete.response.statusCode = 204;
        await requete.response.close();
        return;
      }

      final chemin = requete.uri.path;
      final segments = requete.uri.pathSegments;
      final corps = await utf8.decoder.bind(requete).join();
      final json = corps.isEmpty ? null : jsonDecode(corps);

      if (requete.method == 'GET' && chemin == '/livres') {
        statut = _livres_(requete);
      } else if (requete.method == 'GET' &&
          segments.length == 2 &&
          segments[0] == 'livres') {
        final livre = _livres.where((l) => l['isbn'] == segments[1]).toList();
        statut = livre.isEmpty
            ? _erreur(requete, 404, 'aucun livre avec l\'ISBN ${segments[1]}')
            : _json(requete, 200, _livreJson(livre.first));
      } else if (requete.method == 'POST' && chemin == '/emprunts') {
        statut = _emprunter(requete, json);
      } else if (requete.method == 'POST' &&
          segments.length == 3 &&
          segments[0] == 'emprunts' &&
          segments[2] == 'retour') {
        statut = _rendre(requete, int.parse(segments[1]));
      } else if (requete.method == 'GET' &&
          segments.length == 3 &&
          segments[0] == 'emprunts' &&
          segments[1] == 'membre') {
        final idMembre = int.parse(segments[2]);
        statut = _membre(requete, idMembre);
      } else if (requete.method == 'GET' && chemin == '/emprunts/en-retard') {
        final retards = _emprunts
            .where((e) => _retard(e) > 0)
            .map(_empruntJson)
            .toList();
        statut = _json(requete, 200, retards);
      } else if (requete.method == 'GET' &&
          segments.length == 3 &&
          segments[0] == 'emprunts' &&
          segments[1] == 'penalites') {
        final idMembre = int.parse(segments[2]);
        statut = _json(requete, 200, {
          'idMembre': idMembre,
          'montant': _penalites(idMembre),
        });
      } else if (requete.method == 'GET' && chemin == '/notifications') {
        final idMembre = int.parse(
          requete.uri.queryParameters['idMembre'] ?? '1',
        );
        statut = _membre(requete, idMembre, notifications: true);
      } else if (requete.method == 'POST' && chemin == '/admin/reset') {
        _remettreAZero();
        statut = 204;
        requete.response.statusCode = 204;
        await requete.response.close();
        return;
      } else {
        statut = _erreur(
          requete,
          404,
          'route inconnue : ${requete.method} $chemin',
        );
      }
      octets = requete.response.contentLength;
      final duree = DateTime.now().difference(debut).inMilliseconds;
      stdout.writeln(
        '[demo] ${requete.method} ${requete.uri} -> $statut '
        '(${octets < 0 ? 0 : octets} octets, $duree ms)',
      );
    } on FormatException catch (e) {
      try {
        statut = _erreur(requete, 400, 'JSON invalide : ${e.message}');
      } on StateError {
        // la réponse est déjà partie
      }
    } catch (e) {
      try {
        statut = _erreur(requete, 500, 'erreur du serveur : $e');
      } on StateError {
        // la réponse est déjà partie
      }
    }
  }

  int _livres_(HttpRequest requete) {
    final recherche = requete.uri.queryParameters['titre'];
    final filtres = recherche == null
        ? _livres
        : _livres
              .where(
                (l) => _normaliser(
                  l['titre'] as String,
                ).contains(_normaliser(recherche)),
              )
              .toList();
    return _json(requete, 200, filtres.map(_livreJson).toList());
  }

  int _membre(HttpRequest requete, int idMembre, {bool notifications = false}) {
    if (!_membres.containsKey(idMembre)) {
      return _erreur(requete, 404, 'aucun membre n° $idMembre');
    }
    if (notifications) {
      return _json(requete, 200, _notifications(idMembre));
    }
    return _json(requete, 200, _duMembre(idMembre).map(_empruntJson).toList());
  }

  int _emprunter(HttpRequest requete, dynamic json) {
    if (json is! Map || json['isbn'] is! String || json['idMembre'] is! int) {
      return _erreur(requete, 400, 'corps attendu : {isbn, idMembre}');
    }
    final isbn = json['isbn'] as String;
    final idMembre = json['idMembre'] as int;
    if (!_membres.containsKey(idMembre)) {
      return _erreur(requete, 404, 'aucun membre n° $idMembre');
    }
    final livres = _livres.where((l) => l['isbn'] == isbn).toList();
    if (livres.isEmpty) {
      return _erreur(requete, 404, 'aucun livre avec l\'ISBN $isbn');
    }
    final titre = livres.first['titre'];
    if (!_disponible(isbn)) {
      return _erreur(requete, 409, '« $titre » est déjà emprunté');
    }
    final enCours = _emprunts
        .where((e) => e['idMembre'] == idMembre && e['retour'] == null)
        .length;
    if (enCours >= 3) {
      return _erreur(requete, 409, 'limite de 3 emprunts atteinte');
    }
    final emprunt = <String, Object?>{
      'id': _prochainId++,
      'isbn': isbn,
      'idMembre': idMembre,
      'debut': _iso(aujourdhui),
      'finPrevue': _iso(aujourdhui.add(const Duration(days: 21))),
      'retour': null,
    };
    _emprunts.add(emprunt);
    requete.response.headers.set('Location', '/emprunts/${emprunt['id']}');
    return _json(requete, 201, _empruntJson(emprunt));
  }

  int _rendre(HttpRequest requete, int id) {
    final trouves = _emprunts.where((e) => e['id'] == id).toList();
    if (trouves.isEmpty) {
      return _erreur(requete, 404, 'aucun emprunt n° $id');
    }
    final emprunt = trouves.first;
    if (emprunt['retour'] != null) {
      return _erreur(requete, 409, 'l\'emprunt n° $id est déjà rendu');
    }
    emprunt['retour'] = _iso(aujourdhui);
    return _json(requete, 200, _empruntJson(emprunt));
  }

  int _json(HttpRequest requete, int statut, Object? corps) {
    final octets = utf8.encode(jsonEncode(corps));
    requete.response
      ..statusCode = statut
      ..headers.contentType = ContentType.json
      ..contentLength = octets.length
      ..add(octets);
    unawaited(requete.response.close());
    return statut;
  }

  int _erreur(HttpRequest requete, int statut, String detail) {
    return _json(requete, statut, {
      'type': 'about:blank',
      'title': statut == 409
          ? 'Conflit'
          : statut == 404
          ? 'Introuvable'
          : 'Requête invalide',
      'status': statut,
      'detail': detail,
    });
  }
}

Future<void> main(List<String> args) async {
  final options = Options.lire(args);
  final api = ApiDemo(options.aujourdhui);
  final serveur = await HttpServer.bind(
    InternetAddress.loopbackIPv4,
    options.port,
  );
  stdout.writeln(
    'API de démonstration : http://127.0.0.1:${serveur.port} '
    '(date figée au ${_iso(options.aujourdhui)})',
  );
  await for (final requete in serveur) {
    unawaited(api.traiter(requete));
  }
}
