import 'package:enjoei_flutter/core/ui/components/shimmer_box.dart';
import 'package:flutter/material.dart';

/// Porte do `LoadingGrid`.
///
/// `GridCells.Fixed(2)` vira `SliverGridDelegateWithFixedCrossAxisCount`, e
/// `userScrollEnabled = false` vira `NeverScrollableScrollPhysics`.
class LoadingGrid extends StatelessWidget {
  const LoadingGrid({super.key});

  static const int _skeletonCount = 8;

  @override
  Widget build(BuildContext context) {
    return GridView.builder(
      key: const Key('loading_grid'),
      physics: const NeverScrollableScrollPhysics(),
      padding: const EdgeInsets.all(20),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        crossAxisSpacing: 8,
        mainAxisSpacing: 10,
      ),
      itemCount: _skeletonCount,
      itemBuilder: (context, index) => const ShimmerBox(),
    );
  }
}
