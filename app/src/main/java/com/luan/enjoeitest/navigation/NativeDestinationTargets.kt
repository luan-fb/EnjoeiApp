package com.luan.enjoeitest.navigation

import android.app.Activity
import com.luan.enjoeitest.MainActivity
import com.luan.enjoeitest.ProductListNativeActivity

/**
 * Qual Activity renderiza cada destino nativo.
 *
 * Ficou separado do [DefaultAppNavigator] por um motivo prático: isto é lógica
 * pura — um mapa de destino para classe — enquanto navegar de fato depende de
 * `Intent` e `startActivity`, que não existem na JVM. Extrair torna a parte
 * que pode dar errado testável sem Robolectric.
 *
 * O `when` é exaustivo sobre o selado, então adicionar um [NativeDestination]
 * sem apontar a Activity vira erro de compilação — não uma tela que não abre.
 */
internal fun activityFor(destination: NativeDestination): Class<out Activity> =
    when (destination) {
        Home -> MainActivity::class.java
        ProductListNative -> ProductListNativeActivity::class.java
    }
