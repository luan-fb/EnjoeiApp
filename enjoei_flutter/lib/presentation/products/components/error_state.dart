import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:flutter/material.dart';

/// Porte do `ErrorState` — o erro da carga inicial, que ocupa a tela toda.
class ErrorState extends StatelessWidget {
  const ErrorState({required this.onRetry, super.key});

  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 32),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(
            Strings.errorTitle,
            style: AppTypography.errorTitle,
            textAlign: TextAlign.center,
          ),
          Padding(
            padding: const EdgeInsets.only(top: 8),
            child: Text(
              Strings.errorMessage,
              style: AppTypography.errorMessage,
              textAlign: TextAlign.center,
            ),
          ),
          Padding(
            padding: const EdgeInsets.only(top: 24),
            child: ElevatedButton(
              onPressed: onRetry,
              style: ElevatedButton.styleFrom(
                backgroundColor: AppColors.brandPurple,
                foregroundColor: AppColors.onBrand,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(6),
                ),
              ),
              child: Text(Strings.tryAgain, style: AppTypography.buttonLabel),
            ),
          ),
        ],
      ),
    );
  }
}
