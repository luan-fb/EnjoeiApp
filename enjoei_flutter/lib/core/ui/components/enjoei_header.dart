import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';

/// Porte do `EnjoeiHeader`.
///
/// `statusBarsPadding()` do Compose vira `SafeArea(bottom: false)` — mesma
/// função, nome diferente: empurrar o conteúdo para baixo da status bar.
class EnjoeiHeader extends StatelessWidget implements PreferredSizeWidget {
  const EnjoeiHeader({super.key});

  static const double _barHeight = 60;
  static const double _dividerHeight = 3;

  @override
  Size get preferredSize =>
      const Size.fromHeight(_barHeight + _dividerHeight);

  @override
  Widget build(BuildContext context) {
    return ColoredBox(
      color: Colors.white,
      child: SafeArea(
        bottom: false,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            SizedBox(
              height: _barHeight,
              child: Center(
                child: SvgPicture.asset(
                  'assets/icons/logo_enjoei.svg',
                  width: 30,
                  height: 33,
                ),
              ),
            ),
            const SizedBox(
              height: _dividerHeight,
              width: double.infinity,
              child: ColoredBox(color: AppColors.divider),
            ),
          ],
        ),
      ),
    );
  }
}
