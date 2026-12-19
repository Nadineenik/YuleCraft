package com.nadinee.yulecraft.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
enum class TemplateId {
    CLASSIC,
    WINTER,
    GOLDEN,
    COZY,
    CUTE,
    MINIMAL,
    BLANK,
}

enum class TemplateStyle(val label: String) {
    CLASSIC("Classic"),
    COZY("Cozy"),
    MINIMAL("Minimal"),
}

@Serializable
enum class TextPosition(val label: String) {
    TOP("Top"),
    CENTER("Center"),
    BOTTOM("Bottom"),
}

@Serializable
enum class TextColorOption(
    val label: String,
    val colorLong: Long,
    val isDark: Boolean,
) {
    WARM_CREAM("Warm Cream", 0xFFFFF8EC, false),
    SOFT_GOLD("Soft Gold", 0xFFD8B978, false),
    FOREST_GREEN("Forest Green", 0xFF173F35, true),
    BURGUNDY("Burgundy", 0xFF99443A, true),
    CHARCOAL("Deep Charcoal", 0xFF1E1B14, true);

    val composeColor: Color get() = Color(colorLong)
    val argbInt: Int get() = colorLong.toInt()
}

@Serializable
enum class TextFontOption(val label: String, val isItalic: Boolean, val isSerif: Boolean) {
    CLASSIC("Classic", isItalic = false, isSerif = true),
    ITALIC("Italic", isItalic = true, isSerif = true),
    MODERN("Modern", isItalic = false, isSerif = false),
}

@Serializable
enum class TextSizeOption(
    val label: String,
    val exportPx: Float,
    val previewRatio: Float, // Fraction of card width
) {
    SMALL("S", 66f, 0.064f),
    MEDIUM("M", 82f, 0.078f),
    LARGE("L", 98f, 0.092f),
}

@Serializable
enum class CardTextAlign {
    LEFT,
    CENTER,
    RIGHT,
}

data class CardTemplate(
    val id: TemplateId,
    val name: String,
    val shortDescription: String,
    val galleryDescription: String,
    val style: TemplateStyle?,
    @DrawableRes val imageRes: Int?,
    val bgColor: Color,
    val bannerBgColor: Color,
    val previewHeadline: String,
    val previewHeadlineColor: Color,
    val defaultColor: TextColorOption,
    val defaultDecor: Boolean,
    val defaultSubtitle: String,
)

@Serializable
enum class BlankCenterMode(val label: String) {
    NONE("None"),
    CAPTION("Caption"),
    PHOTO("Photo"),
    DRAW("Draw"),
}

@Serializable
enum class BlankBgColor(
    val label: String,
    val colorLong: Long,
    val isDark: Boolean,
) {
    WARM_CREAM("Warm Cream", 0xFFFFF8EC, false),
    BLUSH_CREAM("Blush Cream", 0xFFF8E5DF, false),
    SOFT_GOLD("Champagne Gold", 0xFFEAD7AA, false),
    FOREST_GREEN("Forest Green", 0xFF173F35, true),
    BURGUNDY("Burgundy", 0xFF99443A, true),
    MIDNIGHT_BLUE("Midnight Blue", 0xFF18324B, true);

    val composeColor: Color get() = Color(colorLong)
    val argbInt: Int get() = colorLong.toInt()
}

@Serializable
data class DrawPoint(
    val x: Float, // Normalized 0..1 relative to card width
    val y: Float, // Normalized 0..1 relative to card height
)

@Serializable
data class DrawStroke(
    val colorLong: Long,
    val widthRatio: Float, // Relative to card width
    val points: List<DrawPoint>,
) {
    val composeColor: Color get() = Color(colorLong)
    val argbInt: Int get() = colorLong.toInt()
}

@Serializable
data class CardDraft(
    val editingCardId: String? = null,
    val template: TemplateId = TemplateId.CLASSIC,
    val greeting: String = "Merry Christmas!",
    val subtitle: String = "Wishing your home warmth and quiet joy.",
    val recipient: String = "Dear Emma & Liam,",
    val sender: String = "With love, Sofia",
    val color: TextColorOption = TextColorOption.WARM_CREAM,
    val font: TextFontOption = TextFontOption.CLASSIC,
    val size: TextSizeOption = TextSizeOption.MEDIUM,
    val align: CardTextAlign = CardTextAlign.CENTER,
    val position: TextPosition = TextPosition.TOP,
    val decor: Boolean = true,
    // Blank Card Studio customization
    val blankBgColor: BlankBgColor = BlankBgColor.WARM_CREAM,
    val blankCenterMode: BlankCenterMode = BlankCenterMode.NONE,
    val centerCaption: String = "",
    val customImagePath: String? = null,
    val drawingStrokes: List<DrawStroke> = emptyList(),
)

@Serializable
data class SavedCard(
    val id: String,
    val draft: CardDraft,
    val savedAt: String,
    val timestamp: Long,
)

data class BandTheme(
    val bandBg: Color,
    val bandBgArgb: Int,
    val secondaryText: Color,
    val secondaryTextArgb: Int,
    val senderText: Color,
    val senderTextArgb: Int,
    val decorColor: Color,
    val decorArgb: Int,
)

data class InspirationPreset(
    val badge: String,
    val badgeBg: Color,
    val badgeText: Color,
    val headline: String,
    val meta: String,
    val draft: CardDraft,
)

data class QuickChipPreset(
    val label: String,
    val value: String,
)
