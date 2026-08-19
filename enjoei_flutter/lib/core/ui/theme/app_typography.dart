import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

/// Porte de `theme/Type.kt`.
///
/// O Figma pede Proxima Nova, que é proprietária; o app Kotlin substituiu por
/// Montserrat via Google Fonts, e a decisão se mantém aqui.
///
/// O pacote `google_fonts` faz o mesmo que o provider de downloadable fonts do
/// Android: baixa na primeira execução e cacheia. Não há `.ttf` no repo.
abstract final class AppTypography {
  static TextStyle _montserrat(double size, FontWeight weight, {Color? color}) =>
      GoogleFonts.montserrat(
        fontSize: size,
        fontWeight: weight,
        color: color ?? AppColors.onSurface,
      );

  // Os nomes seguem os slots do Material 3 usados no Kotlin, para o mapa
  // entre os dois projetos continuar óbvio.
  static TextStyle get titleLarge => _montserrat(20, FontWeight.w600);
  static TextStyle get titleMedium => _montserrat(16, FontWeight.w500);
  static TextStyle get bodyLarge => _montserrat(16, FontWeight.w400);
  static TextStyle get bodyMedium => _montserrat(14, FontWeight.w400);
  static TextStyle get bodySmall => _montserrat(12, FontWeight.w400);
  static TextStyle get labelLarge => _montserrat(14, FontWeight.w500);
  static TextStyle get labelSmall => _montserrat(11, FontWeight.w500);

  /// Estilo dos badges de preço e desconto no card.
  static TextStyle get price => _montserrat(12, FontWeight.w600);

  static TextStyle get searchInput =>
      _montserrat(16, FontWeight.w400, color: AppColors.priceText);

  static TextStyle get clearSearch =>
      _montserrat(14, FontWeight.w600, color: AppColors.brandPurple);

  static TextStyle get errorTitle =>
      _montserrat(24, FontWeight.w600, color: AppColors.priceText);

  static TextStyle get errorMessage =>
      _montserrat(16, FontWeight.w400, color: AppColors.muted);

  static TextStyle get emptyTitle => GoogleFonts.montserrat(
    fontSize: 32,
    height: 36 / 32,
    fontWeight: FontWeight.w800,
    color: AppColors.priceText,
  );

  static TextStyle get emptyMessage =>
      _montserrat(18, FontWeight.w400, color: AppColors.priceText);

  static TextStyle get buttonLabel =>
      _montserrat(16, FontWeight.w600, color: AppColors.onBrand);
}
