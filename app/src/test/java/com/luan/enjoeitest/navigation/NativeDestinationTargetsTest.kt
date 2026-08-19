package com.luan.enjoeitest.navigation

import com.google.common.truth.Truth.assertThat
import com.luan.enjoeitest.MainActivity
import com.luan.enjoeitest.ProductListNativeActivity
import org.junit.Test

/**
 * O mapa destino → Activity é a única parte da navegação nativa que pode estar
 * errada sem o compilador perceber: trocar duas linhas do `when` compila e
 * abre a tela errada.
 *
 * O `when` exaustivo já garante que nenhum destino fique sem Activity; estes
 * testes garantem que cada um aponta para a **certa**.
 */
class NativeDestinationTargetsTest {

    @Test
    fun `home abre a vitrine`() {
        assertThat(activityFor(Home)).isEqualTo(MainActivity::class.java)
    }

    @Test
    fun `listagem nativa abre a Activity de Compose`() {
        assertThat(activityFor(ProductListNative))
            .isEqualTo(ProductListNativeActivity::class.java)
    }

    @Test
    fun `destinos distintos nao apontam para a mesma Activity`() {
        // Pega o erro de copiar-colar no `when`, que e como isso costuma
        // quebrar na pratica.
        assertThat(activityFor(Home)).isNotEqualTo(activityFor(ProductListNative))
    }
}
