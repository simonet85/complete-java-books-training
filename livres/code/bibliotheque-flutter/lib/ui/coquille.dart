import 'package:material_ui/material_ui.dart';

import '../etat/alertes_etat.dart';
import '../etat/catalogue_etat.dart';
import '../etat/emprunts_etat.dart';
import 'alertes_ecran.dart';
import 'catalogue_ecran.dart';
import 'emprunts_ecran.dart';

/// L'écran principal à trois onglets. Chaque onglet a sa propre route :
/// l'adresse du navigateur reste lisible et partageable.
class Coquille extends StatelessWidget {
  const Coquille({
    super.key,
    required this.onglet,
    required this.catalogue,
    required this.emprunts,
    required this.alertes,
  });

  final int onglet;
  final CatalogueEtat catalogue;
  final EmpruntsEtat emprunts;
  final AlertesEtat alertes;

  static const _routes = ['/', '/emprunts', '/alertes'];

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: alertes,
      builder: (context, _) => Scaffold(
        body: switch (onglet) {
          0 => CatalogueEcran(etat: catalogue),
          1 => EmpruntsEcran(etat: emprunts, alertes: alertes),
          _ => AlertesEcran(etat: alertes),
        },
        bottomNavigationBar: NavigationBar(
          selectedIndex: onglet,
          onDestinationSelected: (index) {
            if (index == onglet) return;
            Navigator.of(context).pushReplacementNamed(_routes[index]);
          },
          destinations: [
            const NavigationDestination(
              icon: Icon(Icons.menu_book_outlined),
              selectedIcon: Icon(Icons.menu_book),
              label: 'Catalogue',
            ),
            const NavigationDestination(
              icon: Icon(Icons.local_library_outlined),
              selectedIcon: Icon(Icons.local_library),
              label: 'Emprunts',
            ),
            NavigationDestination(
              icon: Badge(
                isLabelVisible: alertes.nombre > 0,
                label: Text('${alertes.nombre}'),
                child: const Icon(Icons.notifications_outlined),
              ),
              selectedIcon: Badge(
                isLabelVisible: alertes.nombre > 0,
                label: Text('${alertes.nombre}'),
                child: const Icon(Icons.notifications),
              ),
              label: 'Alertes',
            ),
          ],
        ),
      ),
    );
  }
}
