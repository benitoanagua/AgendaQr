package com.agendaqr.destinations.data

import android.content.Context
import androidx.core.content.ContextCompat

object AgendaQrAndroidStorage {
    private var filesDir: Context? = null

    fun initialize(context: Context) {
        filesDir = context.applicationContext
    }

    fun requireFilesDir(): Context =
        filesDir ?: throw IllegalStateException("AgendaQrAndroidStorage no inicializado")
}

object BiometricContextHolder {
    var context: Context? = null
}

object BiometricPromptHost {
    var activity: androidx.fragment.app.FragmentActivity? = null

    fun release(activity: androidx.fragment.app.FragmentActivity) {
        if (this.activity == activity) {
            this.activity = null
        }
    }
}
