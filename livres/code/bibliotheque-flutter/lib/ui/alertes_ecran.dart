import 'package:material_ui/material_ui.dart';

import '../domaine/alerte.dart';
import '../domaine/dates.dart';
import '../etat/alertes_etat.dart';
import 'widgets/etats.dart';

class AlertesEcran extends StatelessWidget {
  const AlertesEcran({super.key, required this.etat});

  final AlertesEtat etat;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Notifications')),
      body: ListenableBuilder(
        listenable: etat,
        builder: (context, _) {
          return RefreshIndicator(
            onRefresh: etat.charger,
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                if (etat.chargement)
                  const LinearProgressIndicator(minHeight: 2),
                if (etat.erreur != null)
                  BandeauErreur(
                    message: etat.erreur!,
                    onReessayer: etat.charger,
                  ),
                if (etat.alertes.isEmpty && !etat.chargement)
                  const MessageVide(
                    icone: Icons.notifications_none,
                    titre: 'Aucune notification',
                    detail: 'Les rappels de retour apparaîtront ici.',
                  )
                else
                  ...etat.alertes.map((alerte) => _CarteAlerte(alerte: alerte)),
              ],
            ),
          );
        },
      ),
    );
  }
}

class _CarteAlerte extends StatelessWidget {
  const _CarteAlerte({required this.alerte});

  final Alerte alerte;

  @override
  Widget build(BuildContext context) {
    final couleurs = Theme.of(context).colorScheme;
    final (icone, couleur) = switch (alerte.niveau) {
      NiveauAlerte.retard => (Icons.warning_amber, couleurs.error),
      NiveauAlerte.avertissement => (Icons.schedule, couleurs.tertiary),
      NiveauAlerte.info => (Icons.info_outline, couleurs.primary),
    };
    return Card(
      child: ListTile(
        leading: Icon(icone, color: couleur),
        title: Text(alerte.message),
        subtitle: Text(
          '${alerte.niveau.libelle} · ${Dates.court(alerte.date)}',
        ),
      ),
    );
  }
}
