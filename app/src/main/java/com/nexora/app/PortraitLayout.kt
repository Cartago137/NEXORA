package com.nexora.app

internal const val LID_RATIO = .468f

internal data class ShellSize(val width: Float, val height: Float, val horizontal: Boolean) {
    val lid = height * LID_RATIO
    val displayWidth = width * (if (horizontal) .59f else .89f)
    val displayHeight = if (horizontal) height * .81f else lid * .86f - width * .10f
    val screenY = if (horizontal) height * .426f else lid / 2 - width * .02f
    val rail = (width - displayWidth) / 2
}

internal fun consoleShell(width: Float, height: Float): ShellSize {
    if (width > height) return ShellSize(width * .984f, height * .97f, true)
    val w = minOf(width * .95f, height * .64f)
    return ShellSize(w, minOf(height * .986f, w * 2.18f), false)
}

// Keep legacy positions in storage. Limit their rendered displacement to the socket.
internal fun socketShift(saved: Int, socket: Float, cap: Float): Float {
    val travel = ((socket - cap) / 2f).coerceAtLeast(0f)
    return saved.toFloat().coerceIn(-travel, travel)
}
