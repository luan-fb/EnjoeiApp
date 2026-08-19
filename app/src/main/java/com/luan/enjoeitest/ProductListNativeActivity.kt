package com.luan.enjoeitest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.luan.enjoeitest.core.ui.theme.EnjoeiTheme
import com.luan.enjoeitest.presentation.products.screen.ProductListScreen

/**
 * Hospeda a listagem em Compose.
 *
 * Ganhou Activity própria quando o app virou híbrido: antes esta tela era a
 * raiz, agora ela é um destino como a versão Flutter — as duas entram na
 * mesma pilha, abertas pelo mesmo `AppNavigator`.
 */
class ProductListNativeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )
        setContent {
            EnjoeiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProductListScreen()
                }
            }
        }
    }
}
