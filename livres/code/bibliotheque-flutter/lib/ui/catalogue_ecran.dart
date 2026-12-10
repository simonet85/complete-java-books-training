import 'package:material_ui/material_ui.dart';

import '../domaine/livre.dart';
import '../etat/catalogue_etat.dart';
import 'widgets/carte_livre.dart';
import 'widgets/etats.dart';

class CatalogueEcran extends StatefulWidget {
  const CatalogueEcran({super.key, required this.etat});

  final CatalogueEtat etat;

  @override
  State<CatalogueEcran> createState() => _CatalogueEcranState();
}

class _CatalogueEcranState extends State<CatalogueEcran> {
  final _recherche = TextEditingController();

  @override
  void dispose() {
    _recherche.dispose();
    super.dispose();
  }

  Future<void> _ouvrir(Livre livre) async {
    await Navigator.of(
      context,
    ).pushNamed('/livre/${livre.isbn}', arguments: livre);
    if (!mounted) return;
    await widget.etat.charger();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Catalogue'),
        bottom: PreferredSize(
          preferredSize: const Size.fromHeight(64),
          child: Padding(
            padding: const EdgeInsets.fromLTRB(16, 0, 16, 10),
            child: TextField(
              controller: _recherche,
              textInputAction: TextInputAction.search,
              onSubmitted: (texte) => widget.etat.charger(recherche: texte),
              decoration: InputDecoration(
                hintText: 'Rechercher un titre',
                prefixIcon: const Icon(Icons.search),
                filled: true,
                fillColor: Theme.of(context).colorScheme.surface,
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                  borderSide: BorderSide.none,
                ),
              ),
            ),
          ),
        ),
      ),
      body: ListenableBuilder(
        listenable: widget.etat,
        builder: (context, _) {
          final etat = widget.etat;
          final vide = etat.livres.isEmpty;
          return Column(
            children: [
              if (etat.chargement) const LinearProgressIndicator(minHeight: 2),
              if (etat.erreur != null)
                BandeauErreur(
                  message: etat.erreur!,
                  onReessayer: () => etat.charger(),
                ),
              Expanded(
                child: vide && etat.chargement
                    ? const IndicateurChargement(
                        message: 'Chargement du catalogue…',
                      )
                    : vide
                    ? MessageVide(
                        icone: Icons.menu_book,
                        titre: etat.recherche.isEmpty
                            ? 'Catalogue vide'
                            : 'Aucun résultat',
                        detail: etat.recherche.isEmpty
                            ? 'Tirez vers le bas pour réessayer.'
                            : 'Aucun livre ne correspond à « ${etat.recherche} ».',
                      )
                    : RefreshIndicator(
                        onRefresh: () => etat.charger(),
                        child: ListView.builder(
                          padding: const EdgeInsets.fromLTRB(12, 8, 12, 16),
                          itemCount: etat.livres.length,
                          itemBuilder: (context, index) {
                            final livre = etat.livres[index];
                            return CarteLivre(
                              livre: livre,
                              onTap: () => _ouvrir(livre),
                            );
                          },
                        ),
                      ),
              ),
            ],
          );
        },
      ),
    );
  }
}
