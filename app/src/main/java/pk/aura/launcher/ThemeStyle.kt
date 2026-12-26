package pk.aura.launcher

import android.graphics.Color

enum class AuraTheme(
    val id: String,
    val title: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accent: Int,
    val iconFill: Int,
    val iconStroke: Int,
    val statusPrefix: String
) {
    NEON(
        id = "neon",
        title = "Neon Glow",
        bgTop = Color.parseColor("#2E1065"),
        bgBottom = Color.parseColor("#09090B"),
        accent = Color.parseColor("#22D3EE"),
        iconFill = Color.parseColor("#3322D3EE"),
        iconStroke = Color.parseColor("#AA22D3EE"),
        statusPrefix = "✦ "
    ),
    GOLD(
        id = "gold",
        title = "Royal Gold",
        bgTop = Color.parseColor("#451A03"),
        bgBottom = Color.parseColor("#0C0A09"),
        accent = Color.parseColor("#FBBF24"),
        iconFill = Color.parseColor("#33FBBF24"),
        iconStroke = Color.parseColor("#BBFBBF24"),
        statusPrefix = "◆ "
    ),
    GLASS(
        id = "glass",
        title = "Aurora Glass",
        bgTop = Color.parseColor("#312E81"),
        bgBottom = Color.parseColor("#831843"),
        accent = Color.parseColor("#F472B6"),
        iconFill = Color.parseColor("#2BFFFFFF"),
        iconStroke = Color.parseColor("#77FFFFFF"),
        statusPrefix = "● "
    ),
    EMERALD(
        id = "emerald",
        title = "Emerald Cyber",
        bgTop = Color.parseColor("#064E3B"),
        bgBottom = Color.parseColor("#020617"),
        accent = Color.parseColor("#34D399"),
        iconFill = Color.parseColor("#3310B981"),
        iconStroke = Color.parseColor("#AA34D399"),
        statusPrefix = "⚡ "
    );

    companion object {
        fun fromId(id: String?): AuraTheme = entries.find { it.id == id } ?: NEON
    }
}

enum class IconShape(val id: String, val title: String, val radiusDp: Float) {
    SQUIRCLE("squircle", "Squircle", 16f),
    CIRCLE("circle", "Circle", 999f),
    SOFT_EDGE("soft", "Soft Box", 8f);

    companion object {
        fun fromId(id: String?): IconShape = entries.find { it.id == id } ?: SQUIRCLE
    }
}
