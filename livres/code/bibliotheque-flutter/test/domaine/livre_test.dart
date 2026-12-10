import 'package:bibliotheque_mobile/domaine/livre.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('Livre', () {
    test('lit la fiche publiée par l\'API', () {
      final livre = Livre.depuisJson({
        'isbn': '9782070360024',
        'titre': 'L\'Étranger',
        'auteur': 'Albert Camus',
        'genre': 'roman',
        'annee': 1942,
        'disponible': false,
      });
      expect(livre.titre, 'L\'Étranger');
      expect(livre.auteur, 'Albert Camus');
      expect(livre.annee, 1942);
      expect(livre.genre, 'roman');
      expect(livre.disponible, isFalse);
    });

    test('disponible vaut vrai quand le champ manque', () {
      final livre = Livre.depuisJson({
        'isbn': '9782253096337',
        'titre': 'Les Misérables',
        'auteur': 'Victor Hugo',
        'annee': 1862,
      });
      expect(livre.disponible, isTrue);
      expect(livre.genre, isNull);
    });

    test('refuse un ISBN qui n\'a pas treize chiffres', () {
      expect(
        () => Livre.depuisJson({
          'isbn': '978207',
          'titre': 'Court',
          'auteur': 'Inconnu',
          'annee': 2020,
        }),
        throwsA(isA<FormatException>()),
      );
    });

    test('refuse une année absente ou nulle', () {
      expect(
        () => Livre.depuisJson({
          'isbn': '9782070360024',
          'titre': 'Sans date',
          'auteur': 'Inconnu',
          'annee': 0,
        }),
        throwsA(isA<FormatException>()),
      );
    });

    test('deux fiches identiques sont égales', () {
      const a = Livre(
        isbn: '9782070360024',
        titre: 'L\'Étranger',
        auteur: 'Albert Camus',
        annee: 1942,
      );
      const b = Livre(
        isbn: '9782070360024',
        titre: 'L\'Étranger',
        auteur: 'Albert Camus',
        annee: 1942,
      );
      expect(a, b);
      expect(a.hashCode, b.hashCode);
    });
  });
}
