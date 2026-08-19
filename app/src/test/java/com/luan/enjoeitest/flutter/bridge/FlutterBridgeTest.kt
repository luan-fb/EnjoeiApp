package com.luan.enjoeitest.flutter.bridge

import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.BinaryMessenger
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

/**
 * O valor desta classe é ser burra: ela não conhece feature nenhuma, só
 * registra o que recebe. Estes testes protegem exatamente isso — se alguém
 * meter um `when` por handler aqui dentro, o teste de "registra todos"
 * continua passando, mas o de "não conhece nenhum" quebra o desenho.
 */
class FlutterBridgeTest {

    private val messenger = mockk<BinaryMessenger>(relaxed = true)
    private val engine = mockk<FlutterEngine> {
        every { dartExecutor } returns mockk(relaxed = true) {
            every { binaryMessenger } returns messenger
        }
    }

    private fun handler(name: String) = mockk<BridgeHandler>(relaxed = true) {
        every { channel } returns name
    }

    @Test
    fun `registra um canal por handler`() {
        val bridge = FlutterBridge(listOf(handler("a/um"), handler("b/dois")))

        bridge.attachTo(engine)

        verify { messenger.setMessageHandler("a/um", any()) }
        verify { messenger.setMessageHandler("b/dois", any()) }
    }

    @Test
    fun `sem handlers nao registra nada e nao explode`() {
        // Cenario real: o modulo Koin ainda nao registrou nenhum handler.
        // Falhar aqui derrubaria a criacao do engine.
        val bridge = FlutterBridge(emptyList())

        bridge.attachTo(engine)

        verify(exactly = 0) { messenger.setMessageHandler(any(), any()) }
    }

    @Test
    fun `handler novo nao exige mudanca na ponte`() {
        // O teste que documenta a promessa de escala: a ponte aceita uma lista
        // de tamanho arbitrario sem saber o que tem dentro.
        val nomes = (1..5).map { "canal/$it" }

        FlutterBridge(nomes.map(::handler)).attachTo(engine)

        // Os nomes vêm de fora do bloco `verify` de propósito: ler
        // `handler.channel` lá dentro conta como interação com o mock e o
        // MockK trata como parte da verificação.
        nomes.forEach { nome -> verify { messenger.setMessageHandler(nome, any()) } }
    }

    @Test
    fun `a ponte precisa ser instalada por engine`() {
        // Cada engine do FlutterEngineGroup tem seu proprio isolate Dart,
        // entao canal registrado num nao vale nos outros.
        val outroMessenger = mockk<BinaryMessenger>(relaxed = true)
        val outroEngine = mockk<FlutterEngine> {
            every { dartExecutor } returns mockk(relaxed = true) {
                every { binaryMessenger } returns outroMessenger
            }
        }
        val bridge = FlutterBridge(listOf(handler("a/um")))

        bridge.attachTo(engine)

        verify(exactly = 0) { outroMessenger.setMessageHandler(any(), any()) }

        bridge.attachTo(outroEngine)

        verify { outroMessenger.setMessageHandler("a/um", any()) }
    }
}
