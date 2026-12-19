package com.nadinee.yulecraft.ui.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.nadinee.yulecraft.data.model.BlankCenterMode
import com.nadinee.yulecraft.data.model.CardDraft
import com.nadinee.yulecraft.data.model.CardTextAlign
import com.nadinee.yulecraft.data.model.TemplateId
import com.nadinee.yulecraft.data.model.Templates
import com.nadinee.yulecraft.data.model.TextPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact 1080x1440 (3:4) PNG exporter whose layout ratios match [com.nadinee.yulecraft.ui.components.CardCanvas].
 */
object CardExportRenderer {

    const val EXPORT_WIDTH = 1080
    const val EXPORT_HEIGHT = 1440

    const val HORIZONTAL_PAD_RATIO = 0.078f
    const val BAND_PAD_Y_RATIO = 0.054f
    const val BAND_GAP_RATIO = 0.017f
    const val SENDER_PAD_Y_RATIO = 0.041f
    const val FRAME_INSET_RATIO = 0.041f
    const val FRAME_CORNER_RATIO = 0.026f
    const val SNOWFLAKE_OFFSET_RATIO = 0.094f
    const val SNOWFLAKE_RADIUS_RATIO = 0.024f
    const val RECIPIENT_SIZE_RATIO = 0.035f
    const val SUBTITLE_SIZE_RATIO = 0.037f
    const val SENDER_SIZE_RATIO = 0.039f

    fun renderBitmap(context: Context, draft: CardDraft): Bitmap {
        val bitmap = Bitmap.createBitmap(EXPORT_WIDTH, EXPORT_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val tpl = Templates.get(draft.template)
        val isBlank = tpl.id == TemplateId.BLANK
        val bandTheme = Templates.resolveBandTheme(draft)

        // Base background color
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isBlank) {
                draft.blankBgColor.argbInt
            } else {
                android.graphics.Color.argb(
                    (tpl.bgColor.alpha * 255).toInt(),
                    (tpl.bgColor.red * 255).toInt(),
                    (tpl.bgColor.green * 255).toInt(),
                    (tpl.bgColor.blue * 255).toInt(),
                )
            }
        }
        canvas.drawRect(0f, 0f, EXPORT_WIDTH.toFloat(), EXPORT_HEIGHT.toFloat(), bgPaint)

        // Background illustration (Center-Crop)
        val imageRes = tpl.imageRes
        if (imageRes != null && !isBlank) {
            val source = BitmapFactory.decodeResource(context.resources, imageRes)
            if (source != null) {
                drawCenterCrop(canvas, source, EXPORT_WIDTH, EXPORT_HEIGHT)
                source.recycle()
            }
        } else {
            val grainPaint = Paint().apply {
                color = if (draft.blankBgColor.isDark) {
                    android.graphics.Color.argb(10, 255, 248, 236)
                } else {
                    android.graphics.Color.argb(14, 216, 185, 120)
                }
            }
            for (i in 0 until 1800) {
                val px = ((i * 7919) % EXPORT_WIDTH).toFloat()
                val py = ((i * 6271) % EXPORT_HEIGHT).toFloat()
                canvas.drawRect(px, py, px + 2f, py + 2f, grainPaint)
            }
        }

        // Blank Card Center Content: Photo
        if (isBlank && draft.blankCenterMode == BlankCenterMode.PHOTO && !draft.customImagePath.isNullOrBlank()) {
            val photoFile = File(draft.customImagePath)
            if (photoFile.exists()) {
                val photoBitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                if (photoBitmap != null) {
                    val left = EXPORT_WIDTH * 0.12f
                    val top = EXPORT_HEIGHT * 0.34f
                    val right = left + EXPORT_WIDTH * 0.76f
                    val bottom = top + EXPORT_HEIGHT * 0.39f
                    val rectF = RectF(left, top, right, bottom)
                    val clipPath = Path().apply {
                        addRoundRect(rectF, 28f, 28f, Path.Direction.CW)
                    }
                    canvas.save()
                    canvas.clipPath(clipPath)
                    drawCenterCropInto(canvas, photoBitmap, rectF)
                    canvas.restore()
                    photoBitmap.recycle()

                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 4f
                        color = 0xD9D8B978.toInt()
                    }
                    canvas.drawRoundRect(rectF, 28f, 28f, borderPaint)
                }
            }
        }

        // Blank Card Center Content: Caption
        if (isBlank && draft.blankCenterMode == BlankCenterMode.CAPTION && draft.centerCaption.isNotBlank()) {
            val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (draft.blankBgColor.isDark) 0xFFD8B978.toInt() else 0xFF99443A.toInt()
                textSize = 54f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            }
            val captionMaxW = (EXPORT_WIDTH * 0.72f).toInt()
            val captionLayout = buildLayout(
                draft.centerCaption.trim(),
                captionPaint,
                captionMaxW,
                Layout.Alignment.ALIGN_CENTER,
                1.2f,
            )
            val centerY = EXPORT_HEIGHT * 0.56f
            val topY = centerY - captionLayout.height / 2f
            val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xD9D8B978.toInt()
                strokeWidth = 3f
            }
            val ruleHalf = 72f
            val midX = EXPORT_WIDTH / 2f
            canvas.drawLine(midX - ruleHalf, topY - 28f, midX + ruleHalf, topY - 28f, rulePaint)
            drawLayout(canvas, captionLayout, (EXPORT_WIDTH - captionMaxW) / 2f, topY)
            canvas.drawLine(
                midX - ruleHalf,
                topY + captionLayout.height + 28f,
                midX + ruleHalf,
                topY + captionLayout.height + 28f,
                rulePaint,
            )
        }

        val padX = (EXPORT_WIDTH * HORIZONTAL_PAD_RATIO).toInt()
        val textMaxWidth = EXPORT_WIDTH - padX * 2
        val bandPadY = EXPORT_WIDTH * BAND_PAD_Y_RATIO
        val gap = EXPORT_WIDTH * BAND_GAP_RATIO
        val senderPadY = EXPORT_WIDTH * SENDER_PAD_Y_RATIO

        val alignment = when (draft.align) {
            CardTextAlign.LEFT -> Layout.Alignment.ALIGN_NORMAL
            CardTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
            CardTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val recipientPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bandTheme.secondaryTextArgb
            textSize = EXPORT_WIDTH * RECIPIENT_SIZE_RATIO
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val greetingStyle = if (draft.font.isItalic) Typeface.BOLD_ITALIC else Typeface.BOLD
        val greetingBase = if (draft.font.isSerif) Typeface.SERIF else Typeface.SANS_SERIF
        val greetingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = draft.color.argbInt
            textSize = draft.size.exportPx
            typeface = Typeface.create(greetingBase, greetingStyle)
        }

        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bandTheme.secondaryTextArgb
            textSize = EXPORT_WIDTH * SUBTITLE_SIZE_RATIO
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val senderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bandTheme.senderTextArgb
            textSize = EXPORT_WIDTH * SENDER_SIZE_RATIO
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val recipientLayout = draft.recipient.trim().takeIf { it.isNotEmpty() }?.let {
            buildLayout(it, recipientPaint, textMaxWidth, alignment, 1.18f)
        }
        val greetingText = draft.greeting.trim().ifEmpty { "Merry Christmas!" }
        val greetingLayout = buildLayout(greetingText, greetingPaint, textMaxWidth, alignment, 1.12f)
        val subtitleLayout = draft.subtitle.trim().takeIf { it.isNotEmpty() }?.let {
            buildLayout(it, subtitlePaint, textMaxWidth, alignment, 1.22f)
        }
        val senderLayout = draft.sender.trim().takeIf { it.isNotEmpty() }?.let {
            buildLayout(it, senderPaint, textMaxWidth, alignment, 1.15f)
        }

        var contentHeight = 0f
        if (recipientLayout != null) {
            contentHeight += recipientLayout.height + gap
        }
        contentHeight += greetingLayout.height
        if (subtitleLayout != null) {
            contentHeight += gap + subtitleLayout.height
        }

        val bandHeight = contentHeight + bandPadY * 2
        val senderBandHeight = if (senderLayout != null) senderLayout.height + senderPadY * 2 else 0f

        val bandTop = when (draft.position) {
            TextPosition.TOP -> 0f
            TextPosition.CENTER -> (EXPORT_HEIGHT - senderBandHeight - bandHeight) / 2f
            TextPosition.BOTTOM -> EXPORT_HEIGHT - senderBandHeight - bandHeight
        }

        val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bandTheme.bandBgArgb
        }

        if (android.graphics.Color.alpha(bandTheme.bandBgArgb) > 0) {
            canvas.drawRect(0f, bandTop, EXPORT_WIDTH.toFloat(), bandTop + bandHeight, bandPaint)
        }

        var cursorY = bandTop + bandPadY
        if (recipientLayout != null) {
            drawLayout(canvas, recipientLayout, padX.toFloat(), cursorY)
            cursorY += recipientLayout.height + gap
        }
        drawLayout(canvas, greetingLayout, padX.toFloat(), cursorY)
        cursorY += greetingLayout.height
        if (subtitleLayout != null) {
            cursorY += gap
            drawLayout(canvas, subtitleLayout, padX.toFloat(), cursorY)
        }

        if (senderLayout != null) {
            val senderTop = EXPORT_HEIGHT - senderBandHeight
            if (android.graphics.Color.alpha(bandTheme.bandBgArgb) > 0) {
                canvas.drawRect(0f, senderTop, EXPORT_WIDTH.toFloat(), EXPORT_HEIGHT.toFloat(), bandPaint)
            }
            drawLayout(canvas, senderLayout, padX.toFloat(), senderTop + senderPadY)
        }

        if (draft.decor) {
            val inset = EXPORT_WIDTH * FRAME_INSET_RATIO
            val corner = EXPORT_WIDTH * FRAME_CORNER_RATIO
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = bandTheme.decorArgb
            }
            canvas.drawRoundRect(
                RectF(inset, inset, EXPORT_WIDTH - inset, EXPORT_HEIGHT - inset),
                corner,
                corner,
                framePaint,
            )

            val snowOffset = EXPORT_WIDTH * SNOWFLAKE_OFFSET_RATIO
            val snowRadius = EXPORT_WIDTH * SNOWFLAKE_RADIUS_RATIO
            drawSnowflake(canvas, snowOffset, snowOffset, snowRadius, bandTheme.decorArgb)
            drawSnowflake(canvas, EXPORT_WIDTH - snowOffset, snowOffset, snowRadius, bandTheme.decorArgb)
        }

        // Blank Card Freehand Strokes
        if (isBlank && draft.drawingStrokes.isNotEmpty()) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            for (stroke in draft.drawingStrokes) {
                if (stroke.points.isEmpty()) continue
                strokePaint.color = stroke.argbInt
                strokePaint.strokeWidth = (stroke.widthRatio * EXPORT_WIDTH).coerceAtLeast(2f)
                val path = Path()
                val first = stroke.points.first()
                path.moveTo(first.x * EXPORT_WIDTH, first.y * EXPORT_HEIGHT)
                if (stroke.points.size == 1) {
                    path.lineTo(first.x * EXPORT_WIDTH + 0.5f, first.y * EXPORT_HEIGHT + 0.5f)
                } else {
                    for (i in 1 until stroke.points.size) {
                        val pt = stroke.points[i]
                        path.lineTo(pt.x * EXPORT_WIDTH, pt.y * EXPORT_HEIGHT)
                    }
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        return bitmap
    }

    private fun buildLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        lineSpacingMult: Float,
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCenterCrop(canvas: Canvas, source: Bitmap, targetW: Int, targetH: Int) {
        drawCenterCropInto(canvas, source, RectF(0f, 0f, targetW.toFloat(), targetH.toFloat()))
    }

    private fun drawCenterCropInto(canvas: Canvas, source: Bitmap, dstRect: RectF) {
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        val dstRatio = dstRect.width() / dstRect.height()
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (source.height * dstRatio).toInt()
            val left = (source.width - cropW) / 2
            Rect(left, 0, left + cropW, source.height)
        } else {
            val cropH = (source.width / dstRatio).toInt()
            val top = (source.height - cropH) / 2
            Rect(0, top, source.width, top + cropH)
        }
        canvas.drawBitmap(source, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawSnowflake(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        colorArgb: Int,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }
        for (i in 0 until 6) {
            val angle = Math.toRadians((i * 60).toDouble())
            val ex = cx + (radius * cos(angle)).toFloat()
            val ey = cy + (radius * sin(angle)).toFloat()
            canvas.drawLine(cx, cy, ex, ey, paint)

            val branchStart = radius * 0.58f
            val bx = cx + (branchStart * cos(angle)).toFloat()
            val by = cy + (branchStart * sin(angle)).toFloat()
            val branchLen = radius * 0.28f
            val leftAngle = angle - Math.toRadians(40.0)
            val rightAngle = angle + Math.toRadians(40.0)
            canvas.drawLine(
                bx,
                by,
                bx + (branchLen * cos(leftAngle)).toFloat(),
                by + (branchLen * sin(leftAngle)).toFloat(),
                paint,
            )
            canvas.drawLine(
                bx,
                by,
                bx + (branchLen * cos(rightAngle)).toFloat(),
                by + (branchLen * sin(rightAngle)).toFloat(),
                paint,
            )
        }
    }

    suspend fun saveCardToGallery(context: Context, draft: CardDraft): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderBitmap(context, draft)
                val fileName = buildFileName(draft)
                val resolver = context.contentResolver

                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/YuleCraft",
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }

                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry")

                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            "Failed to encode PNG"
                        }
                    } ?: error("Could not open output stream")

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        values.clear()
                        values.put(MediaStore.Images.Media.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                    }
                } catch (e: Throwable) {
                    resolver.delete(uri, null, null)
                    throw e
                } finally {
                    bitmap.recycle()
                }
                uri
            }
        }

    suspend fun shareCard(context: Context, draft: CardDraft): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = renderBitmap(context, draft)
                val shareDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
                val file = File(shareDir, buildFileName(draft))
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                bitmap.recycle()

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )

                val shareText = listOf(draft.recipient, draft.greeting, draft.subtitle, draft.sender)
                    .filter { it.isNotBlank() }
                    .joinToString("\n")

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(shareIntent, "Share Holiday Card").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
        }

    private fun buildFileName(draft: CardDraft): String {
        val slug = draft.greeting
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(28)
            .ifEmpty { "holiday-card" }
        return "yulecraft-$slug-${System.currentTimeMillis()}.png"
    }
}
