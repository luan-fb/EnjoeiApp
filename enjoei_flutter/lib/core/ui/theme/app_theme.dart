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
