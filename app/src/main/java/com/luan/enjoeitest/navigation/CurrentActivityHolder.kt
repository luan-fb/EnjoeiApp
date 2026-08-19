package com.luan.enjoeitest.navigation

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference

/**
 * Guarda qual Activity está em primeiro plano.
 *
 * Existe por causa de um problema específico da ponte: quando o Dart pede uma
 * navegação, quem recebe é um handler que vive no escopo do app, não numa
 * Activity — mas `startActivity` precisa de uma. A Activity corrente é sempre
 * a `FlutterActivity` que originou a chamada.
 *
 * A referência é fraca de propósito. Segurar Activity em singleton é o
 * vazamento de memória mais comum do Android, e aqui o objeto vive enquanto o
 * app viver.
 */
class CurrentActivityHolder : Application.ActivityLifecycleCallbacks {

    private var current: WeakReference<Activity>? = null

    /** `null` quando o app está em background ou entre Activities. */
    fun current(): Activity? = current?.get()

    override fun onActivityResumed(activity: Activity) {
        current = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (current?.get() === activity) {
            current = null
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
