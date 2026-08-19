package com.luan.enjoeitest.flutter

import io.flutter.embedding.engine.FlutterEngine

/**
 * Entrega engines Flutter prontos para uso, um por rota.
 *
 * Existe como interface porque a estratégia de engine é a decisão mais cara de
 * um app híbrido, e a que mais provavelmente muda: hoje é um engine por rota
 * derivado de um [io.flutter.embedding.engine.FlutterEngineGroup]; amanhã pode
 * virar engine único compartilhado, ou um por aba. Quem navega não precisa
 * saber disso.
 */
interface FlutterEngineProvider {

    /**
     * Devolve o engine responsável por [route], criando e aquecendo se ainda
     * não existir. Chamadas seguintes para a mesma rota reaproveitam o mesmo
     * engine, com o estado Dart preservado.
     */
    fun engineFor(route: String): FlutterEngine

    /**
     * Identificador do engine no cache do Flutter.
     *
     * A `FlutterActivity` é construída a partir desse id, não do objeto — a
     * API do embedding resolve o engine pelo cache na hora de anexar.
     */
    fun cacheIdFor(route: String): String

    /**
     * Cria o engine de [route] antecipadamente, para que a primeira abertura
     * da tela não pague a inicialização.
     */
    fun warmUp(route: String)
}
