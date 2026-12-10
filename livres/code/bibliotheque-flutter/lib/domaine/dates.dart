const _mois = [
  'janv.',
  'févr.',
  'mars',
  'avr.',
  'mai',
  'juin',
  'juil.',
  'août',
  'sept.',
  'oct.',
  'nov.',
  'déc.',
];

/// Dates et montants tels que l'application les affiche en français.
class Dates {
  static DateTime jour(DateTime d) => DateTime(d.year, d.month, d.day);

  static int joursEntre(DateTime debut, DateTime fin) =>
      jour(fin).difference(jour(debut)).inDays;

  static String court(DateTime d) => '${d.day} ${_mois[d.month - 1]} ${d.year}';

  static String euros(double montant) =>
      '${montant.toStringAsFixed(2).replaceAll('.', ',')} €';
}
