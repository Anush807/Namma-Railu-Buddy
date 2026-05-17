package com.nammarailu.buddy.data.model

data class Coach(
    val number: String,
    val type: CoachType,
    val position: Int              // 1 = engine side, higher = guard side
)

enum class CoachType(val displayName: String, val colorHex: Long) {
    ENGINE("Engine (Loco)", 0xFF37474F),
    GENERAL("General", 0xFF1565C0),
    LADIES("Ladies", 0xFFAD1457),
    SLEEPER("Sleeper", 0xFF2E7D32),
    RESERVED("Reserved", 0xFFE65100),
    LUGGAGE("Luggage/Guard", 0xFF4E342E)
}
