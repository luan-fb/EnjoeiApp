import 'package:enjoei_flutter/presentation/products/cubit/product_list_cubit.dart';
import 'package:enjoei_flutter/presentation/products/cubit/product_list_state.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

/// TEMPORÁRIO — Fase 5.
///
/// Já é o Cubit de verdade por trás, mas a UI ainda é crua: prova os estados
/// e a busca funcionando. A Fase 6 traz grid, shimmer, tema e o card real.
class ProductListScreen extends StatefulWidget {
  const ProductListScreen({required this.cubit, super.key});

  final ProductListCubit cubit;

  @override
  State<ProductListScreen> createState() => _ProductListScreenState();
}

class _ProductListScreenState extends State<ProductListScreen> {
  @override
  void initState() {
    super.initState();
    // A carga inicial é disparada aqui, não no construtor do Cubit — ver o
    // comentário no ProductListCubit sobre testabilidade.
    widget.cubit.loadInitial();
  }

  @override
  void dispose() {
    widget.cubit.close();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return BlocProvider<ProductListCubit>.value(
      value: widget.cubit,
      child: Scaffold(
        appBar: AppBar(title: const Text('enjoei · fase 5')),
        body: Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(12),
              child: TextField(
                onChanged: widget.cubit.onQueryChanged,
                decoration: const InputDecoration(
                  hintText: 'buscar',
                  border: OutlineInputBorder(),
                ),
              ),
            ),
            const Expanded(child: _Body()),
          ],
        ),
      ),
    );
  }
}

class _Body extends StatelessWidget {
  const _Body();

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<ProductListCubit, ProductListState>(
      builder: (context, state) {
        if (state.isInitialLoading) {
          return const Center(child: CircularProgressIndicator());
        }

        if (state.isError) {
          return Center(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text('deu ruim'),
                TextButton(
                  onPressed: context.read<ProductListCubit>().retry,
                  child: const Text('tentar de novo'),
                ),
              ],
            ),
          );
        }

        if (state.isSearchEmpty) {
          return const Center(child: Text('ué, não encontramos nadinha'));
        }

        return NotificationListener<ScrollEndNotification>(
          onNotification: (notification) {
            final metrics = notification.metrics;
            if (metrics.pixels >= metrics.maxScrollExtent - 300) {
              context.read<ProductListCubit>().loadNextPage();
            }
            return false;
          },
          child: ListView.builder(
            itemCount: state.items.length + (state.isLoadingNextPage ? 1 : 0),
            itemBuilder: (context, index) {
              if (index >= state.items.length) {
                return const Padding(
                  padding: EdgeInsets.all(16),
                  child: Center(child: CircularProgressIndicator()),
                );
              }

              final product = state.items[index];
              return ListTile(
                title: Text(product.title),
                subtitle: Text(
                  'de ${product.listedPrice} por ${product.salePrice} '
                  '(${product.discountPercent ?? 0}%)',
                ),
              );
            },
          ),
        );
      },
    );
  }
}
