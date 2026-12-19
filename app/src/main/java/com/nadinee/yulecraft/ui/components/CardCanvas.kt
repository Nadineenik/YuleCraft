package com.nadinee.yulecraft.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nadinee.yulecraft.data.model.BlankCenterMode
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.DrawPoint
import com.nadinee.yulecraft.data.model.DrawStroke
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextPosition
import com.nadinee.yulecraft.ui.export.CardExportRenderer
import com.nadinee.yulecraft.ui.theme.BodyFontFamily
import com.nadinee.yulecraft.ui.theme.Burgundy
import com.nadinee.yulecraft.ui.theme.DisplayFontFamily
import com.nadinee.yulecraft.ui.theme.ForestGreen
import com.nadinee.yulecraft.ui.theme.LightOnSurfaceVariant
import com.nadinee.yulecraft.ui.theme.MonoFontFamily
import com.nadinee.yulecraft.ui.theme.SoftGold
import com.nadinee.yulecraft.ui.theme.WarmCream
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

/**
 * Single unified card renderer shared by CardEditorScreen and CardPreviewScreen.
 * Mirrors [CardExportRenderer] proportions 1:1, including Blank Card Studio layers.
 */
@Composable
fun CardCanvas(
    draft: CardDraft,
    modifier: Modifier = Modifier,
    showSafeGuides: Boolean = false,
    interactiveDraw: Boolean = false,
    drawColorLong: Long = 0xFF99443A,
    drawWidthRatio: Float = 0.015f,
    onAddStroke: ((DrawStroke) -> Unit)? = null,
) {
    val tpl = Templates.get(draft.template)
    val isBlank = tpl.id == TemplateId.BLANK
    val bandTheme = Templates.resolveBandTheme(draft)
    val density = LocalDensity.current

    val activePoints = remember { mutableStateListOf<DrawPoint>() }

    val customPhotoBitmap = remember(draft.customImagePath) {
        val path = draft.customImagePath
        if (path.isNullOrBlank()) {
            null
        } else {
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }
    }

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

    val baseBgColor = if (isBlank) draft.blankBgColor.composeColor else tpl.bgColor

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .shadow(12.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(baseBgColor)
            .border(1.dp, SoftGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .then(
                if (interactiveDraw && isBlank && draft.blankCenterMode == BlankCenterMode.DRAW && onAddStroke != null) {
                    Modifier.pointerInput(drawColorLong, drawWidthRatio) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activePoints.clear()
                                activePoints.add(
                                    DrawPoint(
                                        x = (offset.x / size.width.toFloat()).coerceIn(0f, 1f),
                                        y = (offset.y / size.height.toFloat()).coerceIn(0f, 1f),
                                    ),
                                )
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePoints.add(
                                    DrawPoint(
                                        x = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f),
                                        y = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f),
                                    ),
                                )
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    onAddStroke(
                                        DrawStroke(
                                            colorLong = drawColorLong,
                                            widthRatio = drawWidthRatio,
                                            points = activePoints.toList(),
                                        ),
                                    )
                                    activePoints.clear()
                                }
                            },
                            onDragCancel = {
                                activePoints.clear()
                            },
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        val cardWidthPx = with(density) { maxWidth.toPx() }
        val cardHeight = maxHeight
        val padX = maxWidth * CardExportRenderer.HORIZONTAL_PAD_RATIO
        val bandPadY = maxWidth * CardExportRenderer.BAND_PAD_Y_RATIO
        val gap = maxWidth * CardExportRenderer.BAND_GAP_RATIO
        val senderPadY = maxWidth * CardExportRenderer.SENDER_PAD_Y_RATIO

        val recipientSp = with(density) { (cardWidthPx * CardExportRenderer.RECIPIENT_SIZE_RATIO).toSp() }
        val greetingSp = with(density) { (cardWidthPx * draft.size.previewRatio).toSp() }
        val subtitleSp = with(density) { (cardWidthPx * CardExportRenderer.SUBTITLE_SIZE_RATIO).toSp() }
        val senderSp = with(density) { (cardWidthPx * CardExportRenderer.SENDER_SIZE_RATIO).toSp() }
        val captionSp = with(density) { (cardWidthPx * 0.050f).toSp() }

        // Background artwork for illustrated templates
        val imageRes = tpl.imageRes
        if (imageRes != null && !isBlank) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = tpl.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Blank Card Center Content: Photo
        if (isBlank && draft.blankCenterMode == BlankCenterMode.PHOTO) {
            val photoWidth = maxWidth * 0.76f
            val photoHeight = cardHeight * 0.39f
            Box(
                modifier = Modifier
                    .padding(top = cardHeight * 0.34f)
                    .align(Alignment.TopCenter)
                    .size(width = photoWidth, height = photoHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarmCream.copy(alpha = 0.22f))
                    .border(1.2.dp, SoftGold.copy(alpha = 0.85f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (customPhotoBitmap != null) {
                    Image(
                        bitmap = customPhotoBitmap,
                        contentDescription = "Custom card photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = if (draft.blankBgColor.isDark) WarmCream.copy(alpha = 0.75f) else LightOnSurfaceVariant,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = "Tap \"Choose Photo\" below",
                            color = if (draft.blankBgColor.isDark) WarmCream.copy(alpha = 0.75f) else LightOnSurfaceVariant,
                            fontFamily = BodyFontFamily,
                            fontSize = with(density) { 10.dp.toSp() },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // Blank Card Center Content: Caption
        if (isBlank && draft.blankCenterMode == BlankCenterMode.CAPTION && draft.centerCaption.isNotBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = cardHeight * 0.12f, start = maxWidth * 0.14f, end = maxWidth * 0.14f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(1.dp)
                        .background(SoftGold.copy(alpha = 0.85f)),
                )
                Text(
                    text = draft.centerCaption,
                    color = if (draft.blankBgColor.isDark) SoftGold else Burgundy,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = FontStyle.Italic,
                    fontSize = captionSp,
                    lineHeight = captionSp * 1.2f,
                    textAlign = TextAlign.Center,
                )
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(1.dp)
                        .background(SoftGold.copy(alpha = 0.85f)),
                )
            }
        }

        // Main text slot + sender band
        Column(modifier = Modifier.fillMaxSize()) {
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

        // Optional golden frame & corner snowflakes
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

        // Blank Card Freehand Drawing Layer (rendered on Editor, Preview, and PNG Export)
        if (isBlank && (draft.drawingStrokes.isNotEmpty() || activePoints.isNotEmpty())) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                draft.drawingStrokes.forEach { stroke ->
                    drawNormalizedStroke(stroke.points, stroke.composeColor, stroke.widthRatio)
                }
                if (activePoints.isNotEmpty()) {
                    drawNormalizedStroke(activePoints, Color(drawColorLong), drawWidthRatio)
                }
            }
        }

        // Subtle hint before the first doodle stroke
        if (interactiveDraw && isBlank && draft.blankCenterMode == BlankCenterMode.DRAW &&
            draft.drawingStrokes.isEmpty() && activePoints.isEmpty()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(
                        if (draft.blankBgColor.isDark) WarmCream.copy(alpha = 0.16f)
                        else ForestGreen.copy(alpha = 0.10f),
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Draw with your finger",
                    color = if (draft.blankBgColor.isDark) WarmCream.copy(alpha = 0.85f) else ForestGreen.copy(alpha = 0.80f),
                    fontFamily = BodyFontFamily,
                    fontSize = with(density) { 10.dp.toSp() },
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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNormalizedStroke(
    points: List<DrawPoint>,
    color: Color,
    widthRatio: Float,
) {
    if (points.isEmpty()) return
    val strokePx = (widthRatio * size.width).coerceAtLeast(2f)
    if (points.size == 1) {
        val p = points.first()
        drawCircle(color = color, radius = strokePx / 2f, center = Offset(p.x * size.width, p.y * size.height))
        return
    }
    val path = Path().apply {
        moveTo(points.first().x * size.width, points.first().y * size.height)
        for (i in 1 until points.size) {
            lineTo(points[i].x * size.width, points[i].y * size.height)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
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
