package com.qais.poet.util

import com.qais.poet.model.GeneratedPoem
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Desktop
import java.awt.Font
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

object PoetryCardExporter {

    fun exportAndOpen(poem: GeneratedPoem): File? {
        return try {
            val img = renderCardImage(poem)
            val picturesDir = File(System.getProperty("user.home"), "Pictures")
            val outDir = File(if (picturesDir.exists()) picturesDir else File(System.getProperty("user.home")), "KaissPoems")
                .apply { mkdirs() }
            val file = File(outDir, "qais_poem_${System.currentTimeMillis()}.png")
            ImageIO.write(img, "png", file)
            if (Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(file)
                } catch (_: Exception) {
                }
            }
            file
        } catch (_: Exception) {
            null
        }
    }

    private fun renderCardImage(poem: GeneratedPoem): BufferedImage {
        val width = 1080
        val verseFontSize = if (poem.verses.size > 10) 30 else 36
        val lineHeight = verseFontSize + 18
        val linesPerVerse = poem.verses.sumOf { if (!it.secondHemistich.isNullOrBlank()) 2 else 1 }
        val versesBlockHeight = linesPerVerse * lineHeight + poem.verses.size * 24
        val height = (460 + versesBlockHeight + 140).coerceAtLeast(1080)

        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)

            // 1) Midnight gradient background
            g.paint = GradientPaint(0f, 0f, Color(0x0B, 0x08, 0x1B), width.toFloat(), height.toFloat(), Color(0x11, 0x21, 0x33))
            g.fillRect(0, 0, width, height)

            // 2) Subtle golden glow
            g.color = Color(212, 175, 55, 28)
            g.fillOval(width / 2 - 240, 40, 480, 320)

            // 3) Double ornamental gold borders
            g.color = Color(212, 175, 55, 150)
            g.stroke = BasicStroke(3f)
            g.draw(RoundRectangle2D.Float(36f, 36f, width - 72f, height - 72f, 42f, 42f))
            g.color = Color(255, 233, 168, 85)
            g.stroke = BasicStroke(1.5f)
            g.draw(RoundRectangle2D.Float(52f, 52f, width - 104f, height - 104f, 32f, 32f))

            // 4) Circular poet avatar
            val avatarSize = 136
            var y = 92
            val avatarStream = Thread.currentThread().contextClassLoader.getResourceAsStream("poet.jpg")
            if (avatarStream != null) {
                val raw = ImageIO.read(avatarStream)
                if (raw != null) {
                    val ax = (width - avatarSize) / 2
                    val oldClip = g.clip
                    g.clip = Ellipse2D.Float(ax.toFloat(), y.toFloat(), avatarSize.toFloat(), avatarSize.toFloat())
                    g.drawImage(raw, ax, y, avatarSize, avatarSize, null)
                    g.clip = oldClip
                    g.color = Color(0xD4, 0xAF, 0x37)
                    g.stroke = BasicStroke(4f)
                    g.draw(Ellipse2D.Float(ax.toFloat(), y.toFloat(), avatarSize.toFloat(), avatarSize.toFloat()))
                }
            }
            y += avatarSize + 52

            fun drawCentered(text: String, font: Font, color: Color, baselineY: Int) {
                g.font = font
                g.color = color
                val fm = g.fontMetrics
                val x = (width - fm.stringWidth(text)) / 2
                g.drawString(text, x, baselineY)
            }

            // 5) Title & metadata
            drawCentered(poem.title, Font("Tahoma", Font.BOLD, 44), Color(0xFF, 0xE9, 0xA8), y)
            y += 48
            drawCentered(poem.metadataLine(), Font("Tahoma", Font.PLAIN, 24), Color(0xD4, 0xAF, 0x37), y)
            y += 32

            // Divider
            g.color = Color(212, 175, 55, 130)
            g.stroke = BasicStroke(2f)
            g.drawLine((width * 0.25).toInt(), y, (width * 0.75).toInt(), y)
            y += 58

            // 6) Verses
            val verseFont = Font("Tahoma", Font.PLAIN, verseFontSize)
            val verseColor = Color(0xF5, 0xEE, 0xDA)
            for (verse in poem.verses) {
                drawCentered(verse.firstHemistich, verseFont, verseColor, y)
                y += lineHeight
                if (!verse.secondHemistich.isNullOrBlank()) {
                    drawCentered(verse.secondHemistich!!, verseFont, verseColor, y)
                    y += lineHeight
                }
                y += 20
            }

            // 7) Footer signature
            val footerY = height - 80
            g.color = Color(212, 175, 55, 120)
            g.drawLine((width * 0.32).toInt(), footerY - 38, (width * 0.68).toInt(), footerY - 38)
            drawCentered("قيس الشاعر ✦ شعرٌ عفيفٌ نقي", Font("Tahoma", Font.BOLD, 24), Color(0xCB, 0xBC, 0xE0), footerY)
        } finally {
            g.dispose()
        }
        return img
    }
}
