package com.nadinee.yulecraft.data.model

import androidx.compose.ui.graphics.Color
import com.nadinee.yulecraft.R
import com.nadinee.yulecraft.ui.theme.Burgundy
import com.nadinee.yulecraft.ui.theme.ForestGreen
import com.nadinee.yulecraft.ui.theme.LightOnPrimaryContainer
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.LightOnTertiaryContainer
import com.nadinee.yulecraft.ui.theme.LightPrimaryContainer
import com.nadinee.yulecraft.ui.theme.LightTertiaryContainer
import com.nadinee.yulecraft.ui.theme.SoftGold
import com.nadinee.yulecraft.ui.theme.WarmCream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Templates {
    val all: Map<TemplateId, CardTemplate> = linkedMapOf(
        TemplateId.CLASSIC to CardTemplate(
            id = TemplateId.CLASSIC,
            name = "Classic Christmas",
            shortDescription = "Tree & gifts",
            galleryDescription = "Evergreen tree & gifts",
            style = TemplateStyle.CLASSIC,
            imageRes = R.drawable.tpl_classic_christmas,
            bgColor = ForestGreen,
            bannerBgColor = ForestGreen.copy(alpha = 0.90f),
            previewHeadline = "Merry Christmas",
            previewHeadlineColor = WarmCream,
            defaultColor = TextColorOption.WARM_CREAM,
            defaultDecor = true,
            defaultSubtitle = "Wishing your home warmth and quiet joy.",
        ),
        TemplateId.WINTER to CardTemplate(
            id = TemplateId.WINTER,
            name = "Winter Wonderland",
            shortDescription = "Snowy forest",
            galleryDescription = "Snowy forest & sky",
            style = TemplateStyle.CLASSIC,
            imageRes = R.drawable.tpl_winter_wonderland,
            bgColor = Color(0xFF18324B),
            bannerBgColor = Color(0xD6162230),
            previewHeadline = "Winter Magic",
            previewHeadlineColor = WarmCream,
            defaultColor = TextColorOption.WARM_CREAM,
            defaultDecor = true,
            defaultSubtitle = "May quiet snow and starlight brighten your season.",
        ),
        TemplateId.GOLDEN to CardTemplate(
            id = TemplateId.GOLDEN,
            name = "Golden Christmas",
            shortDescription = "Gold foil & stars",
            galleryDescription = "Gold foil & stars",
            style = TemplateStyle.MINIMAL,
            imageRes = R.drawable.tpl_golden_christmas,
            bgColor = ForestGreen,
            bannerBgColor = ForestGreen.copy(alpha = 0.90f),
            previewHeadline = "Happy Holidays",
            previewHeadlineColor = SoftGold,
            defaultColor = TextColorOption.SOFT_GOLD,
            defaultDecor = true,
            defaultSubtitle = "May your days shine with warmth and celebration.",
        ),
        TemplateId.COZY to CardTemplate(
            id = TemplateId.COZY,
            name = "Cozy Christmas",
            shortDescription = "Fireplace & cocoa",
            galleryDescription = "Fireplace & cocoa",
            style = TemplateStyle.COZY,
            imageRes = R.drawable.tpl_cozy_christmas,
            bgColor = Color(0xFF6F2F28),
            bannerBgColor = Color(0xD61E1B14),
            previewHeadline = "Warm Wishes",
            previewHeadlineColor = WarmCream,
            defaultColor = TextColorOption.WARM_CREAM,
            defaultDecor = true,
            defaultSubtitle = "Sending fireside comfort and cheerful moments.",
        ),
        TemplateId.CUTE to CardTemplate(
            id = TemplateId.CUTE,
            name = "Cute Christmas",
            shortDescription = "Snowman & friends",
            galleryDescription = "Snowman & friends",
            style = TemplateStyle.COZY,
            imageRes = R.drawable.tpl_cute_christmas,
            bgColor = WarmCream,
            bannerBgColor = WarmCream.copy(alpha = 0.92f),
            previewHeadline = "Joyful Season",
            previewHeadlineColor = Burgundy,
            defaultColor = TextColorOption.BURGUNDY,
            defaultDecor = true,
            defaultSubtitle = "Hope your holidays sparkle with smiles and cheer.",
        ),
        TemplateId.MINIMAL to CardTemplate(
            id = TemplateId.MINIMAL,
            name = "Minimal Christmas",
            shortDescription = "Cream & pine sprig",
            galleryDescription = "Cream & pine sprig",
            style = TemplateStyle.MINIMAL,
            imageRes = R.drawable.tpl_minimal_christmas,
            bgColor = WarmCream,
            bannerBgColor = WarmCream.copy(alpha = 0.92f),
            previewHeadline = "Peace & Joy",
            previewHeadlineColor = ForestGreen,
            defaultColor = TextColorOption.FOREST_GREEN,
            defaultDecor = false,
            defaultSubtitle = "Wishing you a calm and luminous new year.",
        ),
        TemplateId.BLANK to CardTemplate(
            id = TemplateId.BLANK,
            name = "Blank Cardstock",
            shortDescription = "Warm cream",
            galleryDescription = "Design your own from scratch",
            style = null,
            imageRes = null,
            bgColor = WarmCream,
            bannerBgColor = Color.Transparent,
            previewHeadline = "Merry Christmas",
            previewHeadlineColor = ForestGreen,
            defaultColor = TextColorOption.FOREST_GREEN,
            defaultDecor = true,
            defaultSubtitle = "Write your own timeless holiday wish.",
        ),
    )

    val galleryIds: List<TemplateId> = listOf(
        TemplateId.CLASSIC,
        TemplateId.WINTER,
        TemplateId.GOLDEN,
        TemplateId.COZY,
        TemplateId.CUTE,
        TemplateId.MINIMAL,
    )

    val featuredIds: List<TemplateId> = listOf(
        TemplateId.CLASSIC,
        TemplateId.COZY,
    )

    val greetingPresets: List<String> = listOf(
        "Merry Christmas!",
        "Happy Holidays!",
        "Wishing You a Magical Christmas!",
        "May Your Holidays Be Filled with Joy!",
        "С Новым годом!",
    )

    val recipientPresets: List<QuickChipPreset> = listOf(
        QuickChipPreset("Mom & Dad", "Dear Mom & Dad,"),
        QuickChipPreset("Emma & Liam", "Dear Emma & Liam,"),
        QuickChipPreset("Friends", "Dear Friends,"),
        QuickChipPreset("Дорогой друг", "Дорогой друг,"),
    )

    val senderPresets: List<QuickChipPreset> = listOf(
        QuickChipPreset("With love", "With love, Sofia"),
        QuickChipPreset("Warmly", "Warmly, Sofia"),
        QuickChipPreset("Best wishes", "Best wishes, Sofia"),
        QuickChipPreset("С теплом", "С теплом, Софья"),
    )

    val readyMadeInspiration: List<InspirationPreset> = listOf(
        InspirationPreset(
            badge = "Golden Christmas",
            badgeBg = LightTertiaryContainer,
            badgeText = LightOnTertiaryContainer,
            headline = "Wishing You a Magical Christmas!",
            meta = "To: Elena · From: Mark",
            draft = CardDraft(
                template = TemplateId.GOLDEN,
                greeting = "Wishing You a Magical Christmas!",
                subtitle = "May every evening glow with warmth and laughter.",
                recipient = "Dear Elena,",
                sender = "With love, Mark",
                color = TextColorOption.SOFT_GOLD,
                font = TextFontOption.CLASSIC,
                size = TextSizeOption.MEDIUM,
                align = CardTextAlign.CENTER,
                position = TextPosition.CENTER,
                decor = true,
            ),
        ),
        InspirationPreset(
            badge = "Minimal Christmas",
            badgeBg = LightPrimaryContainer,
            badgeText = LightOnPrimaryContainer,
            headline = "С Новым годом и Рождеством!",
            meta = "To: Мама и Папа · From: Аня",
            draft = CardDraft(
                template = TemplateId.MINIMAL,
                greeting = "С Новым годом и Рождеством!",
                subtitle = "Пусть в доме всегда будет уют и свет.",
                recipient = "Дорогие Мама и Папа,",
                sender = "С теплом, Аня",
                color = TextColorOption.FOREST_GREEN,
                font = TextFontOption.CLASSIC,
                size = TextSizeOption.SMALL,
                align = CardTextAlign.CENTER,
                position = TextPosition.TOP,
                decor = false,
            ),
        ),
    )

    val initialSavedCards: List<SavedCard> = listOf(
        SavedCard(
            id = "seed-emma-liam",
            draft = CardDraft(
                editingCardId = "seed-emma-liam",
                template = TemplateId.CLASSIC,
                greeting = "Merry Christmas!",
                subtitle = "Wishing your home warmth and quiet joy.",
                recipient = "Dear Emma & Liam,",
                sender = "With love, Sofia",
                color = TextColorOption.WARM_CREAM,
                font = TextFontOption.CLASSIC,
                size = TextSizeOption.MEDIUM,
                align = CardTextAlign.CENTER,
                position = TextPosition.TOP,
                decor = true,
            ),
            savedAt = "Dec 19",
            timestamp = 1734610000000L,
        ),
        SavedCard(
            id = "seed-grandparents",
            draft = CardDraft(
                editingCardId = "seed-grandparents",
                template = TemplateId.COZY,
                greeting = "Warmest Holiday Wishes",
                subtitle = "Sending fireside comfort and cheerful moments.",
                recipient = "Dear Grandma & Grandpa,",
                sender = "With love, Sofia",
                color = TextColorOption.WARM_CREAM,
                font = TextFontOption.CLASSIC,
                size = TextSizeOption.MEDIUM,
                align = CardTextAlign.CENTER,
                position = TextPosition.TOP,
                decor = true,
            ),
            savedAt = "Dec 18",
            timestamp = 1734523600000L,
        ),
        SavedCard(
            id = "seed-alex-team",
            draft = CardDraft(
                editingCardId = "seed-alex-team",
                template = TemplateId.GOLDEN,
                greeting = "С Новым годом!",
                subtitle = "Thank you for a wonderful year together.",
                recipient = "For Alex & Team,",
                sender = "Best wishes, Sofia",
                color = TextColorOption.SOFT_GOLD,
                font = TextFontOption.CLASSIC,
                size = TextSizeOption.MEDIUM,
                align = CardTextAlign.CENTER,
                position = TextPosition.CENTER,
                decor = true,
            ),
            savedAt = "Dec 17",
            timestamp = 1734437200000L,
        ),
    )

    fun get(id: TemplateId): CardTemplate = all[id] ?: all.getValue(TemplateId.CLASSIC)

    val drawColorOptions: List<Pair<String, Long>> = listOf(
        "Burgundy" to 0xFF99443A,
        "Forest Green" to 0xFF173F35,
        "Soft Gold" to 0xFFD8B978,
        "Warm Cream" to 0xFFFFF8EC,
        "Charcoal" to 0xFF1E1B14,
    )

    val centerCaptionPresets: List<String> = listOf(
        "Made with love ♥",
        "Warmest Wishes",
        "С любовью в Новый год",
        "Joy & Peace · 2027",
    )

    fun createDraftFor(id: TemplateId): CardDraft {
        val tpl = get(id)
        val greeting = when (id) {
            TemplateId.MINIMAL -> "Peace & Joy"
            TemplateId.CUTE -> "Joyful Season!"
            else -> "Merry Christmas!"
        }
        return CardDraft(
            template = id,
            greeting = greeting,
            subtitle = tpl.defaultSubtitle,
            recipient = "Dear Emma & Liam,",
            sender = "With love, Sofia",
            color = tpl.defaultColor,
            font = TextFontOption.CLASSIC,
            size = TextSizeOption.MEDIUM,
            align = CardTextAlign.CENTER,
            position = if (id == TemplateId.GOLDEN) TextPosition.CENTER else TextPosition.TOP,
            decor = tpl.defaultDecor,
            blankBgColor = BlankBgColor.WARM_CREAM,
            blankCenterMode = if (id == TemplateId.BLANK) BlankCenterMode.CAPTION else BlankCenterMode.NONE,
            centerCaption = if (id == TemplateId.BLANK) "Made with love ♥" else "",
            customImagePath = null,
            drawingStrokes = emptyList(),
        )
    }

    /**
     * Resolves high-contrast band and accent colors shared by BOTH Compose preview and PNG export.
     */
    fun resolveBandTheme(draft: CardDraft): BandTheme {
        val isLightInk = !draft.color.isDark
        if (draft.template == TemplateId.BLANK) {
            if (draft.blankBgColor.isDark) {
                return BandTheme(
                    bandBg = if (isLightInk) Color.Transparent else Color(0xEBFFF8EC),
                    bandBgArgb = if (isLightInk) 0x00000000 else 0xEBFFF8EC.toInt(),
                    secondaryText = if (isLightInk) Color(0xE6FFF8EC) else LightOnSurfaceVariant,
                    secondaryTextArgb = if (isLightInk) 0xE6FFF8EC.toInt() else 0xFF4A463E.toInt(),
                    senderText = if (isLightInk) SoftGold else Burgundy,
                    senderTextArgb = if (isLightInk) 0xFFD8B978.toInt() else 0xFF99443A.toInt(),
                    decorColor = SoftGold.copy(alpha = 0.85f),
                    decorArgb = 0xD9D8B978.toInt(),
                )
            }
            return if (isLightInk) {
                BandTheme(
                    bandBg = Color(0xEB173F35),
                    bandBgArgb = 0xEB173F35.toInt(),
                    secondaryText = Color(0xF2FFF8EC),
                    secondaryTextArgb = 0xF2FFF8EC.toInt(),
                    senderText = SoftGold,
                    senderTextArgb = 0xFFD8B978.toInt(),
                    decorColor = SoftGold.copy(alpha = 0.80f),
                    decorArgb = 0xCCD8B978.toInt(),
                )
            } else {
                BandTheme(
                    bandBg = Color.Transparent,
                    bandBgArgb = 0x00000000,
                    secondaryText = LightOnSurfaceVariant,
                    secondaryTextArgb = 0xFF4A463E.toInt(),
                    senderText = Burgundy,
                    senderTextArgb = 0xFF99443A.toInt(),
                    decorColor = Color(0xD9B89044),
                    decorArgb = 0xD9B89044.toInt(),
                )
            }
        }

        return if (isLightInk) {
            val (bg, argb) = when (draft.template) {
                TemplateId.WINTER -> Color(0xD6162230) to 0xD6162230.toInt()
                TemplateId.COZY -> Color(0xD61E1B14) to 0xD61E1B14.toInt()
                else -> Color(0xE6173F35) to 0xE6173F35.toInt()
            }
            BandTheme(
                bandBg = bg,
                bandBgArgb = argb,
                secondaryText = Color(0xF2FFF8EC),
                secondaryTextArgb = 0xF2FFF8EC.toInt(),
                senderText = SoftGold,
                senderTextArgb = 0xFFD8B978.toInt(),
                decorColor = SoftGold.copy(alpha = 0.82f),
                decorArgb = 0xD1D8B978.toInt(),
            )
        } else {
            BandTheme(
                bandBg = Color(0xEBFFF8EC),
                bandBgArgb = 0xEBFFF8EC.toInt(),
                secondaryText = LightOnSurfaceVariant,
                secondaryTextArgb = 0xFF4A463E.toInt(),
                senderText = Burgundy,
                senderTextArgb = 0xFF99443A.toInt(),
                decorColor = Color(0xD9B89044),
                decorArgb = 0xD9B89044.toInt(),
            )
        }
    }

    fun formatShortDate(millis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("MMM d", Locale.US).format(Date(millis))
    }

    fun formatCardTitle(recipient: String): String {
        val cleaned = recipient
            .trim()
            .replace(Regex("^(dear|for)\\s+", RegexOption.IGNORE_CASE), "")
            .replace(Regex(",\\s*$"), "")
            .trim()
        return if (cleaned.isEmpty()) "Holiday Card" else "For $cleaned"
    }
}
