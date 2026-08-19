package com.luan.enjoeitest.navigation

import android.app.Activity
import com.google.common.truth.Truth.assertThat
import io.mockk.mockk
import org.junit.Test

/**
 * Esta classe existe para resolver um problema e criar outro: ela dá à ponte
 * uma Activity de onde navegar, e em troca segura uma referência a Activity
 * num objeto que vive enquanto o app viver.
 *
 * Os testes cobrem o comportamento que impede o vazamento — soltar a
 * referência no pause — porque é justamente o que se perde numa refatoração
 * distraída.
 */
class CurrentActivityHolderTest {

    private val holder = CurrentActivityHolder()
    private val activity = mockk<Activity>()
    private val outra = mockk<Activity>()

    @Test
    fun `comeca sem Activity`() {
        assertThat(holder.current()).isNull()
    }

    @Test
    fun `guarda a Activity que resumiu`() {
        holder.onActivityResumed(activity)

        assertThat(holder.current()).isSameInstanceAs(activity)
    }

    @Test
    fun `solta a referencia quando a Activity pausa`() {
        holder.onActivityResumed(activity)

        holder.onActivityPaused(activity)

        assertThat(holder.current()).isNull()
    }

    @Test
    fun `pause de outra Activity nao apaga a atual`() {
        // Acontece na transicao entre telas: a nova resume antes de a antiga
        // pausar. Se o pause da antiga limpasse, a ponte ficaria sem Activity
        // exatamente durante a navegacao.
        holder.onActivityResumed(activity)
        holder.onActivityResumed(outra)

        holder.onActivityPaused(activity)

        assertThat(holder.current()).isSameInstanceAs(outra)
    }

    @Test
    fun `a Activity mais recente substitui a anterior`() {
        holder.onActivityResumed(activity)

        holder.onActivityResumed(outra)

        assertThat(holder.current()).isSameInstanceAs(outra)
    }
}
