import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../domaine/dates.dart';
import '../domaine/emprunt.dart';
import '../donnees/client_bibliotheque.dart';
import '../etat/alertes_etat.dart';
import '../etat/emprunts_etat.dart';
import 'widgets/etats.dart';

class EmpruntsEcran extends StatelessWidget {
  const EmpruntsEcran({super.key, required this.etat, required this.alertes});

  final EmpruntsEtat etat;
  final AlertesEtat alertes;

  Future<void> _rendre(BuildContext context, Emprunt emprunt) async {
    final messager = ScaffoldMessenger.of(context);
    try {
      await etat.rendre(emprunt.id);
      unawaited(alertes.charger(silencieux: true));
      messager.showSnackBar(
        SnackBar(content: Text('« ${emprunt.titre} » est rendu')),
      );
    } on ErreurApi catch (e) {
      messager.showSnackBar(SnackBar(content: Text(e.message)));
    } on DelaiDepasse catch (e) {
      messager.showSnackBar(SnackBar(content: Text(e.toString())));
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Mes emprunts')),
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
                Card(
                  color: Theme.of(context).colorScheme.secondaryContainer,
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Row(
                      children: [
                        const Icon(Icons.euro),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Text(
                            'Pénalités dues : ${Dates.euros(etat.penalites)}',
                            style: Theme.of(context).textTheme.titleMedium,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 12),
                if (etat.emprunts.isEmpty && !etat.chargement)
                  const MessageVide(
                    icone: Icons.local_library_outlined,
                    titre: 'Aucun emprunt',
                    detail: 'Empruntez un livre depuis le catalogue.',
                  )
                else
                  ...etat.emprunts.map(
                    (emprunt) => _CarteEmprunt(
                      emprunt: emprunt,
                      joursDeRetard: etat.joursDeRetard(emprunt),
                      onRendre: () => _rendre(context, emprunt),
                    ),
                  ),
              ],
            ),
          );
        },
      ),
    );
  }
}

class _CarteEmprunt extends StatelessWidget {
  const _CarteEmprunt({
    required this.emprunt,
    required this.joursDeRetard,
    required this.onRendre,
  });

  final Emprunt emprunt;
  final int joursDeRetard;
  final VoidCallback onRendre;

  @override
  Widget build(BuildContext context) {
    final couleurs = Theme.of(context).colorScheme;
    return Card(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 12, 8, 12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              emprunt.titre,
              style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 16),
            ),
            const SizedBox(height: 4),
            Text(
              'Du ${Dates.court(emprunt.debut)} au '
              '${Dates.court(emprunt.finPrevue)}',
            ),
            const SizedBox(height: 8),
            Row(
              children: [
                if (emprunt.enCours && joursDeRetard > 0)
                  _Etiquette(
                    texte: '$joursDeRetard jours de retard',
                    fond: couleurs.errorContainer,
                    texteCouleur: couleurs.onErrorContainer,
                  )
                else if (emprunt.enCours)
                  _Etiquette(
                    texte: 'En cours',
                    fond: couleurs.tertiaryContainer,
                    texteCouleur: couleurs.onTertiaryContainer,
                  )
                else
                  _Etiquette(
                    texte: 'Rendu le ${Dates.court(emprunt.retour!)}',
                    fond: couleurs.surfaceContainerHighest,
                    texteCouleur: couleurs.onSurfaceVariant,
                  ),
                const Spacer(),
                if (emprunt.enCours)
                  TextButton(onPressed: onRendre, child: const Text('Rendre')),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _Etiquette extends StatelessWidget {
  const _Etiquette({
    required this.texte,
    required this.fond,
    required this.texteCouleur,
  });

  final String texte;
  final Color fond;
  final Color texteCouleur;

  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
    decoration: BoxDecoration(
      color: fond,
      borderRadius: BorderRadius.circular(999),
    ),
    child: Text(
      texte,
      style: TextStyle(
        fontSize: 12,
        fontWeight: FontWeight.w600,
        color: texteCouleur,
      ),
    ),
  );
}
