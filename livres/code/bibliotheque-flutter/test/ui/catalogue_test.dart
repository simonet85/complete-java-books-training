import 'package:bibliotheque_mobile/app.dart';
import 'package:bibliotheque_mobile/donnees/client_bibliotheque.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

import '../aides/donnees.dart';
import '../aides/faux_client.dart';

Future<void> pomper(WidgetTester tester, FauxClient faux) async {
  await tester.pumpWidget(
    BibliothequeApp(
      client: faux,
      veilleActive: false,
      horloge: () => maintenant,
    ),
  );
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('affiche les livres et leur disponibilité', (tester) async {
    await pomper(tester, FauxClient());
    expect(find.widgetWithText(AppBar, 'Catalogue'), findsOneWidget);
    expect(find.text('L\'Étranger'), findsOneWidget);
    expect(find.text('Les Misérables'), findsOneWidget);
    expect(find.text('Emprunté'), findsOneWidget);
    expect(find.text('Disponible'), findsOneWidget);
  });

  testWidgets('recherche un titre auprès de l\'API', (tester) async {
    final faux = FauxClient();
    await pomper(tester, faux);
    await tester.enterText(find.byType(TextField), 'mis');
    await tester.testTextInput.receiveAction(TextInputAction.search);
    await tester.pumpAndSettle();
    expect(faux.derniereRecherche, 'mis');
    expect(find.text('Les Misérables'), findsOneWidget);
    expect(find.text('L\'Étranger'), findsNothing);
  });

  testWidgets('affiche l\'erreur puis réessaie', (tester) async {
    final faux = FauxClient()
      ..erreurLivres = const ErreurApi(null, 'API injoignable : refus');
    await pomper(tester, faux);
    expect(find.text('API injoignable : refus'), findsOneWidget);
    expect(find.text('Réessayer'), findsOneWidget);

    faux.erreurLivres = null;
    await tester.tap(find.text('Réessayer'));
    await tester.pumpAndSettle();
    expect(find.text('L\'Étranger'), findsOneWidget);
  });

  testWidgets('ouvre la fiche d\'un livre', (tester) async {
    await pomper(tester, FauxClient());
    await tester.tap(find.text('Les Misérables'));
    await tester.pumpAndSettle();
    expect(find.text('Fiche du livre'), findsOneWidget);
    expect(find.text('Victor Hugo · 1862'), findsOneWidget);
    expect(find.text('Emprunter'), findsOneWidget);
  });

  testWidgets('désactive l\'emprunt d\'un livre indisponible', (tester) async {
    await pomper(tester, FauxClient());
    await tester.tap(find.text('L\'Étranger'));
    await tester.pumpAndSettle();
    expect(find.text('Indisponible'), findsOneWidget);
    final bouton = tester.widget<FilledButton>(find.byType(FilledButton));
    expect(bouton.onPressed, isNull);
  });

  testWidgets('emprunte un livre et rafraîchit le catalogue', (tester) async {
    final faux = FauxClient();
    await pomper(tester, faux);
    await tester.tap(find.text('Les Misérables'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Emprunter'));
    await tester.pumpAndSettle();

    expect(find.text('Emprunt enregistré'), findsOneWidget);
    expect(find.text('Déjà emprunté'), findsOneWidget);
    expect(find.textContaining('Emprunt n°99'), findsOneWidget);
    expect(faux.dernierEmprunt?.titre, 'Les Misérables');
  });

  testWidgets('affiche le message de conflit du serveur', (tester) async {
    final faux = FauxClient();
    await pomper(tester, faux);
    await tester.tap(find.text('Les Misérables'));
    await tester.pumpAndSettle();
    faux.erreurEmprunter = const ErreurApi(
      409,
      '« Les Misérables » est déjà emprunté',
    );
    await tester.tap(find.text('Emprunter'));
    await tester.pumpAndSettle();
    expect(find.text('« Les Misérables » est déjà emprunté'), findsOneWidget);
    expect(find.text('Emprunt enregistré'), findsNothing);
  });
}
