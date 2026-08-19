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
import com.luan.enjoeitest.navigation.AppNavigator
import com.luan.enjoeitest.navigation.ProductListFlutter
import com.luan.enjoeitest.navigation.ProductListNative
import com.luan.enjoeitest.presentation.home.HomeScreen
import org.koin.android.ext.android.inject

/**
 * Entrada do app. Hospeda a vitrine que abre as duas implementações.
 *
 * Repare que as duas chamadas abaixo são idênticas em forma — só o destino
 * muda. É todo o ponto do [AppNavigator]: a Activity não sabe que uma delas
 * sobe um engine Flutter.
 */
class MainActivity : ComponentActivity() {

    private val navigator: AppNavigator by inject()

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
                    HomeScreen(
                        onOpenNative = {
                            navigator.navigate(this, ProductListNative)
                        },
                        onOpenFlutter = {
                            navigator.navigate(this, ProductListFlutter)
                        },
                    )
                }
            }
        }
    }
}
