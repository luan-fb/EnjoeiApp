import 'package:enjoei_flutter/core/common/result.dart';
import 'package:enjoei_flutter/domain/model/paged_products.dart';
import 'package:enjoei_flutter/domain/usecase/get_liked_products_use_case.dart';
import 'package:flutter/material.dart';

/// TEMPORÁRIO — Fase 4.
///
/// Existe só para provar que a fiação está de pé: DI resolvendo o use case,
/// rota montada, Dio batendo na API de verdade. 
class ProductListScreen extends StatefulWidget {
  const ProductListScreen({required this.getLikedProducts, super.key});

  final GetLikedProductsUseCase getLikedProducts;

  @override
  State<ProductListScreen> createState() => _ProductListScreenState();
}

class _ProductListScreenState extends State<ProductListScreen> {
  // O Future é criado uma vez e guardado: se fosse chamado direto no build,
  // cada rebuild dispararia uma requisição nova.
  late final Future<Result<PagedProducts>> _future = widget.getLikedProducts(1);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('enjoei · fase 4')),
      body: Center(
        child: FutureBuilder<Result<PagedProducts>>(
          future: _future,
          builder: (context, snapshot) {
            if (snapshot.connectionState != ConnectionState.done) {
              return const CircularProgressIndicator();
            }

            final result = snapshot.data;
            return switch (result) {
              Success(:final data) => _Report(page: data),
              Failure(:final error) => Text('falhou: $error'),
              null => const Text('sem resultado'),
            };
          },
        ),
      ),
    );
  }
}

class _Report extends StatelessWidget {
  const _Report({required this.page});

  final PagedProducts page;

  @override
  Widget build(BuildContext context) {
    final first = page.items.first;

    return Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Text('${page.items.length} produtos carregados'),
          Text('próxima página: ${page.nextPage}'),
          const SizedBox(height: 16),
          Text(first.title, textAlign: TextAlign.center),
          Text('de ${first.listedPrice} por ${first.salePrice}'),
          Text('desconto: ${first.discountPercent}%'),
        ],
      ),
    );
  }
}
