import 'package:material_ui/material_ui.dart';

ThemeData themeBibliotheque() {
  final couleurs = ColorScheme.fromSeed(seedColor: const Color(0xFF0F3A5F));
  return ThemeData(
    colorScheme: couleurs,
    useMaterial3: true,
    scaffoldBackgroundColor: const Color(0xFFF7F8FA),
    appBarTheme: AppBarTheme(
      backgroundColor: couleurs.primary,
      foregroundColor: couleurs.onPrimary,
      elevation: 0,
    ),
    navigationBarTheme: NavigationBarThemeData(
      backgroundColor: couleurs.surface,
      indicatorColor: couleurs.primaryContainer,
    ),
  );
}
