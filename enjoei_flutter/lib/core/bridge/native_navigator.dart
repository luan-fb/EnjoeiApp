import 'package:flutter/services.dart';

/// Destinos nativos que o app hospedeiro sabe abrir.
///
/// As strings precisam bater com as chaves do `NavigationBridgeHandler` no
/// Kotlin. É a mesma duplicação de fonte da verdade que existe nas rotas —
/// isolada aqui pelo mesmo motivo: se divergir, falha em runtime sem erro de
/// compilação em nenhum dos lados.
enum NativeDestination {
  home('home'),
  productListNative('product-list-native');

  const NativeDestination(this.key);

  final String key;
}

/// Pede navegação ao lado nativo.
///
/// Fecha o outro sentido da ponte: o host abre telas Flutter pelo
/// `AppNavigator`, e daqui o Flutter abre telas nativas pelo mesmo navegador.
///
/// O canal e o nome do método são espelhos do `NavigationBridgeHandler`. Nada
/// de codegen: o Enjoei usa `MethodChannel` direto, e alinhar com a stack do
/// time vale mais que a segurança extra num app de duas telas.
class NativeNavigator {
  const NativeNavigator([
    this._channel = const MethodChannel(_channelName),
  ]);

  static const String _channelName = 'enjoei/navigation';
  static const String _navigateMethod = 'navigate';
  static const String _destinationArg = 'destination';

  final MethodChannel _channel;

  /// Abre [destination] no host.
  ///
  /// Propaga [PlatformException] de propósito: erro de ponte é erro de
  /// programação (destino que não existe do outro lado, app em background),
  /// não condição esperada. Engolir aqui esconderia contrato quebrado.
  Future<void> navigateTo(NativeDestination destination) {
    return _channel.invokeMethod<void>(_navigateMethod, {
      _destinationArg: destination.key,
    });
  }
}
