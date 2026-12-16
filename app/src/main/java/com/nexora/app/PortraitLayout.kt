package com.nexora.app

// Dimensions in dp, before the 8 dp outer margins on each side.
// A wide phone may need more than half its height to fit GB's 10:9 screen.
// Only redistribute spare space. The deck can still grow for larger buttons.
internal fun portraitDeckMin(width: Float, height: Float, aspect: Float): Float {
    val usable = (height - 16f - 14f - 4f).coerceAtLeast(0f)
    val fullScreen = (width - 16f - 34f).coerceAtLeast(0f) / aspect + 34f
    return (usable - fullScreen).coerceIn(0f, usable * 0.52f)
}
