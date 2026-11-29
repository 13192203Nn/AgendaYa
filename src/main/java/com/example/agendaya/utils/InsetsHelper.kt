package com.example.agendaya.utils

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

object InsetsHelper {
    fun aplicarMargenSistema(rootView: View) {
        val paddingIzq = rootView.paddingLeft
        val paddingDer = rootView.paddingRight
        val paddingTopOriginal = rootView.paddingTop
        val paddingBottomOriginal = rootView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                paddingIzq,
                paddingTopOriginal + barras.top,
                paddingDer,
                paddingBottomOriginal + barras.bottom
            )
            insets
        }
    }
}