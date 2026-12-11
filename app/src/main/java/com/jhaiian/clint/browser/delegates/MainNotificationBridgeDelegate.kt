package com.jhaiian.clint.browser.delegates
import com.jhaiian.clint.browser.MainActivity

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.webkit.WebView
import androidx.core.app.NotificationCompat
import com.jhaiian.clint.R
import com.jhaiian.clint.shortcuts.ShortcutNotifications
import org.json.JSONObject

internal const val WEB_NOTIFICATION_CHANNEL_ID = "clint_web_notifications"

internal fun MainActivity.createWebNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            WEB_NOTIFICATION_CHANNEL_ID,
            getString(R.string.web_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.web_notification_channel_desc)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}

internal fun WebView.resolveBridgePermission(callbackId: String, granted: Boolean, payload: String? = null) {
    val safeId = callbackId.replace("'", "")
    val extra = payload?.let { "," + JSONObject.quote(it) }.orEmpty()
    evaluateJavascript("window._ClintResolvePermission('$safeId','${if (granted) "granted" else "denied"}'$extra)", null)
}

internal fun MainActivity.postWebNotification(title: String, body: String, tag: String, origin: String) {
    val shortcut = ShortcutNotifications.shortcutFor(this, origin)
    val channelId = if (shortcut != null) ShortcutNotifications.channelId(this, shortcut) else WEB_NOTIFICATION_CHANNEL_ID
    val displayTitle = if (origin.isNotEmpty() && shortcut == null) "$origin: $title" else title
    val builder = NotificationCompat.Builder(this, channelId)
        .setSmallIcon(R.drawable.ic_notification_24)
        .setContentTitle(displayTitle)
        .setAutoCancel(true)
    if (body.isNotEmpty()) builder.setContentText(body)
    if (shortcut != null) {
        builder.setSubText(shortcut.name)
        builder.setContentIntent(ShortcutNotifications.contentIntent(this, shortcut))
    }
    val notifId = if (tag.isNotEmpty()) (origin + tag).hashCode() else System.currentTimeMillis().toInt()
    getSystemService(NotificationManager::class.java).notify(notifId, builder.build())
}
