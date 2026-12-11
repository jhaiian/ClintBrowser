package com.jhaiian.clint.userscripts

import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.jhaiian.clint.R
import com.jhaiian.clint.base.ClintActivity
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ConfirmDialogHost
import com.jhaiian.clint.ui.theme.ClintComposeTheme
import kotlinx.coroutines.launch

class UserScriptEditorActivity : ClintActivity() {

    private lateinit var store: UserScriptStore
    private lateinit var uiState: UserScriptEditorUiState
    private var confirmDialog by mutableStateOf<ConfirmDialogConfig?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        store = UserScriptStore(this)

        val scriptId = intent.getLongExtra(EXTRA_SCRIPT_ID, -1L)
        val initialCode = intent.getStringExtra(EXTRA_INITIAL_CODE)
        val existing = if (scriptId >= 0) store.get(scriptId) else null

        uiState = UserScriptEditorUiState()
        uiState.scriptId = existing?.id ?: -1L
        uiState.code = existing?.code ?: initialCode ?: defaultUserScriptTemplate()
        uiState.initialCode = uiState.code

        onBackPressedDispatcher.addCallback(this) {
            handleBackNavigation()
        }

        setContent {
            ClintComposeTheme {
                Box {
                    UserScriptEditorScreen(
                        state = uiState,
                        onBack = { handleBackNavigation() },
                        onSave = { saveScript() },
                        onDeleteClick = { showDeleteConfirm() }
                    )
                    ConfirmDialogHost(confirmDialog) { confirmDialog = null }
                }
            }
        }
    }

    private fun handleBackNavigation() {
        if (uiState.isSaving) return
        if (!uiState.isDirty) {
            finish()
            return
        }
        confirmDialog = ConfirmDialogConfig(
            title = getString(R.string.user_scripts_editor_unsaved_dialog_title),
            message = getString(R.string.user_scripts_editor_unsaved_dialog_message),
            neutralLabel = getString(R.string.action_cancel),
            negativeLabel = getString(R.string.user_scripts_editor_unsaved_dialog_discard),
            onNegative = { finish() },
            positiveLabel = getString(R.string.action_save),
            onPositive = { saveScript() }
        )
    }

    private fun saveScript() {
        if (uiState.isSaving) return
        val code = uiState.code
        if (code.isBlank()) return
        uiState.isSaving = true
        lifecycleScope.launch {
            if (uiState.isNew) {
                uiState.scriptId = store.install(code)
            } else {
                store.save(uiState.scriptId, code)
            }
            uiState.isSaving = false
            finish()
        }
    }

    private fun showDeleteConfirm() {
        if (uiState.isNew) return
        confirmDialog = ConfirmDialogConfig(
            title = getString(R.string.user_scripts_delete_confirm_title),
            message = getString(R.string.user_scripts_delete_one_confirm_message),
            negativeLabel = getString(R.string.action_cancel),
            positiveLabel = getString(R.string.history_delete_selected),
            onPositive = {
                store.remove(setOf(uiState.scriptId))
                finish()
            }
        )
    }

    companion object {
        const val EXTRA_SCRIPT_ID = "extra_script_id"
        const val EXTRA_INITIAL_CODE = "extra_initial_code"
    }
}
