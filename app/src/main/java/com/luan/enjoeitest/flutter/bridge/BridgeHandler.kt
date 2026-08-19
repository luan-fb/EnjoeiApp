package com.luan.enjoeitest.flutter.bridge

import io.flutter.plugin.common.MethodChannel

/**
 * Um pedaço da ponte, responsável por um canal.
 *
 * O ponto do padrão é que o núcleo da ponte ([FlutterBridge]) não conhece
 * feature nenhuma: ele só recebe a lista de handlers e registra cada um no seu
 * canal. Adicionar uma capacidade nova — sessão, analytics, deep link — é
 * escrever um handler e registrá-lo no Koin. Nenhum arquivo existente muda.
 *
 * É o mesmo critério de escala usado na navegação: o custo do décimo handler
 * tem que ser igual ao do segundo.
 */
interface BridgeHandler {

    /**
     * Nome do canal, com namespace por feature.
     *
     * Precisa bater exatamente com o `MethodChannel` correspondente no Dart.
     * Canal separado por responsabilidade, em vez de um canal único com um
     * `when` gigante, é o que mantém os handlers independentes.
     */
    val channel: String

    /**
     * Trata uma chamada vinda do Dart.
     *
     * O contrato do [MethodChannel.Result] é rígido: exatamente uma de
     * `success`, `error` ou `notImplemented` precisa ser chamada, e uma só
     * vez. Esquecer trava a `Future` do lado Dart para sempre — sem exceção,
     * sem timeout.
     */
    fun handle(method: String, arguments: Any?, result: MethodChannel.Result)
}
