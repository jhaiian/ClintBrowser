package com.jhaiian.clint.userscripts

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.jhaiian.clint.settings.common.SettingsRow
import com.jhaiian.clint.ui.AdaptiveWidthContainer
import com.jhaiian.clint.ui.ClintSwitch
import com.jhaiian.clint.ui.glass.GlassPage
import com.jhaiian.clint.ui.glass.GlassTopBar
import com.jhaiian.clint.ui.glass.GlassTopBarScaffold
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
fun UserScriptDetailsScreen(
    script: UserScript,
    masterEnabled: Boolean,
    isUpdating: Boolean,
    interactionLocked: Boolean,
    maxContentWidth: Dp?,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onCheckUpdate: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalClintColors.current
    val context = LocalContext.current
    val untitled = stringResource(R.string.user_scripts_untitled)
    val metadata = remember(script.code, untitled) { UserScriptMetadataParser.parse(script.code, untitled) }
    val warnings = remember(script.code, metadata) { userScriptWarnings(metadata, script.code) }
    val excludes = metadata.excludes + metadata.excludeMatches

    fun formatDate(millis: Long): String =
        DateUtils.formatDateTime(context, millis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR)

    GlassPage {
        GlassTopBarScaffold(
            topBar = {
                GlassTopBar(colors.surface, elevation = 4.dp) {
                    Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.onSurface)
                        }
                        Text(
                            stringResource(R.string.user_scripts_details_title),
                            color = colors.onSurface,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.user_scripts_details_edit), tint = colors.iconTint)
                        }
                    }
                }
                HorizontalDivider(color = colors.divider, thickness = 1.dp)
            }
        ) { topInset ->
            AdaptiveWidthContainer(maxContentWidth) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = topInset).navigationBarsPadding().padding(bottom = 24.dp)) {
                    Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        UserScriptIcon(metadata, script.sourceUrl, 56.dp)
                        Column(Modifier.weight(1f).padding(start = 16.dp)) {
                            Text(
                                metadata.name,
                                color = colors.onSurface,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.semantics { heading() }
                            )
                            if (metadata.version.isNotBlank()) {
                                Text(stringResource(R.string.user_scripts_metadata_version, metadata.version), color = colors.secondaryText, fontSize = 13.sp)
                            }
                            if (metadata.author.isNotBlank()) {
                                Text(stringResource(R.string.user_scripts_metadata_author, metadata.author), color = colors.secondaryText, fontSize = 13.sp)
                            }
                        }
                    }
                    if (metadata.description.isNotBlank()) {
                        Text(
                            metadata.description,
                            color = colors.onSurface,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
                        )
                    }
                    Box(Modifier.padding(top = 12.dp)) {
                        SettingsRow(
                            icon = Icons.Filled.PowerSettingsNew,
                            title = stringResource(R.string.user_scripts_details_run),
                            summary = if (masterEnabled) "" else stringResource(R.string.user_scripts_details_master_off),
                            colors = colors,
                            enabled = !interactionLocked,
                            onClick = { if (!interactionLocked) onToggleEnabled(!script.enabled) },
                            trailing = { ClintSwitch(checked = script.enabled) }
                        )
                    }
                    DetailsSection(stringResource(R.string.user_scripts_review_runs_on)) {
                        if (runsOnAllSites(metadata)) {
                            Text(stringResource(R.string.user_scripts_review_every_site), color = colors.onSurface, fontSize = 14.sp)
                        } else {
                            UserScriptPatternList(metadata.matches + metadata.includes)
                        }
                    }
                    if (excludes.isNotEmpty()) {
                        DetailsSection(stringResource(R.string.user_scripts_details_excludes)) {
                            UserScriptPatternList(excludes)
                        }
                    }
                    DetailsSection(stringResource(R.string.user_scripts_review_permissions)) {
                        UserScriptWarningList(warnings)
                    }
                    if (metadata.requires.isNotEmpty()) {
                        DetailsSection(stringResource(R.string.user_scripts_review_requires)) {
                            UserScriptPatternList(metadata.requires)
                        }
                    }
                    DetailsSection(stringResource(R.string.user_scripts_details_about)) {
                        DetailInfoRow(
                            stringResource(R.string.user_scripts_details_source),
                            script.sourceUrl ?: stringResource(R.string.user_scripts_source_local),
                            monospace = !script.isLocal
                        )
                        if (script.updatedAt > 0L) {
                            DetailInfoRow(stringResource(R.string.user_scripts_details_updated), formatDate(script.updatedAt))
                        }
                        DetailInfoRow(stringResource(R.string.user_scripts_details_added), formatDate(script.createdAt))
                    }
                    HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 20.dp, bottom = 4.dp))
                    DetailsAction(Icons.Filled.Edit, stringResource(R.string.user_scripts_details_edit), onClick = onEdit)
                    if (!script.isLocal) {
                        DetailsAction(
                            Icons.Filled.Update,
                            stringResource(R.string.user_scripts_details_check_update),
                            enabled = !interactionLocked,
                            busy = isUpdating,
                            onClick = onCheckUpdate
                        )
                        DetailsAction(Icons.Filled.ContentCopy, stringResource(R.string.user_scripts_menu_copy_link), onClick = onCopyLink)
                        DetailsAction(Icons.Filled.Share, stringResource(R.string.user_scripts_menu_share_link), onClick = onShareLink)
                    }
                    DetailsAction(
                        Icons.Filled.Delete,
                        stringResource(R.string.user_scripts_details_delete),
                        destructive = true,
                        enabled = !interactionLocked,
                        onClick = onDelete
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailsSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp)) {
        UserScriptSectionTitle(title, Modifier.padding(bottom = 6.dp))
        content()
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String, monospace: Boolean = false) {
    val colors = LocalClintColors.current
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, color = colors.secondaryText, fontSize = 12.sp)
        Text(
            value,
            color = colors.onSurface,
            fontSize = 14.sp,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun DetailsAction(
    icon: ImageVector,
    label: String,
    destructive: Boolean = false,
    enabled: Boolean = true,
    busy: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalClintColors.current
    val textColor = when {
        !enabled -> colors.secondaryText
        destructive -> colors.colorError
        else -> colors.onSurface
    }
    val iconColor = when {
        !enabled -> colors.secondaryText
        destructive -> colors.colorError
        else -> colors.iconTint
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled && !busy, onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
        Text(label, color = textColor, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(start = 20.dp))
        if (busy) {
            CircularProgressIndicator(Modifier.size(20.dp), color = colors.primary, strokeWidth = 2.dp)
        }
    }
}
