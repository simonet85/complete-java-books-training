// ignore_for_file: avoid_print
Future<int> delai(int millisecondes, int valeur) async {
  await Future<void>.delayed(Duration(milliseconds: millisecondes));
  return valeur;
}

Stream<int> compte() async* {
  for (var i = 1; i <= 3; i++) {
    await Future<void>.delayed(const Duration(milliseconds: 20));
    yield i;
  }
}

Future<void> main() async {
  final chrono = Stopwatch()..start();
  final resultats = await Future.wait([
    delai(120, 1),
    delai(120, 2),
    delai(120, 3),
  ]);
  print(
    'trois appels de 120 ms : ${chrono.elapsedMilliseconds} ms, résultat $resultats',
  );

  await for (final n in compte()) {
    print('flux : $n');
  }

  try {
    await Future<int>.error(const FormatException('ISBN inconnu'));
  } on FormatException catch (e) {
    print('échec attendu : ${e.message}');
  }
}
