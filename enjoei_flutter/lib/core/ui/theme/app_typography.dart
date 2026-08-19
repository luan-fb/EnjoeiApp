import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:flutter/material.dart';

/// Tipografia da marca.
///
/// O design de referência pede Proxima Nova, que é proprietária; Montserrat
/// (SIL OFL) é a substituta geometricamente equivalente, mesma escolha da
/// versão nativa.
///
/// A fonte é **embarcada como asset**, não baixada em runtime. O caminho
/// anterior era o pacote `google_fonts`, descartado porque ele puxa
/// `path_provider` — e plugin com código nativo quebra a integração
/// add-to-app com AGP 9. A troca acabou melhorando o app: sem download na
/// primeira execução, funciona offline e renderiza igual sempre.
abstract final class AppTypography {
  static const String _family = 'Montserrat';

  /// Montserrat é uma fonte **variável**: um arquivo só, com o peso num eixo
  /// contínuo (`wght`). Por isso `fontVariations` acompanha `fontWeight` —
  /// o primeiro posiciona o eixo, o segundo informa a intenção ao framework
  /// (usado em fallback e em cálculo de layout). Sem o `fontVariations`, a
  /// fonte renderizaria sempre na instância padrão, ignorando o peso pedido.
  static TextStyle _montserrat(
    double size,
    FontWeight weight, {
    Color? color,
    double? height,
  }) => TextStyle(
    fontFamily: _family,
    fontSize: size,
    fontWeight: weight,
    fontVariations: [FontVariation('wght', weight.value.toDouble())],
    height: height,
    color: color ?? AppColors.onSurface,
  );

  // Os nomes seguem os slots do Material 3 usados na versão Kotlin, para o
  // mapa entre os dois projetos continuar óbvio.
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

  static TextStyle get emptyTitle => _montserrat(
    32,
    FontWeight.w800,
    color: AppColors.priceText,
    height: 36 / 32,
  );

  static TextStyle get emptyMessage =>
      _montserrat(18, FontWeight.w400, color: AppColors.priceText);

  static TextStyle get buttonLabel =>
      _montserrat(16, FontWeight.w600, color: AppColors.onBrand);
}
