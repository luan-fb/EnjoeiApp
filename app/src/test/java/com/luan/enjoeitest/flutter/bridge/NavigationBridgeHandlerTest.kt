package com.luan.enjoeitest.flutter.bridge

import android.app.Activity
import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.navigation.AppNavigator
import com.luan.enjoeitest.navigation.CurrentActivityHolder
import com.luan.enjoeitest.navigation.Destination
import com.luan.enjoeitest.navigation.Home
import com.luan.enjoeitest.navigation.ProductListNative
import io.flutter.plugin.common.MethodChannel
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Before
import org.junit.Test

/**
 * O contrato desta classe é com o lado Dart, e nenhum compilador o verifica:
 * nome do canal, nome do método, chave do argumento e códigos de erro são
 * strings dos dois lados. Estes testes são o que sobra de garantia.
 *
 * Também cobrem uma regra do `MethodChannel` que não perdoa: exatamente uma
 * de `success`/`error`/`notImplemented` precisa ser chamada. Esquecer trava a
 * `Future` no Dart para sempre, sem exceção e sem timeout.
 */
class NavigationBridgeHandlerTest {

    private val navigator = mockk<AppNavigator>(relaxed = true)
    private val activityHolder = mockk<CurrentActivityHolder>()
    private val result = mockk<MethodChannel.Result>(relaxed = true)
    private val activity = mockk<Activity>()

    private lateinit var handler: NavigationBridgeHandler

    @Before
    fun setUp() {
        handler = NavigationBridgeHandler(
            navigator = { navigator },
            activityHolder = activityHolder,
        )
        every { activityHolder.current() } returns activity
    }

    @Test
    fun `canal tem o nome que o Dart espera`() {
        // Se este nome mudar sem o Dart mudar junto, nenhuma chamada chega —
        // e o sintoma no Dart e MissingPluginException, que nao aponta pra ca.
        assertThat(handler.channel).isEqualTo("enjoei/navigation")
    }

    @Test
    fun `navega para o destino pedido e responde sucesso`() {
        val destination = slot<Destination>()

        handler.handle("navigate", mapOf("destination" to "product-list-native"), result)

        verify { navigator.navigate(activity, capture(destination)) }
        assertThat(destination.captured).isEqualTo(ProductListNative)
        verify { result.success(null) }
    }

    @Test
    fun `resolve o destino home`() {
        val destination = slot<Destination>()

        handler.handle("navigate", mapOf("destination" to "home"), result)

        verify { navigator.navigate(activity, capture(destination)) }
        assertThat(destination.captured).isEqualTo(Home)
    }

    @Test
    fun `metodo desconhecido responde notImplemented`() {
        handler.handle("voar", null, result)

        verify { result.notImplemented() }
        verify(exactly = 0) { navigator.navigate(any(), any()) }
    }

    @Test
    fun `argumento ausente vira erro, nao crash`() {
        handler.handle("navigate", null, result)

        verify { result.error("BAD_ARGUMENTS", any(), null) }
        verify(exactly = 0) { navigator.navigate(any(), any()) }
    }

    @Test
    fun `argumento com tipo errado vira erro`() {
        handler.handle("navigate", mapOf("destination" to 42), result)

        verify { result.error("BAD_ARGUMENTS", any(), null) }
    }

    @Test
    fun `destino inexistente responde erro em vez de navegar para lugar nenhum`() {
        handler.handle("navigate", mapOf("destination" to "checkout"), result)

        verify { result.error("UNKNOWN_DESTINATION", any(), null) }
        verify(exactly = 0) { navigator.navigate(any(), any()) }
    }

    @Test
    fun `sem Activity em primeiro plano responde erro`() {
        // Acontece de verdade: o Dart pode disparar navegacao com o app em
        // background. Sem Activity nao ha de onde iniciar a proxima.
        every { activityHolder.current() } returns null

        handler.handle("navigate", mapOf("destination" to "home"), result)

        verify { result.error("NO_FOREGROUND_ACTIVITY", any(), null) }
        verify(exactly = 0) { navigator.navigate(any(), any()) }
    }
}
