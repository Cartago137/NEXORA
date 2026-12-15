package com.nexora.app

// ContentScale.Crop fills the layer before the additional centered zoom.
internal fun wallpaperOffset(requested: Float, zoom: Float): Float {
    val limit = (zoom.coerceIn(1f, 3f) - 1f) / 2f
    return requested.coerceIn(-limit, limit)
}

// One instance per playback session. Keep a separate history per stereo channel
// across JNI batches. The GB speaker profile removes sub-bass and softens edges
// of pulse waves. Coefficients for 44.1 kHz, ~35 Hz high-pass and ~5 kHz low-pass.
internal class GamePcm(private val handheld: Boolean) {
    private val baseline = FloatArray(2)
    private val smooth = FloatArray(2)

    fun process(data: ShortArray, frames: Int) {
        for (i in 0 until frames * 2) {
            val channel = i and 1
            val input = data[i].toFloat()
            val sample = if (handheld) {
                baseline[channel] += 0.005f * (input - baseline[channel])
                smooth[channel] += 0.5f * (input - baseline[channel] - smooth[channel])
                smooth[channel]
            } else input
            data[i] = (sample * 0.60f).toInt().coerceIn(-32768, 32767).toShort()
        }
    }
}
