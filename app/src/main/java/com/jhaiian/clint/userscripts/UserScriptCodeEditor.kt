package com.jhaiian.clint.userscripts

import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.theme.LocalClintColors
import io.github.rosemoe.sora.event.ContentChangeEvent
import io.github.rosemoe.sora.event.EditorFocusChangeEvent
import io.github.rosemoe.sora.event.PublishSearchResultEvent
import io.github.rosemoe.sora.event.SelectionChangeEvent
import io.github.rosemoe.sora.event.TextSizeChangeEvent
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.EditorSearcher
import io.github.rosemoe.sora.widget.SelectionMovement
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion
import io.github.rosemoe.sora.widget.getComponent
import io.github.rosemoe.sora.widget.subscribeAlways
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.regex.PatternSyntaxException

const val USER_SCRIPT_EDITOR_MIN_TEXT_SP = 10f
const val USER_SCRIPT_EDITOR_MAX_TEXT_SP = 24f

class UserScriptFindOptions(
    val matchCase: Boolean = false,
    val wholeWord: Boolean = false,
    val regex: Boolean = false
)

@Stable
class UserScriptEditorController(private var savedText: String) {
    private var editor: CodeEditor? = null

    var line by mutableIntStateOf(1)
        private set
    var column by mutableIntStateOf(1)
        private set
    var selectedLength by mutableIntStateOf(0)
        private set
    var lineCount by mutableIntStateOf(1)
        private set
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set
    var isDirty by mutableStateOf(false)
        private set
    var isFocused by mutableStateOf(false)
        private set
    var contentVersion by mutableIntStateOf(0)
        private set
    var matchCount by mutableIntStateOf(0)
        private set
    var matchIndex by mutableIntStateOf(-1)
        private set
    var hasInvalidPattern by mutableStateOf(false)
        private set

    val text: String get() = editor?.text?.toString() ?: savedText

    internal fun attach(view: CodeEditor) {
        editor = view
        refreshState()
    }

    internal fun detach() {
        editor = null
    }

    fun markSaved(text: String) {
        savedText = text
        isDirty = false
    }

    fun undo() {
        editor?.undo()
    }

    fun redo() {
        editor?.redo()
    }

    fun insertSymbol(symbol: String) {
        editor?.commitText(symbol)
    }

    fun indent() {
        editor?.indentOrCommitTab()
    }

    fun moveCursor(forward: Boolean) {
        editor?.moveSelection(if (forward) SelectionMovement.RIGHT else SelectionMovement.LEFT)
    }

    fun jumpToLine(lineIndex: Int) {
        val view = editor ?: return
        val target = lineIndex.coerceIn(0, (view.lineCount - 1).coerceAtLeast(0))
        view.setSelection(target, 0, true)
        view.requestFocus()
    }

    fun search(query: String, options: UserScriptFindOptions) {
        val searcher = editor?.searcher ?: return
        hasInvalidPattern = false
        if (query.isEmpty()) {
            searcher.stopSearch()
            return
        }
        val type = when {
            options.regex -> EditorSearcher.SearchOptions.TYPE_REGULAR_EXPRESSION
            options.wholeWord -> EditorSearcher.SearchOptions.TYPE_WHOLE_WORD
            else -> EditorSearcher.SearchOptions.TYPE_NORMAL
        }
        try {
            searcher.search(query, EditorSearcher.SearchOptions(type, !options.matchCase))
        } catch (_: PatternSyntaxException) {
            hasInvalidPattern = true
            searcher.stopSearch()
        }
    }

    fun stopSearch() {
        val searcher = editor?.searcher ?: return
        if (searcher.hasQuery()) searcher.stopSearch()
        hasInvalidPattern = false
    }

    fun nextMatch() {
        val searcher = editor?.searcher ?: return
        if (searcher.hasQuery() && matchCount > 0) searcher.gotoNext()
    }

    fun previousMatch() {
        val searcher = editor?.searcher ?: return
        if (searcher.hasQuery() && matchCount > 0) searcher.gotoPrevious()
    }

    fun replaceCurrent(replacement: String) {
        val view = editor ?: return
        val searcher = view.searcher
        if (!searcher.hasQuery() || matchCount == 0 || !view.isEditable) return
        if (!searcher.isMatchedPositionSelected) searcher.gotoNext()
        if (searcher.isMatchedPositionSelected) searcher.replaceCurrentMatch(replacement)
    }

    fun replaceAll(replacement: String) {
        val view = editor ?: return
        val searcher = view.searcher
        if (!searcher.hasQuery() || matchCount == 0 || !view.isEditable) return
        searcher.replaceAll(replacement)
    }

    internal fun onContentChanged() {
        refreshState()
        contentVersion++
    }

    internal fun onSelectionChanged() {
        refreshCursor()
        refreshMatchIndex()
    }

    internal fun onSearchPublished() {
        val searcher = editor?.searcher ?: return
        matchCount = if (searcher.hasQuery()) searcher.matchedPositionCount else 0
        refreshMatchIndex()
    }

    internal fun onFocusChanged(focused: Boolean) {
        isFocused = focused
    }

    private fun refreshState() {
        val view = editor ?: return
        lineCount = view.lineCount
        canUndo = view.canUndo()
        canRedo = view.canRedo()
        val content = view.text
        isDirty = content.length != savedText.length || !content.contentEquals(savedText)
        refreshCursor()
    }

    private fun refreshCursor() {
        val cursor = editor?.cursor ?: return
        line = cursor.leftLine + 1
        column = cursor.leftColumn + 1
        selectedLength = if (cursor.isSelected) cursor.right - cursor.left else 0
    }

    private fun refreshMatchIndex() {
        val searcher = editor?.searcher ?: return
        matchIndex = if (searcher.hasQuery() && matchCount > 0) searcher.currentMatchedPositionIndex else -1
    }
}

@Composable
fun UserScriptCodeEditor(
    controller: UserScriptEditorController,
    initialCode: String,
    readOnly: Boolean,
    wordWrap: Boolean,
    textSizeSp: Float,
    onTextSizeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val latestOnTextSizeChange by rememberUpdatedState(onTextSizeChange)
    val colorScheme = remember(colors) { UserScriptSyntax.createColorScheme(colors) }
    val completionLabels = UserScriptCompletionLabels(
        keyword = stringResource(R.string.user_scripts_editor_completion_keyword),
        gmApi = stringResource(R.string.user_scripts_editor_completion_gm_api),
        webApi = stringResource(R.string.user_scripts_editor_completion_web_api),
        snippet = stringResource(R.string.user_scripts_editor_completion_snippet),
        identifier = stringResource(R.string.user_scripts_editor_completion_identifier)
    )
    var editorView by remember { mutableStateOf<CodeEditor?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            CodeEditor(viewContext).apply {
                typefaceText = Typeface.MONOSPACE
                typefaceLineNumber = Typeface.MONOSPACE
                setTabWidth(4)
                setHighlightCurrentLine(true)
                setScaleTextSizes(
                    with(density) { USER_SCRIPT_EDITOR_MIN_TEXT_SP.sp.toPx() },
                    with(density) { USER_SCRIPT_EDITOR_MAX_TEXT_SP.sp.toPx() }
                )
                setTextSizePx(with(density) { textSizeSp.sp.toPx() })
                getComponent<EditorAutoCompletion>().apply {
                    setAdapter(UserScriptSyntax.completionAdapter(completionLabels))
                    setHighlightMatchedLabel(true)
                }
                this.colorScheme = colorScheme
                setText(initialCode)
                subscribeAlways<ContentChangeEvent> { controller.onContentChanged() }
                subscribeAlways<SelectionChangeEvent> { controller.onSelectionChanged() }
                subscribeAlways<PublishSearchResultEvent> { controller.onSearchPublished() }
                subscribeAlways<EditorFocusChangeEvent> { controller.onFocusChanged(it.isGainFocus) }
                subscribeAlways<TextSizeChangeEvent> { event ->
                    latestOnTextSizeChange(with(density) { event.newTextSize.toSp().value })
                }
                controller.attach(this)
                editorView = this
            }
        },
        update = { view ->
            if (view.colorScheme !== colorScheme) view.colorScheme = colorScheme
            if (view.isWordwrap != wordWrap) view.setWordwrap(wordWrap)
            if (view.isEditable == readOnly) view.setEditable(!readOnly)
        },
        onRelease = { view ->
            controller.detach()
            view.release()
        }
    )

    LaunchedEffect(editorView) {
        val view = editorView ?: return@LaunchedEffect
        withContext(Dispatchers.Default) { UserScriptSyntax.loadGrammars(context) }
        UserScriptSyntax.createLanguage()?.let(view::setEditorLanguage)
    }
}
