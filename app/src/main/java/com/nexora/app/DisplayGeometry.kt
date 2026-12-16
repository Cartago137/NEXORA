package com.nexora.app

internal data class FittedSize(val width: Float, val height: Float)

/** Largest rectangle that fits inside the available bounds without changing aspect. */
internal fun fitDisplay(
    availableWidth: Float,
    availableHeight: Float,
    aspect: Float,
    scalePercent: Int = 100
): FittedSize {
    if (!availableWidth.isFinite() || !availableHeight.isFinite() ||
        !aspect.isFinite() || aspect <= 0f || availableWidth <= 0f || availableHeight <= 0f) {
        return FittedSize(0f, 0f)
    }
    val width = minOf(availableWidth, availableHeight * aspect) * (scalePercent.coerceIn(60, 100) / 100f)
    return FittedSize(width, width / aspect)
}
