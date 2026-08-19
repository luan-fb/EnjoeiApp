import 'package:cached_network_image/cached_network_image.dart';
import 'package:enjoei_flutter/core/ui/price/price_formatter.dart';
import 'package:enjoei_flutter/core/ui/strings.dart';
import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:enjoei_flutter/core/ui/theme/app_typography.dart';
import 'package:enjoei_flutter/domain/model/product.dart';
import 'package:flutter/material.dart';

/// Porte do `ProductCard`.
///
/// `Box` com `align` do Compose vira `Stack` + `Positioned`/`Align`. A
/// diferença de modelo mental: lá o alinhamento é um `Modifier` no filho;
/// aqui é um widget que envolve o filho.
class ProductCard extends StatelessWidget {
  const ProductCard({required this.product, super.key});

  final Product product;

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(3),
      child: AspectRatio(
        aspectRatio: 1,
        child: Stack(
          fit: StackFit.expand,
          children: [
            CachedNetworkImage(
              imageUrl: product.imageUrl,
              fit: BoxFit.cover,
              // Placeholder e erro caem na cor do shimmer, como o
              // `.background(EnjoeiShimmer)` por trás do AsyncImage do Coil.
              placeholder: (context, url) =>
                  const ColoredBox(color: AppColors.shimmer),
              errorWidget: (context, url, error) =>
                  const ColoredBox(color: AppColors.shimmer),
            ),
            if (product.discountPercent case final percent?)
              Align(
                alignment: Alignment.topRight,
                child: Padding(
                  padding: const EdgeInsets.all(6),
                  child: _DiscountBadge(percent: percent),
                ),
              ),
            Align(
              alignment: Alignment.bottomLeft,
              child: Padding(
                padding: const EdgeInsets.all(6),
                child: _PriceBadge(product: product),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _DiscountBadge extends StatelessWidget {
  const _DiscountBadge({required this.percent});

  final int percent;

  @override
  Widget build(BuildContext context) {
    return DecoratedBox(
      decoration: BoxDecoration(
        color: AppColors.brandPurple,
        borderRadius: BorderRadius.circular(3),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 2),
        child: Text(
          Strings.discount(percent),
          style: AppTypography.price.copyWith(color: AppColors.onBrand),
        ),
      ),
    );
  }
}

class _PriceBadge extends StatelessWidget {
  const _PriceBadge({required this.product});

  final Product product;

  @override
  Widget build(BuildContext context) {
    final salePrice = product.salePrice;
    final hasDiscount = product.discountPercent != null && salePrice != null;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(3),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 3),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: hasDiscount
              ? [
                  Text(
                    salePrice.toBrlCurrency(),
                    style: AppTypography.price.copyWith(
                      color: AppColors.brandPurple,
                    ),
                  ),
                  Padding(
                    padding: const EdgeInsets.only(left: 4),
                    child: Text(
                      product.listedPrice.toBrlCurrency(),
                      style: AppTypography.price.copyWith(
                        color: AppColors.priceStrikethrough,
                        decoration: TextDecoration.lineThrough,
                      ),
                    ),
                  ),
                ]
              : [
                  Text(
                    product.listedPrice.toBrlCurrency(),
                    style: AppTypography.price.copyWith(
                      color: AppColors.priceText,
                    ),
                  ),
                ],
        ),
      ),
    );
  }
}
