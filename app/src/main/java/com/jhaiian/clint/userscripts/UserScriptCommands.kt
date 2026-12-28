package com.jhaiian.clint.userscripts

import android.webkit.WebView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.webkit.JavaScriptReplyProxy
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.ui.ClintDialogStatusBarEffect
import com.jhaiian.clint.ui.rememberClintSheetState
import com.jhaiian.clint.ui.theme.LocalClintColors
import java.util.WeakHashMap

class UserScriptCommand(val id: String, val caption: String, val scriptName: String)

object UserScriptCommands {
    private class PageCommands(val documentId: String, var ping: JavaScriptReplyProxy) {
        val commands = LinkedHashMap<String, UserScriptCommand>()
        var pendingRun: String? = null
    }

    private val pages = WeakHashMap<WebView, PageCommands>()

    @Synchronized
    internal fun begin(webView: WebView, documentId: String, ping: JavaScriptReplyProxy) {
        val page = pages[webView]
        if (page?.documentId == documentId) page.ping = ping else pages[webView] = PageCommands(documentId, ping)
    }

    @Synchronized
    internal fun register(webView: WebView, documentId: String, command: UserScriptCommand) {
        pages[webView]?.takeIf { it.documentId == documentId }?.commands?.put(command.id, command)
    }

    @Synchronized
    internal fun unregister(webView: WebView, documentId: String, id: String) {
        pages[webView]?.takeIf { it.documentId == documentId }?.commands?.remove(id)
    }

    @Synchronized
    fun of(webView: WebView?): List<UserScriptCommand> =
        webView?.let { pages[it] }?.commands?.values?.toList().orEmpty()

    fun run(webView: WebView, id: String) {
        val ping = synchronized(this) {
            pages[webView]?.takeIf { id in it.commands }?.also { it.pendingRun = id }?.ping
        }
        ping?.postMessage("m:")
    }

    @Synchronized
    internal fun take(webView: WebView, documentId: String): String? {
        val page = pages[webView]?.takeIf { it.documentId == documentId } ?: return null
        return page.pendingRun.also { page.pendingRun = null }
    }
}

internal fun MainActivity.openUserScriptCommands() {
    val commands = UserScriptCommands.of(tabManager.activeTab?.webView)
    if (commands.isNotEmpty()) uiState.userScriptCommands = commands
}

internal fun MainActivity.runUserScriptCommand(command: UserScriptCommand) {
    uiState.userScriptCommands = null
    tabManager.activeTab?.webView?.let { UserScriptCommands.run(it, command.id) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScriptCommandsSheet(
    commands: List<UserScriptCommand>,
    onRun: (UserScriptCommand) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalClintColors.current
    val groups = commands.groupBy { it.scriptName }
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.8f
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberClintSheetState(),
        containerColor = colors.popupBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
    ) {
        ClintDialogStatusBarEffect()
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Text(
                stringResource(R.string.menu_user_script_commands),
                color = colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).semantics { heading() }
            )
            groups.forEach { (scriptName, scriptCommands) ->
                UserScriptSectionTitle(
                    scriptName,
                    Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp)
                )
                scriptCommands.forEach { command ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { onRun(command) }
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                        Text(
                            command.caption,
                            color = colors.onSurface,
                            fontSize = 15.sp,
                            modifier = Modifier.weight(1f).padding(start = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
