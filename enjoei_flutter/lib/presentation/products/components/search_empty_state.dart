import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:flutter/material.dart';

/// Porte do `SearchEmptyState` — o "ué, não encontramos nadinha".
///
/// `verticalScroll(rememberScrollState())` vira `SingleChildScrollView`: em
/// tela pequena o conteúdo é alto demais e precisa rolar.
class SearchEmptyState extends StatelessWidget {
  const SearchEmptyState({required this.onClearSearch, super.key});

  final VoidCallback onClearSearch;

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.only(top: 38, left: 20, right: 20),
            child: Text(
              Strings.searchEmptyTitle,
              style: AppTypography.emptyTitle,
            ),
          ),
          Padding(
            padding: const EdgeInsets.only(top: 22, left: 20, right: 20),
            child: Text(
              Strings.searchEmptyMessage,
              style: AppTypography.emptyMessage,
            ),
          ),
          Padding(
            padding: const EdgeInsets.only(top: 43, left: 20),
            child: SizedBox(
              width: 140,
              height: 48,
              child: ElevatedButton(
                onPressed: onClearSearch,
                style: ElevatedButton.styleFrom(
                  backgroundColor: AppColors.brandPurple,
                  foregroundColor: AppColors.onBrand,
                  padding: EdgeInsets.zero,
                  // `RoundedCornerShape(percent = 50)` do Compose vira raio
                  // igual a metade da altura — o resultado é o mesmo pill.
                  shape: const StadiumBorder(),
                ),
                child: Text(
                  Strings.clearSearch,
                  style: AppTypography.buttonLabel,
                ),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.only(top: 60),
            child: Image.asset(
              'assets/images/empty_search.png',
              width: double.infinity,
              fit: BoxFit.cover,
            ),
          ),
        ],
      ),
    );
  }
}
