package com.qais.poet.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.qais.poet.R
import com.qais.poet.model.GeneratedPoem
import java.io.File
import java.io.FileOutputStream

object PoetryCardExporter {

    fun renderCardBitmap(context: Context, poem: GeneratedPoem): Bitmap {
        val width = 1080
        val horizontalPadding = 96
        val contentWidth = width - (horizontalPadding * 2)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFE9A8")
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5EEDA")
            textSize = if (poem.verses.size > 10) 34f else 40f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBBCE0")
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        val titleLayout = buildStaticLayout(poem.title, titlePaint, contentWidth)
        val metaLayout = buildStaticLayout(poem.metadataLine(), metaPaint, contentWidth)

        val verseLayouts = poem.verses.map { verse ->
            val line = if (!verse.secondHemistich.isNullOrBlank()) {
                "${verse.firstHemistich}\n✦  ${verse.secondHemistich}"
            } else {
                verse.firstHemistich
            }
            buildStaticLayout(line, versePaint, contentWidth)
        }

        val verseSpacing = if (poem.verses.size > 10) 24 else 32
        val totalVersesHeight = verseLayouts.sumOf { it.height } + (verseLayouts.size * verseSpacing)

        val avatarSize = 136
        val topHeaderHeight = 100 + avatarSize + 32 + titleLayout.height + 16 + metaLayout.height + 56
        val footerHeight = 140
        val height = (topHeaderHeight + totalVersesHeight + footerHeight).coerceAtLeast(1080)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1) Rich midnight gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#0B081B"),
                    Color.parseColor("#191335"),
                    Color.parseColor("#112133")
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2) Subtle radial golden glow behind header
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 212, 175, 55)
        }
        canvas.drawCircle(width / 2f, 180f, 260f, glowPaint)

        // 3) Double ornamental gold borders
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(150, 212, 175, 55)
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = Color.argb(85, 255, 233, 168)
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 42f, 42f, outerBorder)
        canvas.drawRoundRect(RectF(52f, 52f, width - 52f, height - 52f), 32f, 32f, innerBorder)

        // Corner golden stars
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✦", 82f, 92f, starPaint)
        canvas.drawText("✦", width - 82f, 92f, starPaint)
        canvas.drawText("✦", 82f, height - 68f, starPaint)
        canvas.drawText("✦", width - 82f, height - 68f, starPaint)

        // 4) Qais circular portrait avatar
        var y = 92f
        val avatarCx = width / 2f
        val avatarCy = y + avatarSize / 2f
        val rawAvatar = BitmapFactory.decodeResource(context.resources, R.drawable.poet)
        if (rawAvatar != null) {
            val shader = BitmapShader(rawAvatar, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val scale = avatarSize.toFloat() / minOf(rawAvatar.width, rawAvatar.height).toFloat()
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(
                    avatarCx - (rawAvatar.width * scale) / 2f,
                    avatarCy - (rawAvatar.height * scale) / 2f
                )
            }
            shader.setLocalMatrix(matrix)
            val avatarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
            canvas.drawCircle(avatarCx, avatarCy, avatarSize / 2f, avatarPaint)
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = Color.parseColor("#D4AF37")
            }
            canvas.drawCircle(avatarCx, avatarCy, avatarSize / 2f + 2f, ringPaint)
            rawAvatar.recycle()
        }
        y += avatarSize + 30f

        // 5) Poem Title
        canvas.save()
        canvas.translate(horizontalPadding.toFloat(), y)
        titleLayout.draw(canvas)
        canvas.restore()
        y += titleLayout.height + 14f

        // 6) Metadata Subtitle
        canvas.save()
        canvas.translate(horizontalPadding.toFloat(), y)
        metaLayout.draw(canvas)
        canvas.restore()
        y += metaLayout.height + 24f

        // Gold divider line
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2f
            color = Color.argb(130, 212, 175, 55)
        }
        canvas.drawLine(width * 0.25f, y, width * 0.75f, y, dividerPaint)
        y += 38f

        // 7) Verses
        verseLayouts.forEachIndexed { idx, layout ->
            canvas.save()
            canvas.translate(horizontalPadding.toFloat(), y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + verseSpacing
            if (idx < verseLayouts.lastIndex && !poem.verses[idx].secondHemistich.isNullOrBlank()) {
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(90, 212, 175, 55)
                }
                canvas.drawCircle(width / 2f, y - verseSpacing / 2f, 3.5f, dotPaint)
            }
        }

        // 8) Footer signature
        val footerY = height - 86f
        canvas.drawLine(width * 0.32f, footerY - 38f, width * 0.68f, footerY - 38f, dividerPaint)
        val footerLayout = buildStaticLayout("قيس الشاعر ✦ شعرٌ عفيفٌ نقي", footerPaint, contentWidth)
        canvas.save()
        canvas.translate(horizontalPadding.toFloat(), footerY - 18f)
        footerLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    fun exportAndShare(context: Context, poem: GeneratedPoem): Boolean {
        return try {
            val bmp = renderCardBitmap(context, poem)
            val dir = File(context.cacheDir, "cards").apply { mkdirs() }
            val file = File(dir, "qais_poem_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bmp.recycle()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "${poem.title} — قيس الشاعر ✦")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة البطاقة الشعرية"))
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.15f)
            .setIncludePad(true)
            .build()
    }
}
