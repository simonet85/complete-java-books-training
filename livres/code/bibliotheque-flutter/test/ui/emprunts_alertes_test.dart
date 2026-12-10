import 'package:bibliotheque_mobile/app.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';

import '../aides/donnees.dart';
import '../aides/faux_client.dart';

Future<FauxClient> pomper(WidgetTester tester) async {
  final faux = FauxClient();
  await tester.pumpWidget(
    BibliothequeApp(
      client: faux,
      veilleActive: false,
      horloge: () => maintenant,
    ),
  );
  await tester.pumpAndSettle();
  return faux;
}

void main() {
  testWidgets('montre les emprunts, les retards et les pénalités', (
    tester,
  ) async {
    await pomper(tester);
    await tester.tap(find.text('Emprunts'));
    await tester.pumpAndSettle();

    expect(find.text('Mes emprunts'), findsOneWidget);
    expect(find.text('Pénalités dues : 4,50 €'), findsOneWidget);
    expect(find.text('9 jours de retard'), findsOneWidget);
    expect(find.text('Rendu le 8 nov. 2026'), findsOneWidget);
  });

  testWidgets('rend un livre et met à jour la pénalité', (tester) async {
    final faux = await pomper(tester);
    await tester.tap(find.text('Emprunts'));
    await tester.pumpAndSettle();
    final alertesAvant = faux.appelsAlertes;

    await tester.tap(find.text('Rendre'));
    await tester.pumpAndSettle();

    expect(find.textContaining('est rendu'), findsOneWidget);
    expect(find.text('Pénalités dues : 0,00 €'), findsOneWidget);
    expect(find.text('Rendu le 10 déc. 2026'), findsOneWidget);
    expect(find.text('9 jours de retard'), findsNothing);
    expect(faux.appelsAlertes, greaterThan(alertesAvant));
  });

  testWidgets('affiche les notifications et le compteur', (tester) async {
    await pomper(tester);
    expect(find.text('3'), findsWidgets);

    await tester.tap(find.text('Alertes'));
    await tester.pumpAndSettle();
    expect(find.text('Notifications'), findsOneWidget);
    expect(find.text('« L\'Étranger » : 9 jours de retard'), findsOneWidget);
    expect(find.text('Retard · 1 déc. 2026'), findsOneWidget);
    expect(find.text('Échéance proche · 14 déc. 2026'), findsOneWidget);
  });

  testWidgets('la veille recharge les notifications après trente secondes', (
    tester,
  ) async {
    final faux = FauxClient();
    await tester.pumpWidget(
      BibliothequeApp(
        client: faux,
        veilleActive: true,
        horloge: () => maintenant,
      ),
    );
    await tester.pumpAndSettle();
    final avant = faux.appelsAlertes;

    await tester.pump(const Duration(seconds: 30));
    await tester.pump();

    expect(faux.appelsAlertes, greaterThan(avant));
    await tester.pumpWidget(const SizedBox());
  });
}
