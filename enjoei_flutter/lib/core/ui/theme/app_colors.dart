import 'package:flutter/material.dart';

/// Paleta da marca, portada 1:1 de `core/ui/theme/Color.kt`.
///
/// `Color(0xFF61005D)` tem a mesma forma do Compose: ARGB, alfa primeiro.
abstract final class AppColors {
  static const Color brandPurple = Color(0xFF61005D);
  static const Color onBrand = Color(0xFFFFFFFF);

  static const Color background = Color(0xFFFFFFFF);
  static const Color surface = Color(0xFFF7F7F7);
  static const Color onSurface = Color(0xFF1A1A1A);
  static const Color muted = Color(0xFF7D7A77);

  static const Color priceText = Color(0xFF222222);
  static const Color priceStrikethrough = Color(0xFF7D7A77);
  static const Color shimmer = Color(0xFFF9F8F7);
  static const Color divider = Color(0xFFF1EEEC);
  static const Color searchPlaceholder = Color(0xFFCAC7C5);
  static const Color searchBackground = Color(0xFFF9F8F7);
}
