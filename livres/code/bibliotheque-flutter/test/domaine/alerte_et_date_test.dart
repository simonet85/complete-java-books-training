import 'package:bibliotheque_mobile/domaine/alerte.dart';
import 'package:bibliotheque_mobile/domaine/dates.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('Alerte', () {
    test('lit les trois niveaux', () {
      Alerte lire(String niveau) => Alerte.depuisJson({
        'id': 'a-1',
        'niveau': niveau,
        'message': 'message',
        'date': '2026-12-01',
        'isbn': null,
      });
      expect(lire('retard').niveau, NiveauAlerte.retard);
      expect(lire('avertissement').niveau, NiveauAlerte.avertissement);
      expect(lire('info').niveau, NiveauAlerte.info);
      expect(lire('inconnu').niveau, NiveauAlerte.info);
    });

    test('nomme les niveaux pour l\'écran', () {
      expect(NiveauAlerte.retard.libelle, 'Retard');
      expect(NiveauAlerte.avertissement.libelle, 'Échéance proche');
    });
  });

  group('Dates', () {
    test('écrit une date courte en français', () {
      expect(Dates.court(DateTime(2026, 12, 1)), '1 déc. 2026');
    });

    test('écrit un montant avec la virgule et le symbole euro', () {
      expect(Dates.euros(4.5), '4,50 €');
    });

    test('compte les jours entre deux dates sans l\'heure', () {
      expect(
        Dates.joursEntre(
          DateTime(2026, 12, 1, 23, 59),
          DateTime(2026, 12, 10, 0, 1),
        ),
        9,
      );
    });
  });
}
