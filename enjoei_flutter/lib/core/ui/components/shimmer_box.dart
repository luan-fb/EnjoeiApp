import 'package:enjoei_flutter/core/ui/theme/app_colors.dart';
import 'package:flutter/material.dart';

/// Porte do `Modifier.shimmer()` + `ShimmerBox` do Compose.
///
/// A ideia é a mesma: um retângulo na cor base com uma banda clara varrendo
/// de fora a fora, em loop linear de 1200ms. O que muda é o mecanismo —
/// `rememberInfiniteTransition` some, e no lugar entra um
/// `AnimationController` que precisa ser criado e **descartado à mão**, com
/// `SingleTickerProviderStateMixin` fornecendo o ticker.
///
/// Esse é o padrão geral: no Compose o ciclo de vida da animação vem do
/// escopo da composição; em Flutter ele é responsabilidade do `State`.
class ShimmerBox extends StatefulWidget {
  const ShimmerBox({this.borderRadius, super.key});

  final BorderRadius? borderRadius;

  @override
  State<ShimmerBox> createState() => _ShimmerBoxState();
}

class _ShimmerBoxState extends State<ShimmerBox>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 1200),
  )..repeat();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: widget.borderRadius ?? BorderRadius.circular(3),
      child: ColoredBox(
        color: AppColors.shimmer,
        child: AnimatedBuilder(
          animation: _controller,
          builder: (context, child) => DecoratedBox(
            decoration: BoxDecoration(
              gradient: LinearGradient(
                colors: const [
                  Colors.transparent,
                  Color(0x8CFFFFFF), // branco a 55%, como no Kotlin
                  Colors.transparent,
                ],
                // A banda ocupa 60% da largura e desliza da esquerda para fora
                // da direita — mesmos números do drawWithContent original.
                stops: const [0, 0.5, 1],
                begin: Alignment(-1 - 1.2 + _controller.value * 2.4 * 1.2, -1),
                end: Alignment(-1 + _controller.value * 2.4 * 1.2, 1),
              ),
            ),
            child: const SizedBox.expand(),
          ),
        ),
      ),
    );
  }
}
