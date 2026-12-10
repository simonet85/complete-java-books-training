// ignore_for_file: avoid_print
import 'dart:convert';

import 'package:bibliotheque_mobile/domaine/livre.dart';

void main(List<String> args) {
  const texte =
      '{"isbn":"9782253096337","titre":"Les Misérables",'
      '"auteur":"Victor Hugo","genre":"roman","annee":1862,"disponible":true}';
  final livre = Livre.depuisJson(jsonDecode(texte) as Map<String, dynamic>);
  print('titre : ${livre.titre}');
  print('auteur : ${livre.auteur} (${livre.annee})');
  print('genre : ${livre.genre}');
  print('disponible : ${livre.disponible}');

  if (args.contains('--invalide')) {
    try {
      Livre.depuisJson({
        'isbn': '978',
        'titre': 'Court',
        'auteur': 'Inconnu',
        'annee': 2020,
      });
    } on FormatException catch (e) {
      print('refus : ${e.message}');
    }
  }
}
