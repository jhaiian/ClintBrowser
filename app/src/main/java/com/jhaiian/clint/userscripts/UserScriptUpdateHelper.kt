package com.jhaiian.clint.userscripts

import android.widget.Toast

import com.jhaiian.clint.R
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.status.launchUpdateRun
import com.jhaiian.clint.ui.status.UpdateResultUi

internal fun UserScriptsActivity.showUserScriptUpdateConfirmation() {
    if (uiState.isUpdateRunning) return
    val updatableCount = uiState.scripts.count { !it.isLocal }
    if (updatableCount == 0) {
        uiState.confirmDialog = ConfirmDialogConfig(
            title = getString(R.string.filter_list_update_check_title),
            message = getString(R.string.user_scripts_update_no_scripts_message),
            positiveLabel = getString(R.string.action_ok)
        )
        return
    }
    uiState.confirmDialog = ConfirmDialogConfig(
        title = getString(R.string.filter_list_update_check_title),
        message = getString(R.string.user_scripts_update_check_message, updatableCount),
        negativeLabel = getString(R.string.action_cancel),
        positiveLabel = getString(R.string.filter_list_update_check_action),
        onPositive = { startUserScriptUpdateCheck(forceUpdate = false) }
    )
}

internal fun UserScriptsActivity.startUserScriptUpdateCheck(
    forceUpdate: Boolean = false,
    scriptsOverride: List<UserScript>? = null,
    progressTitleOverride: String? = null
) {
    if (uiState.isUpdateRunning) return
    val scripts = scriptsOverride ?: uiState.scripts.filter { !it.isLocal }
    if (scripts.isEmpty()) return

    uiState.updatingIds = scripts.map { it.id }.toSet()
    val updatedResults = mutableListOf<UserScriptUpdateItemResult.Updated>()
    val failedResults = mutableListOf<UserScriptUpdateItemResult.Failed>()
    val modifiedResults = mutableListOf<UserScriptUpdateItemResult.LocallyModified>()
    activeUpdateJob = launchUpdateRun(
        scope = activityScope,
        state = uiState,
        title = progressTitleOverride ?: getString(
            if (forceUpdate) R.string.user_scripts_force_update_progress_title else R.string.filter_list_update_progress_title
        ),
        forceUpdate = forceUpdate,
        totalCount = scripts.size,
        events = UserScriptUpdateChecker.checkAndUpdateAll(applicationContext, scripts, forceUpdate),
        nameOf = { UserScriptMetadataParser.parse(it.code, "Untitled Script").name },
        onResult = { result ->
            when (result) {
                is UserScriptUpdateItemResult.Updated -> {
                    store.applyUpdate(result)
                    updatedResults.add(result)
                }
                is UserScriptUpdateItemResult.Failed -> failedResults.add(result)
                is UserScriptUpdateItemResult.LocallyModified -> modifiedResults.add(result)
                is UserScriptUpdateItemResult.UpToDate -> result.checked?.let { store.markChecked(result.script.id, it) }
            }
        },
        onComplete = { onUserScriptUpdateCheckComplete(updatedResults, failedResults, modifiedResults) },
        onFinish = { uiState.updatingIds = emptySet() }
    )
}

private fun UserScriptsActivity.onUserScriptUpdateCheckComplete(
    updatedResults: List<UserScriptUpdateItemResult.Updated>,
    failedResults: List<UserScriptUpdateItemResult.Failed>,
    modifiedResults: List<UserScriptUpdateItemResult.LocallyModified>
) {
    reload()

    if (failedResults.isEmpty() && modifiedResults.isEmpty()) {
        val message = if (updatedResults.isEmpty()) {
            getString(R.string.user_scripts_update_all_up_to_date)
        } else {
            getString(R.string.user_scripts_update_success, updatedResults.size)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        return
    }

    val failedNames = scriptNameList(failedResults.map { it.script })
    val summary = when {
        failedResults.isEmpty() -> updatedResults.takeIf { it.isNotEmpty() }?.let { getString(R.string.user_scripts_update_success, it.size) }
        updatedResults.isEmpty() -> getString(R.string.user_scripts_update_all_failed, failedResults.size, failedNames)
        else -> getString(R.string.user_scripts_update_partial_result, updatedResults.size, failedResults.size, failedNames)
    }
    val modifiedNote = modifiedResults.takeIf { it.isNotEmpty() }?.let {
        resources.getQuantityString(R.plurals.user_scripts_update_skipped_modified, it.size, it.size, scriptNameList(it.map { result -> result.script }))
    }
    uiState.updateResult = UpdateResultUi(
        title = getString(R.string.filter_list_update_result_title),
        message = listOfNotNull(summary, modifiedNote).joinToString("\n\n")
    )
}

private fun scriptNameList(scripts: List<UserScript>): String =
    scripts.joinToString(separator = "\n") { "• ${UserScriptMetadataParser.parse(it.code, "Untitled Script").name}" }

internal fun UserScriptsActivity.getActiveUserScripts(): List<UserScript> =
    uiState.scripts.filter { it.enabled }

internal fun UserScriptsActivity.showActiveUserScriptUpdateConfirmation(forceUpdate: Boolean) {
    if (uiState.isUpdateRunning) {
        Toast.makeText(this, getString(R.string.filter_list_operation_in_progress), Toast.LENGTH_SHORT).show()
        return
    }
    val activeScripts = getActiveUserScripts().filter { !it.isLocal }
    if (activeScripts.isEmpty()) {
        uiState.confirmDialog = ConfirmDialogConfig(
            title = if (forceUpdate) getString(R.string.user_scripts_force_update_active_confirm_title) else getString(R.string.filter_list_update_check_title),
            message = getString(R.string.user_scripts_no_active_selected),
            positiveLabel = getString(R.string.action_ok)
        )
        return
    }
    val (title, message, action) = if (forceUpdate) {
        Triple(
            getString(R.string.user_scripts_force_update_active_confirm_title),
            getString(R.string.user_scripts_force_update_active_confirm_message, activeScripts.size),
            getString(R.string.filter_list_force_update_action)
        )
    } else {
        Triple(
            getString(R.string.filter_list_update_check_title),
            getString(R.string.user_scripts_check_update_active_message, activeScripts.size),
            getString(R.string.filter_list_update_check_action)
        )
    }
    uiState.confirmDialog = ConfirmDialogConfig(
        title = title, message = message,
        negativeLabel = getString(R.string.action_cancel),
        positiveLabel = action,
        onPositive = { startUserScriptUpdateCheck(forceUpdate = forceUpdate, scriptsOverride = activeScripts) }
    )
}

internal fun UserScriptsActivity.showForceUpdateAllUserScriptsConfirmation() {
    if (uiState.isUpdateRunning) {
        Toast.makeText(this, getString(R.string.filter_list_operation_in_progress), Toast.LENGTH_SHORT).show()
        return
    }
    val updatableCount = uiState.scripts.count { !it.isLocal }
    if (updatableCount == 0) {
        uiState.confirmDialog = ConfirmDialogConfig(
            title = getString(R.string.user_scripts_force_update_all_confirm_title),
            message = getString(R.string.user_scripts_force_update_no_scripts_message),
            positiveLabel = getString(R.string.action_ok)
        )
        return
    }
    uiState.confirmDialog = ConfirmDialogConfig(
        title = getString(R.string.user_scripts_force_update_all_confirm_title),
        message = getString(R.string.user_scripts_force_update_all_confirm_message, updatableCount),
        negativeLabel = getString(R.string.action_cancel),
        positiveLabel = getString(R.string.filter_list_force_update_action),
        onPositive = { startUserScriptUpdateCheck(forceUpdate = true) }
    )
}
