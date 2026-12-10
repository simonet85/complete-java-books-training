import 'package:material_ui/material_ui.dart';

import '../../domaine/livre.dart';

class CarteLivre extends StatelessWidget {
  const CarteLivre({super.key, required this.livre, required this.onTap});

  final Livre livre;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final couleurs = Theme.of(context).colorScheme;
    return Card(
      clipBehavior: Clip.antiAlias,
      child: ListTile(
        onTap: onTap,
        title: Text(
          livre.titre,
          style: const TextStyle(fontWeight: FontWeight.w600),
        ),
        subtitle: Padding(
          padding: const EdgeInsets.only(top: 4),
          child: Text('${livre.auteur} · ${livre.annee}'),
        ),
        trailing: Container(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
          decoration: BoxDecoration(
            color: livre.disponible
                ? couleurs.tertiaryContainer
                : couleurs.surfaceContainerHighest,
            borderRadius: BorderRadius.circular(999),
          ),
          child: Text(
            livre.disponible ? 'Disponible' : 'Emprunté',
            style: TextStyle(
              fontSize: 12,
              fontWeight: FontWeight.w600,
              color: livre.disponible
                  ? couleurs.onTertiaryContainer
                  : couleurs.onSurfaceVariant,
            ),
          ),
        ),
      ),
    );
  }
}
