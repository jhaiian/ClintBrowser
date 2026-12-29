package com.jhaiian.clint.browser.glass

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.PixelCopy
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.jhaiian.clint.ui.glass.ScreenLayer
import com.jhaiian.clint.ui.glass.ToneGrid
import com.jhaiian.clint.ui.glass.ToneRange
import com.jhaiian.clint.ui.glass.copyOnRedraws
import com.jhaiian.clint.ui.glass.copyPixels
import com.jhaiian.clint.util.ignoreErrors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.abs
import kotlin.math.roundToInt

@Stable
class PageCopy(private val activity: ComponentActivity) : ScreenLayer {

    private class Frame(val page: View, val visible: Rect, val image: ImageBitmap, val tones: ToneGrid) {
        fun area(): Rect {
            val location = IntArray(2)
            page.getLocationOnScreen(location)
            return visible.translate(location[0].toFloat(), location[1].toFloat())
        }
    }

    private var shownPage: View? by mutableStateOf(null)
    private var frame: Frame? by mutableStateOf(null)
    private val copying = Mutex()
    private val panels = mutableSetOf<LayoutCoordinates>()

    var page: View?
        get() = shownPage
        set(value) {
            if (value === shownPage) return
            shownPage = value
            frame = null
        }

    override fun DrawScope.drawOnScreen(panel: LayoutCoordinates) {
        panels.add(panel)
        val shown = frame ?: return
        val area = shown.area()
        val pageSize = IntSize(area.width.roundToInt(), area.height.roundToInt())
        val drawPage: DrawScope.() -> Unit = {
            translate(area.left, area.top) { drawImage(shown.image, dstSize = pageSize) }
        }
        scale(1f, -1f, Offset(0f, area.top), drawPage)
        scale(1f, -1f, Offset(0f, area.bottom), drawPage)
        drawPage()
    }

    override fun tonesAt(bounds: Rect): ToneRange? {
        val shown = frame ?: return null
        val area = shown.area()
        if (area.isEmpty) return null
        val left = (bounds.left - area.left) / area.width
        val right = (bounds.right - area.left) / area.width
        val top = (bounds.top - area.top) / area.height
        val bottom = (bounds.bottom - area.top) / area.height
        val mirrored = listOf(top to bottom, -bottom to -top, 2f - bottom to 2f - top)
        return mirrored
            .mapNotNull { (start, end) -> shown.tones.range(Rect(left, start, right, end).intersect(WholePage)) }
            .reduceOrNull(ToneRange::plus)
    }

    override suspend fun stream(soft: Boolean) {
        activity.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            copying.withLock {
                snapshotFlow { shownPage }.collectLatest { current ->
                    if (current != null) follow(current, if (soft) SOFT_SCALE else SHARP_SCALE)
                }
            }
        }
    }

    private suspend fun follow(page: View, scale: Float) {
        val window = activity.window
        var taken = false
        var waited = false
        window.decorView.copyOnRedraws { buffers ->
            val visible = android.graphics.Rect()
            if (!page.getGlobalVisibleRect(visible)) return@copyOnRedraws false
            val covered = isCovered(visible)
            if (covered && taken && frame?.visible?.width == visible.width().toFloat()) return@copyOnRedraws true
            if (covered && !waited) {
                waited = true
                return@copyOnRedraws false
            }
            waited = false
            val location = IntArray(2)
            page.getLocationInWindow(location)
            val area = visible.toComposeRect()
            val visibleInPage = area.translate(-location[0].toFloat(), -location[1].toFloat())
            val bitmap = buffers.next(
                (visible.width() * scale).roundToInt().coerceAtLeast(1),
                (visible.height() * scale).roundToInt().coerceAtLeast(1)
            )
            if (covered) {
                page.drawInto(bitmap, visibleInPage)
            } else {
                if (!copyPixels { finished, handler -> PixelCopy.request(window, visible, bitmap, finished, handler) }) return@copyOnRedraws false
                bitmap.hidePanels(area)
            }
            if (covered || frame == null || buffers.differs(bitmap)) {
                frame = Frame(page, visibleInPage, bitmap.asImageBitmap(), ToneGrid(bitmap))
                buffers.swap()
            }
            taken = true
            true
        }
    }

    private fun isCovered(visible: android.graphics.Rect): Boolean =
        panels.any { it.isAttached && it.size.width >= visible.width() && it.size.height >= visible.height() }

    private fun View.drawInto(target: Bitmap, area: Rect) {
        target.eraseColor(0)
        val canvas = Canvas(target)
        canvas.scale(target.width / area.width, target.height / area.height)
        canvas.translate(-scrollX - area.left, -scrollY - area.top)
        ignoreErrors { draw(canvas) }
    }

    private fun Bitmap.hidePanels(area: Rect) {
        panels.retainAll { it.isAttached }
        val scaleX = width / area.width
        val scaleY = height / area.height
        val whole = IntRect(0, 0, width, height)
        panels
            .map { Rect(it.positionInWindow(), it.size.toSize()) }
            .filter { it.overlaps(area) }
            .map {
                Rect(
                    (it.left - area.left) * scaleX,
                    (it.top - area.top) * scaleY,
                    (it.right - area.left) * scaleX,
                    (it.bottom - area.top) * scaleY
                ).roundToIntRect().inflate(1).intersect(whole)
            }
            .sortedBy { abs(it.center.y - whole.center.y) }
            .forEach { mirrorOver(it) }
    }

    private fun Bitmap.mirrorOver(spot: IntRect) {
        val fromAbove = spot.center.y * 2 >= height
        val rows = minOf(spot.height, if (fromAbove) spot.top else height - spot.bottom)
        if (rows <= 0) return
        val strip = IntArray(spot.width * rows)
        getPixels(strip, 0, spot.width, spot.left, if (fromAbove) spot.top - rows else spot.bottom, spot.width, rows)
        repeat(spot.height) { step ->
            val bounce = step % (rows * 2)
            val distance = minOf(bounce, rows * 2 - 1 - bounce)
            val source = if (fromAbove) rows - 1 - distance else distance
            val target = if (fromAbove) spot.top + step else spot.bottom - 1 - step
            setPixels(strip, source * spot.width, spot.width, spot.left, target, spot.width, 1)
        }
    }

    private companion object {
        val WholePage = Rect(0f, 0f, 1f, 1f)
        const val SOFT_SCALE = 1f / 6f
        const val SHARP_SCALE = 1f / 3f
    }
}
