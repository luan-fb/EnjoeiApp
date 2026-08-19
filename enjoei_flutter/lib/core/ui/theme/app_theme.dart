// Vários slots da paleta coincidem com o default do Material (branco, por
// exemplo). Removê-los faria o tema depender dessa coincidência: se a cor da
// marca mudasse, o slot ficaria no default em silêncio. A paleta é a fonte da
// verdade — o ColorScheme é declarado por inteiro de propósito.
// ignore_for_file: avoid_redundant_argument_values

import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:flutter/material.dart';

/// Porte de `theme/Theme.kt`.
///
/// Só tema claro, mantendo a decisão do app Kotlin: o Figma especifica apenas
/// o claro, e entregar um escuro nunca validado contra design é assumir risco
/// de contraste ruim em algum estado.
///
/// Como lá, `ColorScheme` montado à mão em vez de gerado a partir de uma seed
/// — a paleta da marca é o requisito, não um ponto de partida.
abstract final class AppTheme {
  static ThemeData get light => ThemeData(
    useMaterial3: true,
    scaffoldBackgroundColor: AppColors.background,
    colorScheme: const ColorScheme.light(
      primary: AppColors.brandPurple,
      onPrimary: AppColors.onBrand,
      secondary: AppColors.brandPurple,
      onSecondary: AppColors.onBrand,
      surface: AppColors.surface,
      onSurface: AppColors.onSurface,
      onSurfaceVariant: AppColors.muted,
    ),
    textTheme: TextTheme(
      titleLarge: AppTypography.titleLarge,
      titleMedium: AppTypography.titleMedium,
      bodyLarge: AppTypography.bodyLarge,
      bodyMedium: AppTypography.bodyMedium,
      bodySmall: AppTypography.bodySmall,
      labelLarge: AppTypography.labelLarge,
      labelSmall: AppTypography.labelSmall,
    ),
  );
}
