package com.example.wordle.ui.room

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

private const val ENTER_DURATION = 280
private const val EXIT_DURATION = 150

// İleri gidince yeni ekran sağdan, geri dönünce soldan kayarak gelir
fun screenTransition(from: AppScreen?, to: AppScreen?): ContentTransform {
    val direction = if (depthOf(to) >= depthOf(from)) 1 else -1
    val enter = slideInHorizontally(tween(ENTER_DURATION)) { width -> direction * width / 4 } +
        fadeIn(tween(ENTER_DURATION))
    val exit = slideOutHorizontally(tween(EXIT_DURATION)) { width -> -direction * width / 4 } +
        fadeOut(tween(EXIT_DURATION))
    return enter togetherWith exit
}

// Ekranın menüye göre ne kadar içeride olduğu, null giriş ekranıdır
private fun depthOf(screen: AppScreen?): Int = when (screen) {
    null -> 0
    AppScreen.MENU -> 1
    AppScreen.SINGLE, AppScreen.JOURNEY, AppScreen.CREATE, AppScreen.JOIN,
    AppScreen.STATS, AppScreen.FRIENDS -> 2
    AppScreen.LOBBY, AppScreen.COMPARE -> 3
    AppScreen.DUEL -> 4
}
