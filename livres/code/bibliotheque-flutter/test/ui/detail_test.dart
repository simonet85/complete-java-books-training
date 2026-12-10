import 'package:bibliotheque_mobile/etat/alertes_etat.dart';
import 'package:bibliotheque_mobile/etat/catalogue_etat.dart';
import 'package:bibliotheque_mobile/etat/emprunts_etat.dart';
import 'package:bibliotheque_mobile/ui/detail_ecran.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

import '../aides/donnees.dart';
import '../aides/faux_client.dart';

void main() {
  testWidgets('charge la fiche depuis la seule adresse', (tester) async {
    final faux = FauxClient();
    await tester.pumpWidget(
      MaterialApp(
        home: DetailEcran(
          isbn: miserables.isbn,
          client: faux,
          catalogue: CatalogueEtat(faux),
          emprunts: EmpruntsEtat(faux, 1, horloge: () => maintenant),
          alertes: AlertesEtat(faux, 1),
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Les Misérables'), findsOneWidget);
    expect(find.text('Victor Hugo · 1862'), findsOneWidget);
  });

  testWidgets('affiche l\'erreur d\'un ISBN inconnu', (tester) async {
    final faux = FauxClient();
    await tester.pumpWidget(
      MaterialApp(
        home: DetailEcran(
          isbn: '0000000000000',
          client: faux,
          catalogue: CatalogueEtat(faux),
          emprunts: EmpruntsEtat(faux, 1, horloge: () => maintenant),
          alertes: AlertesEtat(faux, 1),
        ),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('aucun livre avec cet ISBN'), findsOneWidget);
    expect(find.text('Réessayer'), findsOneWidget);
  });
}
