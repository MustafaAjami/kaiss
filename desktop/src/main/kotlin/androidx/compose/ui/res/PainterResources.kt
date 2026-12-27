package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.qais.poet.R
import org.jetbrains.skia.Image

@Composable
fun painterResource(id: Int): Painter {
    return remember(id) {
        val resourceName = when (id) {
            R.drawable.poet -> "poet.jpg"
            else -> "icon.png"
        }
        try {
            val bytes = Thread.currentThread().contextClassLoader
                .getResourceAsStream(resourceName)?.readBytes()
            if (bytes != null) {
                BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap())
            } else {
                ColorPainter(Color(0xFF191335))
            }
        } catch (_: Exception) {
            ColorPainter(Color(0xFF191335))
        }
    }
}
