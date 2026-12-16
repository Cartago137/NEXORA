package com.nexora.app

internal enum class ShellFinish(val label: String, val argb: Long) {
    VIOLET("Violeta", 0xFF574572L),
    GRAPHITE("Grafite", 0xFF515560L),
    EMERALD("Esmeralda", 0xFF19745CL),
    BLUE("Azul", 0xFF305EA1L),
    RED("Vermelho", 0xFFA93947L),
    SILVER("Prata", 0xFFB3BBC5L);

    companion object {
        // Earlier builds persisted an unused green placeholder. Keep the original
        // violet appearance until the player explicitly chooses a new finish.
        fun from(saved: Long) = values().firstOrNull { it.argb == saved } ?: VIOLET
    }
}
