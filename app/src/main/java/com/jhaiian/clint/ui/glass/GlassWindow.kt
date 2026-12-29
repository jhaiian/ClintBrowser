package com.jhaiian.clint.ui.glass

import android.view.PixelCopy
import android.view.Window
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.jhaiian.clint.ui.findActivity
import kotlin.math.roundToInt

@Composable
fun ProvideWindowGlass(active: Boolean = true, content: @Composable () -> Unit) {
    val style = glassStyleFor(GlassSurface.DIALOGS)
    val view = LocalView.current
    val activity = LocalContext.current.findActivity()
    val live = active && style?.live == true
    val layers: List<ScreenLayer> = remember(live, view, activity) {
        if (!live) {
            emptyList()
        } else {
            val dialog = generateSequence(view.parent) { it.parent }.firstNotNullOfOrNull { (it as? DialogWindowProvider)?.window }
            listOfNotNull(activity?.window, dialog).map(::WindowCopy)
        }
    }
    CompositionLocalProvider(
        LocalGlassStyle provides style,
        LocalGlassBackdrops provides rememberScreenGlass(style, layers),
        LocalInsideGlass provides false,
        content = content
    )
}

@Composable
fun GlassDialog(onDismissRequest: () -> Unit, properties: DialogProperties = DialogProperties(), content: @Composable () -> Unit) {
    ProvideWindowGlass {
        Dialog(onDismissRequest = onDismissRequest, properties = properties, content = content)
    }
}

@Stable
private class WindowCopy(private val window: Window) : CopiedLayer() {

    override suspend fun stream(soft: Boolean) {
        val decor = window.peekDecorView() ?: return
        val scale = if (soft) SOFT_SCALE else SHARP_SCALE
        decor.copyOnRedraws { buffers ->
            val width = (decor.width * scale).roundToInt()
            val height = (decor.height * scale).roundToInt()
            if (width <= 0 || height <= 0) return@copyOnRedraws false
            val bitmap = buffers.next(width, height)
            if (!copyPixels { finished, handler -> PixelCopy.request(window, bitmap, finished, handler) }) return@copyOnRedraws false
            if (buffers.differs(bitmap)) {
                show(bitmap, decor)
                buffers.swap()
            }
            true
        }
    }
}
