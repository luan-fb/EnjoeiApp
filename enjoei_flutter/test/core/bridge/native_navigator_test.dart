import 'package:enjoei_flutter/core/bridge/native_navigator.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

/// Espelho dos testes do `NavigationBridgeHandler` no Kotlin.
///
/// Os dois lados falam por strings que nenhum compilador confere. Aqui se
/// verifica o que este lado promete enviar; lá, o que o outro promete aceitar.
/// Se as duas suítes passarem e mesmo assim a ponte quebrar, a divergência
/// está entre as constantes — que é exatamente o risco documentado no
/// `FlutterRoutes`.
void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  late List<MethodCall> chamadas;

  /// Intercepta o canal e registra o que passou por ele.
  void interceptar(MethodChannel channel, {Object? Function()? resposta}) {
    TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
        .setMockMethodCallHandler(channel, (call) async {
          chamadas.add(call);
          return resposta?.call();
        });
  }

  setUp(() => chamadas = <MethodCall>[]);

  group('contrato do canal', () {
    test('usa o canal que o Kotlin registra', () {
      const channel = MethodChannel('enjoei/navigation');
      interceptar(channel);

      // Se o nome divergir, a chamada nao chega no host e o sintoma e
      // MissingPluginException — que nao aponta para a causa.
      expect(const NativeNavigator(channel).navigateTo(NativeDestination.home),
          completes);
    });

    test('envia o metodo navigate', () async {
      const channel = MethodChannel('enjoei/navigation');
      interceptar(channel);

      await const NativeNavigator(channel).navigateTo(NativeDestination.home);

      expect(chamadas.single.method, 'navigate');
    });

    test('envia o destino sob a chave que o Kotlin le', () async {
      const channel = MethodChannel('enjoei/navigation');
      interceptar(channel);

      await const NativeNavigator(channel)
          .navigateTo(NativeDestination.productListNative);

      expect(chamadas.single.arguments, {'destination': 'product-list-native'});
    });
  });

  group('chaves dos destinos', () {
    // Estas strings existem identicas no `destinationFor` do Kotlin. Sao o
    // ponto mais fragil da ponte, por isso ficam explicitas no teste em vez de
    // derivadas do proprio enum.
    test('home', () {
      expect(NativeDestination.home.key, 'home');
    });

    test('listagem nativa', () {
      expect(NativeDestination.productListNative.key, 'product-list-native');
    });

    test('nenhuma chave repetida', () {
      final chaves = NativeDestination.values.map((d) => d.key).toList();
      expect(chaves.toSet(), hasLength(chaves.length));
    });
  });

  group('erros', () {
    test('propaga PlatformException em vez de engolir', () async {
      const channel = MethodChannel('enjoei/navigation');
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
          .setMockMethodCallHandler(channel, (call) async {
            throw PlatformException(code: 'UNKNOWN_DESTINATION');
          });

      // Erro de ponte e erro de programacao: destino que nao existe do outro
      // lado, app em background. Engolir aqui esconderia contrato quebrado.
      await expectLater(
        const NativeNavigator(channel).navigateTo(NativeDestination.home),
        throwsA(isA<PlatformException>()),
      );
    });
  });
}
