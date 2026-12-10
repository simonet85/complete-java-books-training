import 'package:bibliotheque_mobile/domaine/alerte.dart';
import 'package:bibliotheque_mobile/domaine/emprunt.dart';
import 'package:bibliotheque_mobile/domaine/livre.dart';

final maintenant = DateTime(2026, 12, 10);

const etranger = Livre(
  isbn: '9782070360024',
  titre: 'L\'Étranger',
  auteur: 'Albert Camus',
  annee: 1942,
  genre: 'roman',
  disponible: false,
);

const miserables = Livre(
  isbn: '9782253096337',
  titre: 'Les Misérables',
  auteur: 'Victor Hugo',
  annee: 1862,
  genre: 'roman',
);

final empruntRetard = Emprunt(
  id: 1,
  isbn: etranger.isbn,
  titre: etranger.titre,
  idMembre: 1,
  debut: DateTime(2026, 11, 10),
  finPrevue: DateTime(2026, 12, 1),
);

final empruntRendu = Emprunt(
  id: 4,
  isbn: '9782253004226',
  titre: 'Germinal',
  idMembre: 1,
  debut: DateTime(2026, 10, 20),
  finPrevue: DateTime(2026, 11, 10),
  retour: DateTime(2026, 11, 8),
);

final alertesDemo = [
  Alerte(
    id: 'retard-1',
    niveau: NiveauAlerte.retard,
    message: '« L\'Étranger » : 9 jours de retard',
    date: DateTime(2026, 12, 1),
    isbn: etranger.isbn,
  ),
  Alerte(
    id: 'echeance-2',
    niveau: NiveauAlerte.avertissement,
    message: '« Les Misérables » est à rendre avant le 14 déc.',
    date: DateTime(2026, 12, 14),
    isbn: miserables.isbn,
  ),
  Alerte(
    id: 'bienvenue-1',
    niveau: NiveauAlerte.info,
    message: 'Awa Koné : 2 emprunts en cours',
    date: maintenant,
  ),
];
