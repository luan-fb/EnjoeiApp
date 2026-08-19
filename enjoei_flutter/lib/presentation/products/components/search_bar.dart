import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';

/// Porte do `SearchBar`.
///
/// Aqui aparece a diferença mais incômoda em relação ao Compose. Lá o
/// `BasicTextField` recebe `value` e é controlado pelo state direto. Em
/// Flutter, `TextField` guarda o próprio texto num `TextEditingController`,
/// que é um objeto com ciclo de vida — precisa ser criado, sincronizado e
/// descartado. Por isso este widget é `Stateful` mesmo sem ter estado próprio
/// de negócio.
class ProductSearchBar extends StatefulWidget {
  const ProductSearchBar({
    required this.query,
    required this.onQueryChanged,
    super.key,
  });

  final String query;
  final ValueChanged<String> onQueryChanged;

  @override
  State<ProductSearchBar> createState() => _ProductSearchBarState();
}

class _ProductSearchBarState extends State<ProductSearchBar> {
  late final TextEditingController _controller = TextEditingController(
    text: widget.query,
  );

  @override
  void didUpdateWidget(ProductSearchBar oldWidget) {
    super.didUpdateWidget(oldWidget);
    // Só reescreve quando a mudança veio de fora (ex.: "limpar busca"). Sem
    // essa checagem, cada tecla digitada reposicionaria o cursor no fim.
    if (widget.query != _controller.text) {
      _controller.text = widget.query;
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 20),
      child: Row(
        children: [
          Expanded(
            child: SizedBox(
              height: 42,
              child: DecoratedBox(
                decoration: BoxDecoration(
                  color: AppColors.searchBackground,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 14),
                  child: Row(
                    children: [
                      Expanded(
                        child: TextField(
                          key: const Key('search_field'),
                          controller: _controller,
                          onChanged: widget.onQueryChanged,
                          maxLines: 1,
                          style: AppTypography.searchInput,
                          cursorColor: AppColors.brandPurple,
                          textInputAction: TextInputAction.search,
                          textCapitalization: TextCapitalization.none,
                          decoration: InputDecoration(
                            isDense: true,
                            border: InputBorder.none,
                            hintText: Strings.searchPlaceholder,
                            hintStyle: AppTypography.searchInput.copyWith(
                              color: AppColors.searchPlaceholder,
                            ),
                          ),
                        ),
                      ),
                      Padding(
                        padding: const EdgeInsets.only(left: 8),
                        child: SvgPicture.asset(
                          'assets/icons/search.svg',
                          width: 18,
                          height: 18,
                          colorFilter: const ColorFilter.mode(
                            AppColors.priceText,
                            BlendMode.srcIn,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
          if (widget.query.trim().isNotEmpty)
            Padding(
              padding: const EdgeInsets.only(left: 10),
              child: GestureDetector(
                onTap: () => widget.onQueryChanged(''),
                child: Text(
                  Strings.clearSearch,
                  style: AppTypography.clearSearch,
                ),
              ),
            ),
        ],
      ),
    );
  }
}
