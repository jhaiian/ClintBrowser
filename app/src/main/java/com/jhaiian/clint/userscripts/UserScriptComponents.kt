package com.jhaiian.clint.userscripts

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.rememberClintFavicon
import com.jhaiian.clint.ui.theme.LocalClintColors

private val VERSION_PART = Regex("\\d+")

internal fun compareUserScriptVersions(first: String, second: String): Int {
    val left = VERSION_PART.findAll(first).map { it.value.toLongOrNull() ?: Long.MAX_VALUE }.toList()
    val right = VERSION_PART.findAll(second).map { it.value.toLongOrNull() ?: Long.MAX_VALUE }.toList()
    for (index in 0 until maxOf(left.size, right.size)) {
        val result = left.getOrElse(index) { 0L }.compareTo(right.getOrElse(index) { 0L })
        if (result != 0) return result
    }
    return 0
}

@Composable
fun UserScriptIcon(metadata: UserScriptMetadata, sourceUrl: String?, size: Dp) {
    val colors = LocalClintColors.current
    val iconUrl = remember(metadata.icon, sourceUrl) { resolveUserScriptIconUrl(metadata.icon, sourceUrl) }
    val scriptIcon = rememberClintFavicon("", iconUrl)
    val siteIcon = rememberClintFavicon(if (scriptIcon == null) sourceUrl.orEmpty() else "")
    val bitmap = scriptIcon ?: siteIcon
    Box(Modifier.size(size).clip(CircleShape).background(colors.surfaceVariant), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = null, modifier = Modifier.size(size * 0.55f))
        } else {
            Icon(Icons.Filled.Code, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(size * 0.5f))
        }
    }
}

@Composable
fun UserScriptSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = LocalClintColors.current.primary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
fun UserScriptPatternList(patterns: List<String>, maxVisible: Int = Int.MAX_VALUE) {
    val colors = LocalClintColors.current
    Column {
        patterns.take(maxVisible).forEach { pattern ->
            Text(
                pattern,
                color = colors.onSurface,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
        val hidden = patterns.size - maxVisible
        if (hidden > 0) {
            Text(
                pluralStringResource(R.plurals.user_scripts_review_more, hidden, hidden),
                color = colors.secondaryText,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }
    }
}

@Composable
fun UserScriptWarningList(warnings: List<UserScriptWarning>) {
    Column(Modifier.fillMaxWidth()) {
        if (warnings.isEmpty()) {
            WarningRow(Icons.Filled.VerifiedUser, stringResource(R.string.user_scripts_permission_none))
        }
        warnings.forEach { warning ->
            when (warning) {
                UserScriptWarning.AnyHostRequests ->
                    WarningRow(Icons.Filled.SyncAlt, stringResource(R.string.user_scripts_permission_any_host))
                is UserScriptWarning.HostRequests ->
                    WarningRow(Icons.Filled.SyncAlt, stringResource(R.string.user_scripts_permission_hosts)) {
                        UserScriptPatternList(warning.hosts, maxVisible = 6)
                    }
                UserScriptWarning.Downloads ->
                    WarningRow(Icons.Filled.Download, stringResource(R.string.user_scripts_permission_downloads))
                UserScriptWarning.PageAccess ->
                    WarningRow(Icons.Filled.DataObject, stringResource(R.string.user_scripts_permission_page_access))
                UserScriptWarning.OpenTabs ->
                    WarningRow(Icons.AutoMirrored.Filled.OpenInNew, stringResource(R.string.user_scripts_permission_open_tabs))
                UserScriptWarning.Clipboard ->
                    WarningRow(Icons.Filled.ContentPaste, stringResource(R.string.user_scripts_permission_clipboard))
            }
        }
    }
}

@Composable
private fun WarningRow(icon: ImageVector, text: String, details: (@Composable () -> Unit)? = null) {
    val colors = LocalClintColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Icon(icon, contentDescription = null, tint = colors.iconTint, modifier = Modifier.padding(top = 1.dp).size(20.dp))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(text, color = colors.onSurface, fontSize = 14.sp)
            if (details != null) {
                Box(Modifier.padding(top = 4.dp)) { details() }
            }
        }
    }
}
