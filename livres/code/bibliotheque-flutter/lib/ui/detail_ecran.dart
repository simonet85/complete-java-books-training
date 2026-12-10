import 'dart:async';

import 'package:material_ui/material_ui.dart';

import '../domaine/dates.dart';
import '../domaine/livre.dart';
import '../donnees/client_bibliotheque.dart';
import '../etat/alertes_etat.dart';
import '../etat/catalogue_etat.dart';
import '../etat/emprunts_etat.dart';
import 'widgets/etats.dart';

class DetailEcran extends StatefulWidget {
  const DetailEcran({
    super.key,
    required this.isbn,
    required this.client,
    required this.catalogue,
    required this.emprunts,
    required this.alertes,
    this.livreInitial,
  });

  final String isbn;
  final ClientBibliotheque client;
  final CatalogueEtat catalogue;
  final EmpruntsEtat emprunts;
  final AlertesEtat alertes;
  final Livre? livreInitial;

  @override
  State<DetailEcran> createState() => _DetailEcranState();
}

class _DetailEcranState extends State<DetailEcran> {
  Livre? _livre;
  String? _erreur;
  bool _chargement = false;
  bool _envoi = false;
  bool _emprunte = false;

  @override
  void initState() {
    super.initState();
    _livre = widget.livreInitial;
    if (_livre == null) {
      _chargement = true;
      _charger();
    }
  }

  Future<void> _charger() async {
    try {
      final livre = await widget.client.trouverLivre(widget.isbn);
      if (!mounted) return;
      setState(() {
        _livre = livre;
        _erreur = null;
      });
    } on ErreurApi catch (e) {
      if (!mounted) return;
      setState(() => _erreur = e.message);
    } on DelaiDepasse catch (e) {
      if (!mounted) return;
      setState(() => _erreur = e.toString());
    } finally {
      if (mounted) setState(() => _chargement = false);
    }
  }

  Future<void> _emprunter(Livre livre) async {
    final messager = ScaffoldMessenger.of(context);
    setState(() => _envoi = true);
    try {
      final emprunt = await widget.emprunts.emprunter(livre.isbn);
      if (!mounted) return;
      setState(() {
        _emprunte = true;
        _livre = livre.avecDisponibilite(false);
      });
      messager.showSnackBar(
        SnackBar(
          content: Text(
            'Emprunt n°${emprunt.id} jusqu\'au '
            '${Dates.court(emprunt.finPrevue)}',
          ),
        ),
      );
      unawaited(widget.catalogue.charger());
      unawaited(widget.alertes.charger(silencieux: true));
    } on ErreurApi catch (e) {
      messager.showSnackBar(SnackBar(content: Text(e.message)));
      unawaited(widget.catalogue.charger());
    } on DelaiDepasse catch (e) {
      messager.showSnackBar(SnackBar(content: Text(e.toString())));
    } finally {
      if (mounted) setState(() => _envoi = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final livre = _livre;
    return Scaffold(
      appBar: AppBar(title: const Text('Fiche du livre')),
      body: _chargement
          ? const IndicateurChargement()
          : livre == null
          ? BandeauErreur(
              message: _erreur ?? 'Livre introuvable',
              onReessayer: _charger,
            )
          : ListView(
              padding: const EdgeInsets.all(20),
              children: [
                Text(
                  livre.titre,
                  style: Theme.of(context).textTheme.headlineSmall,
                ),
                const SizedBox(height: 6),
                Text(
                  '${livre.auteur} · ${livre.annee}',
                  style: Theme.of(context).textTheme.titleMedium,
                ),
                const SizedBox(height: 16),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    if (livre.genre != null) Chip(label: Text(livre.genre!)),
                    Chip(
                      avatar: Icon(
                        livre.disponible
                            ? Icons.check_circle
                            : Icons.lock_clock,
                        size: 18,
                      ),
                      label: Text(
                        livre.disponible ? 'Disponible' : 'Déjà emprunté',
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 20),
                Text(
                  'ISBN ${livre.isbn}',
                  style: Theme.of(context).textTheme.bodySmall,
                ),
                const SizedBox(height: 24),
                const Divider(),
                const SizedBox(height: 12),
                Text(
                  'Prêt : 21 jours · 3 emprunts maximum',
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
                Text(
                  '0,50 € par jour de retard',
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
                const SizedBox(height: 24),
                FilledButton.icon(
                  onPressed: livre.disponible && !_emprunte && !_envoi
                      ? () => _emprunter(livre)
                      : null,
                  icon: _envoi
                      ? const SizedBox(
                          width: 18,
                          height: 18,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                      : const Icon(Icons.bookmark_add_outlined),
                  label: Text(
                    _emprunte
                        ? 'Emprunt enregistré'
                        : !livre.disponible
                        ? 'Indisponible'
                        : 'Emprunter',
                  ),
                ),
                if (_erreur != null) ...[
                  const SizedBox(height: 16),
                  BandeauErreur(message: _erreur!, onReessayer: _charger),
                ],
              ],
            ),
    );
  }
}
