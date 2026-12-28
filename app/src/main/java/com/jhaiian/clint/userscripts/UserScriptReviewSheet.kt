package com.jhaiian.clint.userscripts

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.ClintDialogButton
import com.jhaiian.clint.ui.ClintDialogStatusBarEffect
import com.jhaiian.clint.ui.ClintTitlelessDialog
import com.jhaiian.clint.ui.rememberClintSheetState
import com.jhaiian.clint.ui.theme.LocalClintColors
import com.jhaiian.clint.util.formatFileSize
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UserScriptReviewSource {
    data class Link(val url: String) : UserScriptReviewSource
    class File(val code: String) : UserScriptReviewSource
}

private sealed interface ReviewPhase {
    data class Loading(val bytesRead: Long, val totalBytes: Long) : ReviewPhase
    data class Failed(val message: String, val canRetry: Boolean) : ReviewPhase
    class Ready(val review: UserScriptReviewData) : ReviewPhase
}

private class UserScriptReviewData(
    val code: String,
    val sourceUrl: String?,
    val metadata: UserScriptMetadata,
    val warnings: List<UserScriptWarning>,
    val installed: UserScript?,
    val installedVersion: String
)

private const val REVIEW_DIALOG_MIN_WIDTH = 600
private const val REVIEW_VISIBLE_PATTERNS = 5

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScriptReviewHost(
    source: UserScriptReviewSource,
    onInstalled: (name: String, updated: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalClintColors.current
    val store = remember { UserScriptStore(context) }
    val scope = rememberCoroutineScope()
    var attempt by remember(source) { mutableIntStateOf(0) }
    var phase by remember(source) { mutableStateOf<ReviewPhase>(ReviewPhase.Loading(0L, 0L)) }
    var installing by remember(source) { mutableStateOf(false) }
    val untitled = stringResource(R.string.user_scripts_untitled)
    val invalidFormat = stringResource(R.string.user_scripts_add_error_invalid_format)

    LaunchedEffect(source, attempt) {
        phase = ReviewPhase.Loading(0L, 0L)
        phase = try {
            val code = when (source) {
                is UserScriptReviewSource.Link -> fetchScript(context, source.url) { phase = it }
                is UserScriptReviewSource.File -> source.code
            }
            if (UserScriptFetcher.isScriptSource(code)) {
                ReviewPhase.Ready(buildReview(store, code, (source as? UserScriptReviewSource.Link)?.url, untitled))
            } else {
                ReviewPhase.Failed(invalidFormat, source is UserScriptReviewSource.Link)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ReviewPhase.Failed(e.message ?: invalidFormat, source is UserScriptReviewSource.Link)
        }
    }

    fun install(review: UserScriptReviewData) {
        if (installing) return
        installing = true
        scope.launch {
            val assets = UserScriptStore.assetsFor(review.code)
            val missingAsset = assets.failed.firstOrNull()
            if (missingAsset != null) {
                installing = false
                phase = ReviewPhase.Failed(context.getString(R.string.user_scripts_require_failed, missingAsset), true)
                return@launch
            }
            val installed = review.installed
            if (installed != null) {
                store.replace(installed.id, review.code, review.sourceUrl ?: installed.sourceUrl, review.sourceUrl != null, assets)
            } else {
                store.install(review.code, review.sourceUrl, assets)
            }
            onInstalled(review.metadata.name, installed != null)
        }
    }

    val viewCodeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val review = (phase as? ReviewPhase.Ready)?.review
        if (result.resultCode == Activity.RESULT_OK && review != null) install(review)
    }
    val currentPhase = phase
    val actionLabel = (currentPhase as? ReviewPhase.Ready)?.review?.let { reviewActionLabel(it) }
    val dismiss = { if (!installing) onDismiss() }

    val body: @Composable ColumnScope.() -> Unit = {
        when (currentPhase) {
            is ReviewPhase.Loading -> ReviewLoading(currentPhase)
            is ReviewPhase.Failed -> ReviewFailed(currentPhase.message)
            is ReviewPhase.Ready -> ReviewDetails(currentPhase.review)
        }
    }
    val footer: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClintDialogButton(
                stringResource(if (currentPhase is ReviewPhase.Ready) R.string.action_cancel else R.string.action_close),
                enabled = !installing,
                onClick = dismiss
            )
            when (currentPhase) {
                is ReviewPhase.Failed -> if (currentPhase.canRetry) {
                    ClintDialogButton(stringResource(R.string.user_scripts_review_retry)) { attempt++ }
                }
                is ReviewPhase.Ready -> {
                    ClintDialogButton(stringResource(R.string.user_scripts_review_view_code), enabled = !installing) {
                        viewCodeLauncher.launch(
                            UserScriptEditorActivity.reviewIntent(context, currentPhase.review.code, actionLabel.orEmpty())
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { install(currentPhase.review) },
                        enabled = !installing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                            disabledContainerColor = colors.primary.copy(alpha = 0.5f),
                            disabledContentColor = colors.onPrimary
                        ),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        if (installing) {
                            CircularProgressIndicator(Modifier.size(16.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(actionLabel.orEmpty(), fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                is ReviewPhase.Loading -> Unit
            }
        }
    }

    if (LocalConfiguration.current.screenWidthDp >= REVIEW_DIALOG_MIN_WIDTH) {
        ClintTitlelessDialog(onDismiss = dismiss, cancelable = !installing, footer = footer) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), content = body)
        }
    } else {
        val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.85f
        ModalBottomSheet(
            onDismissRequest = dismiss,
            sheetState = rememberClintSheetState(confirmValueChange = { it != SheetValue.Hidden || !installing }),
            containerColor = colors.popupBackground,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
        ) {
            ClintDialogStatusBarEffect()
            Column(Modifier.fillMaxWidth().heightIn(max = maxSheetHeight).navigationBarsPadding()) {
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    content = body
                )
                HorizontalDivider(color = colors.divider)
                footer()
            }
        }
    }
}

private suspend fun fetchScript(context: Context, url: String, onProgress: (ReviewPhase.Loading) -> Unit): String {
    var code: String? = null
    UserScriptFetcher.fetch(context, url).collect { progress ->
        when (progress) {
            is UserScriptFetchProgress.Progress -> onProgress(ReviewPhase.Loading(progress.bytesRead, progress.totalBytes))
            is UserScriptFetchProgress.Success -> code = progress.code
        }
    }
    return code.orEmpty()
}

private suspend fun buildReview(store: UserScriptStore, code: String, sourceUrl: String?, fallbackName: String) =
    withContext(Dispatchers.IO) {
        val metadata = UserScriptMetadataParser.parse(code, fallbackName)
        val installed = store.findInstalled(metadata, sourceUrl)
        UserScriptReviewData(
            code = code,
            sourceUrl = sourceUrl,
            metadata = metadata,
            warnings = userScriptWarnings(metadata, code),
            installed = installed,
            installedVersion = installed?.let { UserScriptMetadataParser.parse(it.code, "").version }.orEmpty()
        )
    }

@Composable
private fun reviewActionLabel(review: UserScriptReviewData): String {
    val newVersion = review.metadata.version
    return when {
        review.installed == null -> stringResource(R.string.user_scripts_review_install)
        newVersion.isNotBlank() && review.installedVersion.isNotBlank() &&
            compareUserScriptVersions(newVersion, review.installedVersion) > 0 ->
            stringResource(R.string.user_scripts_review_update, review.installedVersion, newVersion)
        else -> stringResource(R.string.user_scripts_review_reinstall)
    }
}

@Composable
private fun ReviewLoading(phase: ReviewPhase.Loading) {
    val colors = LocalClintColors.current
    Text(
        stringResource(R.string.user_scripts_review_loading),
        color = colors.onSurface,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() }
    )
    if (phase.totalBytes > 0L) {
        LinearProgressIndicator(
            progress = { phase.bytesRead.toFloat() / phase.totalBytes.toFloat() },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            color = colors.primary,
            trackColor = colors.surfaceVariant
        )
    } else {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            color = colors.primary,
            trackColor = colors.surfaceVariant
        )
    }
    if (phase.bytesRead > 0L) {
        Text(
            if (phase.totalBytes > 0L) {
                val percent = ((phase.bytesRead * 100) / phase.totalBytes).toInt()
                stringResource(R.string.shared_download_progress_known, formatFileSize(phase.bytesRead), formatFileSize(phase.totalBytes), percent)
            } else {
                stringResource(R.string.shared_download_progress_unknown, formatFileSize(phase.bytesRead))
            },
            color = colors.secondaryText,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
    Spacer(Modifier.size(16.dp))
}

@Composable
private fun ReviewFailed(message: String) {
    val colors = LocalClintColors.current
    Text(
        stringResource(R.string.user_scripts_review_failed_title),
        color = colors.onSurface,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 8.dp).semantics { heading() }
    )
    Text(
        message,
        color = colors.secondaryText,
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 8.dp, bottom = 16.dp).semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun ReviewDetails(review: UserScriptReviewData) {
    val colors = LocalClintColors.current
    val metadata = review.metadata
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        UserScriptIcon(metadata, review.sourceUrl, 48.dp)
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(
                metadata.name,
                color = colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (metadata.version.isNotBlank()) {
                Text(stringResource(R.string.user_scripts_metadata_version, metadata.version), color = colors.secondaryText, fontSize = 13.sp)
            }
            if (metadata.author.isNotBlank()) {
                Text(
                    stringResource(R.string.user_scripts_metadata_author, metadata.author),
                    color = colors.secondaryText,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                userScriptSourceHost(review.sourceUrl) ?: stringResource(R.string.user_scripts_review_source_file),
                color = colors.secondaryText,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    if (review.installed != null) {
        Text(
            if (review.installedVersion.isNotBlank()) {
                stringResource(R.string.user_scripts_review_installed_version, review.installedVersion)
            } else {
                stringResource(R.string.user_scripts_review_installed)
            },
            color = colors.primary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
    if (metadata.description.isNotBlank()) {
        Text(metadata.description, color = colors.onSurface, fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
    }
    ReviewSection(stringResource(R.string.user_scripts_review_runs_on)) {
        if (runsOnAllSites(metadata)) {
            Text(stringResource(R.string.user_scripts_review_every_site), color = colors.onSurface, fontSize = 14.sp)
        } else {
            UserScriptPatternList(metadata.matches + metadata.includes, REVIEW_VISIBLE_PATTERNS)
        }
    }
    ReviewSection(stringResource(R.string.user_scripts_review_permissions)) {
        UserScriptWarningList(review.warnings)
    }
    if (metadata.requires.isNotEmpty()) {
        ReviewSection(stringResource(R.string.user_scripts_review_requires)) {
            UserScriptPatternList(metadata.requires, REVIEW_VISIBLE_PATTERNS)
        }
    }
    Spacer(Modifier.size(12.dp))
}

@Composable
private fun ReviewSection(title: String, content: @Composable () -> Unit) {
    UserScriptSectionTitle(title, Modifier.padding(top = 20.dp, bottom = 6.dp))
    content()
}
