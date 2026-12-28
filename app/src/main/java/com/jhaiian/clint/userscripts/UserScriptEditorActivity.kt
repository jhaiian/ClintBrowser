package com.jhaiian.clint.userscripts

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import com.jhaiian.clint.R
import com.jhaiian.clint.base.ClintActivity
import com.jhaiian.clint.ui.SnackbarHostActivity
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ConfirmDialogHost
import com.jhaiian.clint.ui.showClintSnackbar
import com.jhaiian.clint.ui.theme.ClintComposeTheme
import com.jhaiian.clint.util.get
import com.jhaiian.clint.util.set
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class UserScriptEditorActivity : ClintActivity(), SnackbarHostActivity {

    override val snackbarHostState = SnackbarHostState()

    private lateinit var store: UserScriptStore
    private lateinit var uiState: UserScriptEditorUiState
    private var confirmDialog by mutableStateOf<ConfirmDialogConfig?>(null)
    private var reviewToken: String? = null
    private var stateToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        store = UserScriptStore(this)
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)

        reviewToken = intent.getStringExtra(EXTRA_CODE_TOKEN)
        val reviewCode = UserScriptCodeHolder.get(reviewToken)
        if (reviewToken != null && reviewCode == null) {
            finish()
            return
        }
        stateToken = savedInstanceState?.getString(STATE_CODE_TOKEN)
        val scriptId = savedInstanceState?.getLong(STATE_SCRIPT_ID, -1L) ?: intent.getLongExtra(EXTRA_SCRIPT_ID, -1L)
        val existing = if (reviewCode == null && scriptId >= 0) store.get(scriptId) else null
        val savedCode = reviewCode ?: existing?.code ?: defaultUserScriptTemplate()

        uiState = UserScriptEditorUiState(
            initialCode = UserScriptCodeHolder.get(stateToken) ?: savedCode,
            savedCode = savedCode,
            readOnly = reviewCode != null,
            reviewActionLabel = intent.getStringExtra(EXTRA_REVIEW_ACTION_LABEL),
            wordWrap = prefs[UserScriptEditorPrefs.WORD_WRAP],
            textSizeSp = prefs[UserScriptEditorPrefs.TEXT_SIZE].toFloat()
                .coerceIn(USER_SCRIPT_EDITOR_MIN_TEXT_SP, USER_SCRIPT_EDITOR_MAX_TEXT_SP)
        )
        uiState.scriptId = existing?.id ?: -1L

        onBackPressedDispatcher.addCallback(this) { handleBackPress() }

        setContent {
            ClintComposeTheme {
                Box {
                    UserScriptEditorScreen(
                        state = uiState,
                        snackbarHostState = snackbarHostState,
                        onBack = { leaveEditor() },
                        onSave = { saveScript(finishAfter = false) },
                        onInstall = { confirmInstall() },
                        onDelete = { showDeleteConfirm() },
                        onWordWrapChange = { enabled ->
                            uiState.wordWrap = enabled
                            prefs[UserScriptEditorPrefs.WORD_WRAP] = enabled
                        }
                    )
                    ConfirmDialogHost(confirmDialog) { confirmDialog = null }
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::uiState.isInitialized && event.action == KeyEvent.ACTION_DOWN && event.isCtrlPressed) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_S -> if (!uiState.readOnly) {
                    saveScript(finishAfter = false)
                    return true
                }
                KeyEvent.KEYCODE_F -> {
                    uiState.findVisible = true
                    uiState.findFocusRequest++
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (!::uiState.isInitialized || uiState.readOnly) return
        outState.putLong(STATE_SCRIPT_ID, uiState.scriptId)
        if (uiState.controller.isDirty) {
            stateToken = UserScriptCodeHolder.put(uiState.controller.text, stateToken)
            outState.putString(STATE_CODE_TOKEN, stateToken)
        } else {
            UserScriptCodeHolder.release(stateToken)
            stateToken = null
        }
    }

    override fun onStop() {
        super.onStop()
        if (!::uiState.isInitialized) return
        PreferenceManager.getDefaultSharedPreferences(this)[UserScriptEditorPrefs.TEXT_SIZE] = uiState.textSizeSp.roundToInt()
    }

    override fun onDestroy() {
        if (isFinishing) {
            UserScriptCodeHolder.release(stateToken)
            UserScriptCodeHolder.release(reviewToken)
        }
        super.onDestroy()
    }

    private fun handleBackPress() {
        when {
            uiState.findVisible -> uiState.findVisible = false
            uiState.infoVisible -> uiState.infoVisible = false
            else -> leaveEditor()
        }
    }

    private fun leaveEditor() {
        if (uiState.isSaving) return
        if (uiState.readOnly || !uiState.controller.isDirty) {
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
            onPositive = { saveScript(finishAfter = true) }
        )
    }

    private fun saveScript(finishAfter: Boolean) {
        if (uiState.readOnly || uiState.isSaving) return
        val code = uiState.controller.text
        if (code.isBlank()) {
            showClintSnackbar(getString(R.string.user_scripts_editor_empty_error))
            return
        }
        uiState.isSaving = true
        lifecycleScope.launch {
            val assets = UserScriptStore.assetsFor(code)
            if (uiState.isNew) {
                uiState.scriptId = store.install(code, null, assets)
            } else {
                store.save(uiState.scriptId, code, assets)
            }
            uiState.controller.markSaved(code)
            uiState.isSaving = false
            val missingAsset = assets.failed.firstOrNull()
            val message = missingAsset?.let { getString(R.string.user_scripts_editor_saved_require_failed, it) }
                ?: getString(R.string.user_scripts_editor_saved)
            when {
                !finishAfter -> showClintSnackbar(message)
                missingAsset != null -> {
                    Toast.makeText(this@UserScriptEditorActivity, message, Toast.LENGTH_LONG).show()
                    finish()
                }
                else -> finish()
            }
        }
    }

    private fun confirmInstall() {
        setResult(RESULT_OK)
        finish()
    }

    private fun showDeleteConfirm() {
        if (uiState.isNew) return
        val name = UserScriptMetadataParser.parse(uiState.controller.text, getString(R.string.user_scripts_untitled)).name
        confirmDialog = ConfirmDialogConfig(
            title = getString(R.string.user_scripts_delete_named_title, name),
            message = getString(R.string.user_scripts_delete_one_confirm_message),
            negativeLabel = getString(R.string.action_cancel),
            positiveLabel = getString(R.string.action_delete),
            onPositive = {
                store.remove(setOf(uiState.scriptId))
                finish()
            }
        )
    }

    companion object {
        const val EXTRA_SCRIPT_ID = "extra_script_id"
        private const val EXTRA_CODE_TOKEN = "extra_code_token"
        private const val EXTRA_REVIEW_ACTION_LABEL = "extra_review_action_label"
        private const val STATE_SCRIPT_ID = "state_script_id"
        private const val STATE_CODE_TOKEN = "state_code_token"

        fun editIntent(context: Context, scriptId: Long): Intent =
            Intent(context, UserScriptEditorActivity::class.java).putExtra(EXTRA_SCRIPT_ID, scriptId)

        fun newScriptIntent(context: Context): Intent = Intent(context, UserScriptEditorActivity::class.java)

        fun reviewIntent(context: Context, code: String, actionLabel: String): Intent =
            Intent(context, UserScriptEditorActivity::class.java)
                .putExtra(EXTRA_CODE_TOKEN, UserScriptCodeHolder.put(code))
                .putExtra(EXTRA_REVIEW_ACTION_LABEL, actionLabel)
    }
}
