package com.nadinee.yulecraft.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextPosition
import com.nadinee.yulecraft.ui.export.CardExportRenderer
import com.nadinee.yulecraft.ui.theme.BodyFontFamily
import com.nadinee.yulecraft.ui.theme.DisplayFontFamily
import com.nadinee.yulecraft.ui.theme.ForestGreen
import com.nadinee.yulecraft.ui.theme.MonoFontFamily
import com.nadinee.yulecraft.ui.theme.SoftGold
import com.nadinee.yulecraft.ui.theme.WarmCream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Single unified card renderer shared by CardEditorScreen and CardPreviewScreen.
 * Uses proportional metrics identical to [CardExportRenderer] so Preview and exported PNG match 1:1.
 */
@Composable
fun CardCanvas(
    draft: CardDraft,
    modifier: Modifier = Modifier,
    showSafeGuides: Boolean = false,
) {
    val tpl = Templates.get(draft.template)
    val bandTheme = Templates.resolveBandTheme(draft)
    val density = LocalDensity.current

    val textAlign = when (draft.align) {
        CardTextAlign.LEFT -> TextAlign.Start
        CardTextAlign.CENTER -> TextAlign.Center
        CardTextAlign.RIGHT -> TextAlign.End
    }

    val horizontalAlign = when (draft.align) {
        CardTextAlign.LEFT -> Alignment.Start
        CardTextAlign.CENTER -> Alignment.CenterHorizontally
        CardTextAlign.RIGHT -> Alignment.End
    }

    val verticalArrangement = when (draft.position) {
        TextPosition.TOP -> Arrangement.Top
        TextPosition.CENTER -> Arrangement.Center
        TextPosition.BOTTOM -> Arrangement.Bottom
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .shadow(12.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(tpl.bgColor)
            .border(1.dp, SoftGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
    ) {
        val cardWidthPx = with(density) { maxWidth.toPx() }
        val padX = maxWidth * CardExportRenderer.HORIZONTAL_PAD_RATIO
        val bandPadY = maxWidth * CardExportRenderer.BAND_PAD_Y_RATIO
        val gap = maxWidth * CardExportRenderer.BAND_GAP_RATIO
        val senderPadY = maxWidth * CardExportRenderer.SENDER_PAD_Y_RATIO

        val recipientSp = with(density) { (cardWidthPx * CardExportRenderer.RECIPIENT_SIZE_RATIO).toSp() }
        val greetingSp = with(density) { (cardWidthPx * draft.size.previewRatio).toSp() }
        val subtitleSp = with(density) { (cardWidthPx * CardExportRenderer.SUBTITLE_SIZE_RATIO).toSp() }
        val senderSp = with(density) { (cardWidthPx * CardExportRenderer.SENDER_SIZE_RATIO).toSp() }

        // Background artwork
        val imageRes = tpl.imageRes
        if (imageRes != null && tpl.id != TemplateId.BLANK) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = tpl.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Main text slot + sender band
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = verticalArrangement,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bandTheme.bandBg)
                        .padding(horizontal = padX, vertical = bandPadY),
                    horizontalAlignment = horizontalAlign,
                ) {
                    if (draft.recipient.isNotBlank()) {
                        Text(
                            text = draft.recipient,
                            color = bandTheme.secondaryText,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = recipientSp,
                            lineHeight = recipientSp * 1.18f,
                            textAlign = textAlign,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(gap))
                    }

                    Text(
                        text = draft.greeting.trim().ifEmpty { "Merry Christmas!" },
                        color = draft.color.composeColor,
                        fontFamily = if (draft.font.isSerif) DisplayFontFamily else BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = if (draft.font.isItalic) FontStyle.Italic else FontStyle.Normal,
                        fontSize = greetingSp,
                        lineHeight = greetingSp * 1.12f,
                        textAlign = textAlign,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (draft.subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(gap))
                        Text(
                            text = draft.subtitle,
                            color = bandTheme.secondaryText,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = subtitleSp,
                            lineHeight = subtitleSp * 1.22f,
                            textAlign = textAlign,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (draft.sender.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bandTheme.bandBg)
                        .padding(horizontal = padX, vertical = senderPadY),
                ) {
                    Text(
                        text = draft.sender,
                        color = bandTheme.senderText,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = senderSp,
                        lineHeight = senderSp * 1.15f,
                        textAlign = textAlign,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Optional golden frame & corner snowflakes drawn with Compose Canvas
        if (draft.decor) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = size.width * CardExportRenderer.FRAME_INSET_RATIO
                val corner = size.width * CardExportRenderer.FRAME_CORNER_RATIO
                val strokeWidth = (size.width * 0.0038f).coerceAtLeast(1.2f)

                drawRoundRect(
                    color = bandTheme.decorColor,
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = strokeWidth),
                )

                val snowOffset = size.width * CardExportRenderer.SNOWFLAKE_OFFSET_RATIO
                val snowRadius = size.width * CardExportRenderer.SNOWFLAKE_RADIUS_RATIO
                drawCanvasSnowflake(Offset(snowOffset, snowOffset), snowRadius, strokeWidth, bandTheme.decorColor)
                drawCanvasSnowflake(
                    Offset(size.width - snowOffset, snowOffset),
                    snowRadius,
                    strokeWidth,
                    bandTheme.decorColor,
                )
            }
        }

        // Optional Safe-Area Export Guides
        if (showSafeGuides) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        color = WarmCream.copy(alpha = 0.85f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                        ),
                    )
                }
                Text(
                    text = "Safe margin 1:1",
                    color = WarmCream,
                    fontFamily = MonoFontFamily,
                    fontSize = with(density) { 10.dp.toSp() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ForestGreen.copy(alpha = 0.9f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCanvasSnowflake(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    color: Color,
) {
    for (i in 0 until 6) {
        val angle = Math.toRadians((i * 60).toDouble())
        val end = Offset(
            center.x + (radius * cos(angle)).toFloat(),
            center.y + (radius * sin(angle)).toFloat(),
        )
        drawLine(color = color, start = center, end = end, strokeWidth = strokeWidth, cap = StrokeCap.Round)

        val branchStart = radius * 0.58f
        val branchOrigin = Offset(
            center.x + (branchStart * cos(angle)).toFloat(),
            center.y + (branchStart * sin(angle)).toFloat(),
        )
        val branchLen = radius * 0.28f
        val leftAngle = angle - Math.toRadians(40.0)
        val rightAngle = angle + Math.toRadians(40.0)
        drawLine(
            color = color,
            start = branchOrigin,
            end = Offset(
                branchOrigin.x + (branchLen * cos(leftAngle)).toFloat(),
                branchOrigin.y + (branchLen * sin(leftAngle)).toFloat(),
            ),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = branchOrigin,
            end = Offset(
                branchOrigin.x + (branchLen * cos(rightAngle)).toFloat(),
                branchOrigin.y + (branchLen * sin(rightAngle)).toFloat(),
            ),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
