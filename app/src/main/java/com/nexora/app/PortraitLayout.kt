package com.nexora.app

internal data class ShellSize(val width: Float, val height: Float) {
    val lid = height * .46f
    val displayWidth = width * .835f
    val displayHeight = lid * .86f - width * .11f
}

internal fun portraitShell(width: Float, height: Float): ShellSize {
    val w = minOf(width * .93f, height * .64f)
    return ShellSize(w, minOf(height * .986f, w * 2.18f))
}
