import 'package:bibliotheque_mobile/domaine/emprunt.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('Emprunt', () {
    final emprunt = Emprunt(
      id: 1,
      isbn: '9782070360024',
      titre: 'L\'Étranger',
      idMembre: 1,
      debut: DateTime(2026, 11, 10),
      finPrevue: DateTime(2026, 12, 1),
    );

    test('compte neuf jours de retard au 10 décembre', () {
      expect(emprunt.joursDeRetard(DateTime(2026, 12, 10)), 9);
    });

    test('ne compte pas de retard avant l\'échéance', () {
      expect(emprunt.joursDeRetard(DateTime(2026, 11, 30)), 0);
    });

    test('un emprunt rendu n\'est jamais en retard', () {
      final rendu = Emprunt(
        id: 4,
        isbn: '9782253004226',
        titre: 'Germinal',
        idMembre: 1,
        debut: DateTime(2026, 10, 20),
        finPrevue: DateTime(2026, 11, 10),
        retour: DateTime(2026, 11, 8),
      );
      expect(rendu.enCours, isFalse);
      expect(rendu.joursDeRetard(DateTime(2026, 12, 10)), 0);
    });

    test('lit les dates ISO et un retour absent', () {
      final json = Emprunt.depuisJson({
        'id': 1,
        'isbn': '9782070360024',
        'titre': 'L\'Étranger',
        'idMembre': 1,
        'debut': '2026-11-10',
        'finPrevue': '2026-12-01',
        'retour': null,
      });
      expect(json.enCours, isTrue);
      expect(json.finPrevue, DateTime(2026, 12, 1));
      expect(json.retour, isNull);
    });
  });
}
