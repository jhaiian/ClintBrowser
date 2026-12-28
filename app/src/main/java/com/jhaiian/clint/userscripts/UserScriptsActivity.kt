package com.jhaiian.clint.userscripts

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.jhaiian.clint.R
import com.jhaiian.clint.base.ClintActivity
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ConfirmDialogHost
import com.jhaiian.clint.ui.rememberMaxContentWidth
import com.jhaiian.clint.ui.status.UpdateProgressDialog
import com.jhaiian.clint.ui.status.UpdateResultDialog
import com.jhaiian.clint.ui.theme.ClintComposeTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserScriptsActivity : ClintActivity() {

    internal lateinit var store: UserScriptStore
    internal lateinit var uiState: UserScriptsUiState
    internal val activityScope: CoroutineScope get() = lifecycleScope
    internal var activeUpdateJob: Job? = null

    internal fun reload() {
        uiState.scripts = store.all()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        onBackPressedDispatcher.addCallback(this) {
            when {
                uiState.detailsScriptId != null -> uiState.detailsScriptId = null
                uiState.isSearchMode -> {
                    uiState.isSearchMode = false
                    uiState.searchQuery = ""
                }
                uiState.isInSelectionMode -> uiState.exitSelectionMode()
                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }

        store = UserScriptStore(this)

        uiState = UserScriptsUiState()
        uiState.isEnabled = UserScriptState.isEnabled(this)
        reload()

        setContent {
            ClintComposeTheme {
                val maxContentWidth = rememberMaxContentWidth(this)
                val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri?.let { importScript(it) }
                }
                val detailsScript = uiState.detailsScriptId?.let { id -> uiState.scripts.firstOrNull { it.id == id } }
                LaunchedEffect(uiState.detailsScriptId, detailsScript) {
                    if (uiState.detailsScriptId != null && detailsScript == null) uiState.detailsScriptId = null
                }
                Box {
                    if (detailsScript != null) {
                        UserScriptDetailsScreen(
                            script = detailsScript,
                            masterEnabled = uiState.isEnabled,
                            isUpdating = detailsScript.id in uiState.updatingIds,
                            interactionLocked = uiState.isUpdateRunning,
                            maxContentWidth = maxContentWidth,
                            onBack = { uiState.detailsScriptId = null },
                            onToggleEnabled = { enabled -> setScriptEnabled(detailsScript, enabled) },
                            onEdit = { openEditor(detailsScript) },
                            onCheckUpdate = { confirmCheckUpdateForItem(detailsScript) },
                            onCopyLink = { copyUserScriptSourceLink(detailsScript) },
                            onShareLink = { shareUserScriptSourceLink(detailsScript) },
                            onDelete = { confirmRemoveUserScriptItem(detailsScript) }
                        )
                    } else {
                        UserScriptsScreen(
                            state = uiState,
                            maxContentWidth = maxContentWidth,
                            onExit = { finish() },
                            onToggleMasterEnabled = { enabled ->
                                uiState.isEnabled = enabled
                                UserScriptState.setEnabled(this@UserScriptsActivity, enabled)
                            },
                            onCreateNew = { startActivity(UserScriptEditorActivity.newScriptIntent(this@UserScriptsActivity)) },
                            onAddFromLink = { uiState.addFromLinkDialogOpen = true },
                            onOpenScript = { script -> uiState.detailsScriptId = script.id },
                            onToggleScriptEnabled = { script, enabled -> setScriptEnabled(script, enabled) },
                            onDeleteSelected = {
                                uiState.confirmDialog = ConfirmDialogConfig(
                                    title = getString(R.string.user_scripts_delete_confirm_title),
                                    message = getString(R.string.user_scripts_delete_confirm_message, uiState.selectedKeys.size),
                                    negativeLabel = getString(R.string.action_cancel),
                                    positiveLabel = getString(R.string.action_delete),
                                    onPositive = {
                                        store.remove(uiState.selectedKeys)
                                        uiState.exitSelectionMode()
                                        reload()
                                    }
                                )
                            },
                            onRefreshClick = { showUserScriptUpdateConfirmation() },
                            onItemCheckUpdate = { script -> confirmCheckUpdateForItem(script) },
                            onItemForceUpdate = { script -> confirmForceUpdateForItem(script) },
                            onItemRemove = { script -> confirmRemoveUserScriptItem(script) },
                            onItemCopyName = { script -> copyUserScriptName(script) },
                            onItemCopyLink = { script -> copyUserScriptSourceLink(script) },
                            onItemShareLink = { script -> shareUserScriptSourceLink(script) },
                            onSelectionCheckUpdate = { confirmCheckUpdateForSelection() },
                            onSelectionForceUpdate = { confirmForceUpdateForSelection() },
                            onSelectionCopyName = { copySelectedUserScriptNames() },
                            onSelectionCopyLink = { copySelectedUserScriptSourceLinks() },
                            onSelectionShareLink = { shareSelectedUserScriptSourceLinks() },
                            onCheckUpdateActive = { showActiveUserScriptUpdateConfirmation(forceUpdate = false) },
                            onCheckUpdateAll = { showUserScriptUpdateConfirmation() },
                            onForceUpdateActive = { showActiveUserScriptUpdateConfirmation(forceUpdate = true) },
                            onForceUpdateAll = { showForceUpdateAllUserScriptsConfirmation() }
                        )
                    }

                    ConfirmDialogHost(uiState.confirmDialog) { uiState.confirmDialog = null }
                    UpdateProgressDialog(uiState.updateProgress) { activeUpdateJob?.cancel() }
                    UpdateResultDialog(uiState.updateResult) { uiState.updateResult = null }

                    if (uiState.addSheetOpen) {
                        AddUserScriptSheet(
                            onWrite = {
                                uiState.addSheetOpen = false
                                startActivity(UserScriptEditorActivity.newScriptIntent(this@UserScriptsActivity))
                            },
                            onLink = {
                                uiState.addSheetOpen = false
                                uiState.addFromLinkDialogOpen = true
                            },
                            onImport = {
                                uiState.addSheetOpen = false
                                importLauncher.launch(arrayOf("text/javascript", "application/javascript", "text/plain", "*/*"))
                            },
                            onDismiss = { uiState.addSheetOpen = false }
                        )
                    }
                    if (uiState.addFromLinkDialogOpen) {
                        AddUserScriptFromLinkDialog(
                            onSubmit = { url ->
                                uiState.addFromLinkDialogOpen = false
                                uiState.reviewSource = UserScriptReviewSource.Link(url)
                            },
                            onDismiss = { uiState.addFromLinkDialogOpen = false }
                        )
                    }
                    uiState.reviewSource?.let { source ->
                        UserScriptReviewHost(
                            source = source,
                            onInstalled = { name, updated ->
                                uiState.reviewSource = null
                                reload()
                                Toast.makeText(
                                    this@UserScriptsActivity,
                                    getString(if (updated) R.string.user_scripts_updated_message else R.string.user_scripts_installed_message, name),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onDismiss = { uiState.reviewSource = null }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::store.isInitialized) reload()
    }

    private fun setScriptEnabled(script: UserScript, enabled: Boolean) {
        store.setEnabled(script.id, enabled)
        reload()
    }

    private fun openEditor(script: UserScript) {
        startActivity(UserScriptEditorActivity.editIntent(this, script.id))
    }

    private fun importScript(uri: Uri) {
        lifecycleScope.launch {
            val code = withContext(Dispatchers.IO) {
                runCatching { contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() } }.getOrNull()
            }
            if (code == null) {
                Toast.makeText(this@UserScriptsActivity, getString(R.string.user_scripts_import_failed), Toast.LENGTH_SHORT).show()
                return@launch
            }
            uiState.reviewSource = UserScriptReviewSource.File(code)
        }
    }
}
