package com.jhaiian.clint.browser.delegates

import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.WindowManager
import android.webkit.WebView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.webkit.WebViewFeature
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.media.BackgroundPlayback
import com.jhaiian.clint.browser.video.VIDEO_TRACK_AUTO
import com.jhaiian.clint.browser.video.VIDEO_TRACK_OFF
import com.jhaiian.clint.browser.video.VideoCandidate
import com.jhaiian.clint.browser.video.VideoFit
import com.jhaiian.clint.browser.video.VideoPipAction
import com.jhaiian.clint.browser.video.VideoPlayerController
import com.jhaiian.clint.browser.video.VideoPlayerSettings
import com.jhaiian.clint.browser.video.VideoSubtitleCues
import com.jhaiian.clint.browser.video.VideoTrackOption
import com.jhaiian.clint.browser.video.canEnterVideoPip
import com.jhaiian.clint.browser.video.registerVideoPipReceiver
import com.jhaiian.clint.browser.video.setVideoBrightness
import com.jhaiian.clint.browser.video.toggleVideoRotation
import com.jhaiian.clint.browser.video.videoBrightness
import com.jhaiian.clint.browser.video.videoPipParams
import com.jhaiian.clint.browser.webview.loadJsAsset
import com.jhaiian.clint.mediacapture.DetectedMedia
import com.jhaiian.clint.mediacapture.MediaCaptureStore
import com.jhaiian.clint.mediacapture.MediaKind
import com.jhaiian.clint.mediacapture.MediaLanguageGuess
import com.jhaiian.clint.mediacapture.SubtitleFileProbe
import com.jhaiian.clint.mediacapture.VideoPreviewActivity
import com.jhaiian.clint.mediacapture.audioTrackName
import com.jhaiian.clint.mediacapture.compatibleAudioTracks
import com.jhaiian.clint.mediacapture.trackLanguageName
import com.jhaiian.clint.tabs.BrowserTab
import com.jhaiian.clint.util.ignoreErrors
import org.json.JSONArray
import org.json.JSONObject
import android.os.SystemClock
import android.widget.Toast
import androidx.core.view.WindowCompat
import com.jhaiian.clint.browser.webview.PageScriptGuard
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val CANDIDATE_ID = Regex("[a-z0-9-]{1,48}")
private const val CAPTURE_PREFIX = "cap:"
private const val SUBTITLE_PREFIX = "sub:"
private const val CAPTURE_SUBTITLE_PREFIX = "capsub:"

internal fun MainActivity.addVideoTakeoverScript(tab: BrowserTab) {
    removeVideoTakeoverScript(tab)
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return
    if (!VideoPlayerSettings.isEnabled(this)) return
    val code = loadJsAsset("video_takeover.js")
        .replace("var TAKE_SITE = true;", "var TAKE_SITE = ${VideoPlayerSettings.isSiteFullscreen(this)};")
    videoTakeoverScriptHandlers[tab.id] = PageScriptGuard.add(tab.webView, code, setOf("*"))
}

internal fun MainActivity.removeVideoTakeoverScript(tab: BrowserTab) {
    videoTakeoverScriptHandlers.remove(tab.id)?.remove()
}

internal fun MainActivity.applyVideoTakeoverSettings() {
    uiState.video.floatingButton = VideoPlayerSettings.isFloatingButton(this)
    val key = "${VideoPlayerSettings.isEnabled(this)}|${VideoPlayerSettings.isSiteFullscreen(this)}"
    if (key == appliedVideoTakeoverKey) return
    appliedVideoTakeoverKey = key
    tabManager.tabs.forEach { addVideoTakeoverScript(it) }
    if (!VideoPlayerSettings.isEnabled(this)) uiState.video.candidate = null
}

private fun MainActivity.isActiveWebView(webView: WebView): Boolean =
    tabManager.activeTab?.webView === webView

internal fun MainActivity.onVideoCandidates(webView: WebView, json: String?) {
    if (!isActiveWebView(webView)) return
    val list = runCatching { JSONArray(json ?: "[]") }.getOrNull() ?: JSONArray()
    val location = IntArray(2).also { webView.getLocationInWindow(it) }
    val viewRight = location[0] + webView.width
    val viewBottom = location[1] + webView.height
    var best: VideoCandidate? = null
    var bestArea = 0L
    for (i in 0 until list.length()) {
        val item = list.optJSONObject(i) ?: continue
        val id = item.optString("id")
        val rect = item.optJSONArray("r") ?: continue
        if (!CANDIDATE_ID.matches(id) || rect.length() != 4) continue
        val candidate = VideoCandidate(
            tabManager.activeTab?.id,
            id,
            location[0] + rect.optInt(0),
            location[1] + rect.optInt(1),
            location[0] + rect.optInt(2),
            location[1] + rect.optInt(3)
        )
        val visibleWidth = (minOf(candidate.right, viewRight) - maxOf(candidate.left, location[0])).coerceAtLeast(0)
        val visibleHeight = (minOf(candidate.bottom, viewBottom) - maxOf(candidate.top, location[1])).coerceAtLeast(0)
        val area = visibleWidth.toLong() * visibleHeight
        if (area > bestArea) {
            best = candidate
            bestArea = area
        }
    }
    uiState.video.candidate = best
}

internal fun MainActivity.onVideoState(webView: WebView, json: String?) {
    if (!isActiveWebView(webView) || !uiState.isFullscreen) return
    val o = runCatching { JSONObject(json ?: return) }.getOrNull() ?: return
    val video = uiState.video
    val wasActive = video.active
    val wasPaused = video.paused
    video.paused = o.optBoolean("p", true)
    video.positionMs = (o.optDouble("t", 0.0) * 1000).toLong()
    val duration = o.optDouble("d", -1.0)
    video.durationMs = if (duration > 0) (duration * 1000).toLong() else -1L
    video.bufferedMs = (o.optDouble("b", 0.0) * 1000).toLong()
    video.rate = o.optDouble("r", 1.0).toFloat()
    val width = o.optInt("w")
    val height = o.optInt("h")
    if (width != video.videoWidth || height != video.videoHeight) applyVideoOrientation(width, height)
    video.videoWidth = width
    video.videoHeight = height
    video.active = true
    video.subtitles = subtitleOptions(o.optJSONArray("tt"), o.optString("cs"))
    updateCaptureTrackOptions()
    autoPickCaptureSubtitle()
    if (video.paused) window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    else window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    if (!wasActive) {
        video.candidate = null
        fullscreenWebView = webView
        video.fit = VideoPlayerSettings.fit(this)
        if (o.optString("f") != video.fit.key) videoCommand("fit", "'${video.fit.key}'")
        if (video.pseudo && !video.inPip && video.videoWidth > 0 && video.videoHeight > 0) {
            requestedOrientation = if (video.videoHeight > video.videoWidth) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }
        if (video.pipPending) {
            video.pipPending = false
            enterVideoPip()
        }
    } else if (video.inPip && wasPaused != video.paused) {
        ignoreErrors { setPictureInPictureParams(videoPipParams(video)) }
    }
}

internal fun MainActivity.onVideoDetached(webView: WebView) {
    if (!isActiveWebView(webView)) return
    uiState.video.active = false
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    if (uiState.video.pseudo) exitFullscreen()
}

internal fun MainActivity.onPageFullscreenHidden() {
    val video = uiState.video
    val pipActive = video.inPip || SystemClock.elapsedRealtime() - video.pipRequestedAt < 3000
    if (fullscreenView != null && video.active && pipActive) {
        fullscreenCallback = null
        fullscreenView?.let { fullscreenContainerView.removeView(it) }
        fullscreenView = null
        video.pseudo = true
        runVideoScript("pin()")
        if (video.resumeAfterPip) {
            video.resumeAfterPip = false
            window.decorView.postDelayed({ if (uiState.video.pseudo) setVideoPaused(false) }, 400)
        }
        return
    }
    exitFullscreen()
}

internal fun MainActivity.refreshVideoCandidates(webView: WebView) {
    uiState.video.candidate = null
    webView.evaluateJavascript("window.__clintVt&&window.__clintVt.refresh()", null)
}

internal fun MainActivity.onVideoTakeoverEnded() {
    (fullscreenWebView ?: tabManager.activeTab?.webView)
        ?.evaluateJavascript("window.__clintVt&&window.__clintVt.release()", null)
    fullscreenWebView = null
    uiState.video.reset()
    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
}

internal fun MainActivity.isVideoFullscreen(): Boolean = fullscreenView != null || uiState.video.pseudo

private fun MainActivity.runVideoScript(call: String) {
    (fullscreenWebView ?: tabManager.activeTab?.webView)
        ?.evaluateJavascript("window.__clintVt&&window.__clintVt.$call", null)
}

internal fun MainActivity.videoCommand(name: String, arg: String = "0") {
    runVideoScript("cmd('$name',$arg)")
}

internal fun MainActivity.setVideoPaused(paused: Boolean) {
    uiState.video.paused = paused
    if (uiState.video.inPip) ignoreErrors { setPictureInPictureParams(videoPipParams(uiState.video)) }
    videoCommand(if (paused) "pause" else "play")
}

internal fun MainActivity.handleVideoTakeoverPlayback(tab: BrowserTab, action: String): Boolean {
    if (!uiState.video.active || tabManager.activeTab?.id != tab.id) return false
    when (action) {
        "play" -> setVideoPaused(false)
        "pause" -> setVideoPaused(true)
        else -> return false
    }
    return true
}

internal fun MainActivity.seekVideo(positionMs: Long) {
    val target = positionMs.coerceAtLeast(0L)
    uiState.video.positionMs = target
    videoCommand("seek", (target / 1000.0).toString())
}

internal fun MainActivity.skipVideo(seconds: Int) {
    val video = uiState.video
    val target = video.positionMs + seconds * 1000L
    video.positionMs = if (video.durationMs > 0) target.coerceIn(0L, video.durationMs) else target.coerceAtLeast(0L)
    videoCommand("skip", seconds.toString())
}

internal fun MainActivity.setVideoRate(rate: Float) {
    uiState.video.rate = rate
    videoCommand("rate", rate.toString())
}

internal fun MainActivity.setVideoFit(fit: VideoFit) {
    uiState.video.fit = fit
    VideoPlayerSettings.saveFit(this, fit)
    videoCommand("fit", "'${fit.key}'")
}

internal fun MainActivity.enterVideoTakeover(pip: Boolean) {
    val candidate = uiState.video.candidate ?: return
    val webView = tabManager.activeTab?.webView ?: return
    if (isVideoFullscreen()) return
    val video = uiState.video
    video.pseudo = true
    video.pipPending = pip
    fullscreenWebView = webView
    uiState.isFullscreen = true
    updateMainContentInsets()
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if (!pip) {
        requestedOrientation = if (candidate.bottom - candidate.top > candidate.right - candidate.left) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }
    webView.evaluateJavascript("window.__clintVt&&window.__clintVt.enter('${candidate.id}')", null)
    window.decorView.postDelayed({
        if (uiState.video.pseudo && !uiState.video.active) exitFullscreen()
    }, 3000)
}

internal fun MainActivity.enterVideoPip() {
    if (!canEnterVideoPip()) return
    uiState.video.pipRequestedAt = SystemClock.elapsedRealtime()
    uiState.video.resumeAfterPip = uiState.video.active && !uiState.video.paused
    ignoreErrors { enterPictureInPictureMode(videoPipParams(uiState.video)) }
}

internal fun MainActivity.onVideoPipModeChanged(inPip: Boolean) {
    uiState.video.inPip = inPip
    if (inPip) {
        if (videoPipReceiver == null) {
            videoPipReceiver = registerVideoPipReceiver { action ->
                when (action) {
                    VideoPipAction.PLAY -> setVideoPaused(false)
                    VideoPipAction.PAUSE -> setVideoPaused(true)
                    VideoPipAction.REWIND -> skipVideo(-VideoPlayerSettings.skipSeconds(this))
                    VideoPipAction.FORWARD -> skipVideo(VideoPlayerSettings.skipSeconds(this))
                }
                ignoreErrors { setPictureInPictureParams(videoPipParams(uiState.video)) }
            }
        }
        return
    }
    releaseVideoPipReceiver()
    scheduleVideoPipDismissCheck()
}

internal fun MainActivity.scheduleVideoPipDismissCheck() {
    window.decorView.postDelayed({
        if (isVideoFullscreen() && !isInPictureInPictureMode && !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            setVideoPaused(true)
            exitFullscreen()
        }
    }, 500)
}

internal fun MainActivity.releaseVideoPipReceiver() {
    videoPipReceiver?.let { ignoreErrors { unregisterReceiver(it) } }
    videoPipReceiver = null
}

internal fun MainActivity.onVideoUserLeaveHint() {
    val video = uiState.video
    if (uiState.isFullscreen && video.active && !video.paused && VideoPlayerSettings.isAutoPip(this)) enterVideoPip()
}

internal fun MainActivity.playVideoInBackground() {
    moveTaskToBack(true)
}

internal fun MainActivity.videoPlayerController(): VideoPlayerController = object : VideoPlayerController {
    override val title: String get() = tabManager.activeTab?.webView?.title.orEmpty()
    override val canPip: Boolean = canEnterVideoPip()
    override val canBackground: Boolean get() = BackgroundPlayback.isEnabled(prefs)
    override fun exit() = exitFullscreen()
    override fun setPaused(paused: Boolean) = setVideoPaused(paused)
    override fun seek(positionMs: Long) = seekVideo(positionMs)
    override fun skip(seconds: Int) = skipVideo(seconds)
    override fun setRate(rate: Float) = setVideoRate(rate)
    override fun setFit(fit: VideoFit) = setVideoFit(fit)
    override fun enterPip() = enterVideoPip()
    override fun playInBackground() = playVideoInBackground()
    override fun toggleRotation() = toggleVideoRotation()
    override fun brightness(): Float = videoBrightness()
    override fun setBrightness(value: Float) = setVideoBrightness(value)
    override fun selectQuality(id: String) {
        if (id.startsWith(CAPTURE_PREFIX)) handOffToNativePlayer(id.removePrefix(CAPTURE_PREFIX), null, autoQuality = false)
    }
    override fun selectAudio(id: String) {
        if (!id.startsWith(CAPTURE_PREFIX)) return
        val video = captureVideoGroup().firstOrNull() ?: return
        handOffToNativePlayer(video.id, id.removePrefix(CAPTURE_PREFIX), autoQuality = true)
    }
    override fun selectSubtitle(id: String) = selectVideoSubtitle(id, announceFailure = true)
}

private val THUMBNAIL_TRACK = Regex("thumb|sprite|storyboard", RegexOption.IGNORE_CASE)

private fun MainActivity.subtitleOptions(list: JSONArray?, captureShowing: String): List<VideoTrackOption> {
    val video = uiState.video
    val page = list?.let { items -> (0 until items.length()).mapNotNull { items.optJSONObject(it) } }.orEmpty()
    val pageSources = page.mapNotNull { item -> item.optString("s").takeIf { it.isNotBlank() } }.toSet()
    val captures = captureSubtitles().filter { it.url !in pageSources }
    if (page.isEmpty() && captures.isEmpty()) return emptyList()
    val external = video.subtitleLoadingId ?: captureShowing.takeIf { it.isNotEmpty() }
    val pageOptions = page.mapIndexed { n, item ->
        VideoTrackOption(
            SUBTITLE_PREFIX + item.optInt("i"),
            trackLanguageName(item.optString("l"), item.optString("g")) ?: getString(R.string.video_player_track, n + 1),
            external == null && item.optBoolean("on")
        )
    }
    val names = captures.map { captureSubtitleName(it) }
    val repeated = names.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    val captureOptions = captures.mapIndexed { n, media ->
        val id = CAPTURE_SUBTITLE_PREFIX + media.id
        val name = names[n]
        val file = subtitleFileName(media)
        val label = when {
            name == null -> file ?: getString(R.string.video_player_track, page.size + n + 1)
            name in repeated && file != null && file != name -> getString(R.string.video_player_subtitle_source, name, file)
            else -> name
        }
        VideoTrackOption(id, label, id == external)
    }
    val off = VideoTrackOption(
        VIDEO_TRACK_OFF,
        getString(R.string.video_player_off),
        pageOptions.none { it.selected } && captureOptions.none { it.selected }
    )
    return listOf(off) + pageOptions + captureOptions
}

private fun subtitleFileName(media: DetectedMedia): String? =
    runCatching { Uri.parse(media.url).lastPathSegment }.getOrNull()?.takeIf { it.isNotBlank() }

private fun captureSubtitleLanguage(media: DetectedMedia): String? =
    media.language?.takeIf { it.isNotBlank() } ?: MediaLanguageGuess.fromUrl(media.url)

private fun captureSubtitleName(media: DetectedMedia): String? =
    trackLanguageName(media.label, captureSubtitleLanguage(media))

private fun MainActivity.captureSubtitles(): List<DetectedMedia> {
    val tabId = tabManager.activeTab?.id ?: return emptyList()
    val video = uiState.video
    val pageSeconds = video.durationMs / 1000.0
    return MediaCaptureStore.observe(tabId).value.filter { media ->
        val seconds = media.durationSeconds
        media.kind == MediaKind.SUBTITLE && media.id !in video.rejectedSubtitleIds &&
            !THUMBNAIL_TRACK.containsMatchIn(media.label.orEmpty() + " " + subtitleFileName(media).orEmpty()) &&
            (seconds == null || seconds <= 0.0 || pageSeconds <= 0.0 || seconds <= pageSeconds + 60.0)
    }.distinctBy { it.url }
}

private fun MainActivity.autoPickCaptureSubtitle() {
    val video = uiState.video
    if (video.subtitleAutoPicked || video.subtitles.isEmpty()) return
    video.subtitleAutoPicked = true
    if (video.subtitles.any { (it.selected && it.id != VIDEO_TRACK_OFF) || it.id.startsWith(SUBTITLE_PREFIX) }) return
    val captures = captureSubtitles()
    val language = Locale.getDefault().language
    val pick = captures.firstOrNull { it.isDefaultTrack }
        ?: captures.firstOrNull { captureSubtitleLanguage(it)?.let { tag -> Locale.forLanguageTag(tag).language == language } == true }
        ?: captures.firstOrNull()
        ?: return
    selectVideoSubtitle(CAPTURE_SUBTITLE_PREFIX + pick.id, announceFailure = false)
}

private fun MainActivity.selectVideoSubtitle(id: String, announceFailure: Boolean) {
    val video = uiState.video
    video.subtitleJob?.cancel()
    video.subtitleJob = null
    video.subtitleLoadingId = null
    if (id.startsWith(CAPTURE_SUBTITLE_PREFIX)) {
        loadCaptureSubtitle(id, announceFailure)
        return
    }
    val index = if (id == VIDEO_TRACK_OFF) -1 else id.removePrefix(SUBTITLE_PREFIX).toIntOrNull() ?: return
    video.subtitles = video.subtitles.map { it.copy(selected = it.id == id) }
    videoCommand("sub", index.toString())
}

private fun MainActivity.loadCaptureSubtitle(optionId: String, announceFailure: Boolean) {
    val video = uiState.video
    val tabId = tabManager.activeTab?.id ?: return
    val media = MediaCaptureStore.observe(tabId).value.firstOrNull { CAPTURE_SUBTITLE_PREFIX + it.id == optionId } ?: return
    video.subtitleLoadingId = optionId
    video.subtitles = video.subtitles.map { it.copy(selected = it.id == optionId) }
    video.subtitleJob = lifecycleScope.launch {
        val cues = withContext(Dispatchers.IO) {
            SubtitleFileProbe.fetchText(media)?.let { VideoSubtitleCues.parse(it) }
        }.orEmpty()
        if (video.subtitleLoadingId != optionId) return@launch
        video.subtitleLoadingId = null
        video.subtitleJob = null
        if (cues.isEmpty() || VideoSubtitleCues.isThumbnailTrack(cues)) {
            video.rejectedSubtitleIds += media.id
            video.subtitles = video.subtitles.filter { it.id != optionId }.map { it.copy(selected = it.id == VIDEO_TRACK_OFF) }
            if (announceFailure) Toast.makeText(this@loadCaptureSubtitle, R.string.video_player_subtitle_failed, Toast.LENGTH_SHORT).show()
            else video.subtitleAutoPicked = false
            return@launch
        }
        val payload = JSONObject().put("id", optionId).put("c", VideoSubtitleCues.toJson(cues))
        videoCommand("subcues", payload.toString())
    }
}

private fun MainActivity.captureVideoGroup(): List<DetectedMedia> {
    val tabId = tabManager.activeTab?.id ?: return emptyList()
    val pageSeconds = uiState.video.durationMs / 1000.0
    val videos = MediaCaptureStore.observe(tabId).value.filter { media ->
        val seconds = media.durationSeconds
        media.kind == MediaKind.VIDEO && (seconds == null || seconds <= 0.0 || pageSeconds <= 0.0 || kotlin.math.abs(seconds - pageSeconds) < 3.0)
    }
    return videos.groupBy { it.groupUrl.orEmpty() }.values
        .maxWithOrNull(compareBy({ group -> group.any { (it.durationSeconds ?: 0.0) > 0.0 } }, { it.size })).orEmpty()
        .sortedWith(compareByDescending<DetectedMedia> { it.height ?: 0 }.thenByDescending { it.bandwidthBitsPerSec ?: 0L })
}

private fun MainActivity.captureQualityLabel(media: DetectedMedia): String =
    media.height?.takeIf { it > 0 }?.let { getString(R.string.video_player_quality_value, it) }
        ?: media.bandwidthBitsPerSec?.takeIf { it > 0 }?.let { getString(R.string.video_player_bitrate, (it / 1000).toInt()) }
        ?: media.label?.takeIf { it.isNotBlank() }
        ?: media.format

private fun MainActivity.updateCaptureTrackOptions() {
    val video = uiState.video
    val tabId = tabManager.activeTab?.id ?: return
    val group = captureVideoGroup()
    val auto = getString(R.string.video_player_auto)
    video.qualities = if (group.size < 2) emptyList() else {
        listOf(VideoTrackOption(VIDEO_TRACK_AUTO, auto, true)) +
            group.map { VideoTrackOption(CAPTURE_PREFIX + it.id, captureQualityLabel(it), false) }
    }
    val audios = group.firstOrNull()?.let { compatibleAudioTracks(it, MediaCaptureStore.observe(tabId).value) }.orEmpty()
    video.audioTracks = if (audios.size < 2) emptyList() else {
        listOf(VideoTrackOption(VIDEO_TRACK_AUTO, auto, true)) +
            audios.mapIndexed { n, audio -> VideoTrackOption(CAPTURE_PREFIX + audio.id, audioTrackName(audio) ?: getString(R.string.video_player_track, n + 1), false) }
    }
}

private fun MainActivity.handOffToNativePlayer(videoId: String, audioId: String?, autoQuality: Boolean) {
    val tabId = tabManager.activeTab?.id ?: return
    val position = uiState.video.positionMs
    setVideoPaused(true)
    exitFullscreen()
    VideoPreviewActivity.start(this, tabId, videoId, audioId, position, autoQuality)
}
