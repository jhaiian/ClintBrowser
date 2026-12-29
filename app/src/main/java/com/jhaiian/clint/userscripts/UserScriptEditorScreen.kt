package com.jhaiian.clint.userscripts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.WrapText
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.ClintBottomSheet
import com.jhaiian.clint.ui.ClintCompactTextField
import com.jhaiian.clint.ui.ClintDropdownMenu
import com.jhaiian.clint.ui.ClintSnackbarHost
import com.jhaiian.clint.ui.glass.GlassBarShape
import com.jhaiian.clint.ui.glass.GlassPage
import com.jhaiian.clint.ui.glass.GlassPanel
import com.jhaiian.clint.ui.glass.GlassSurface
import com.jhaiian.clint.ui.glass.GlassTopBar
import com.jhaiian.clint.ui.glass.GlassTopBarGroup
import com.jhaiian.clint.ui.glass.LocalInsideGlass
import com.jhaiian.clint.ui.listscreen.ListMenuItem
import com.jhaiian.clint.ui.rememberClintSheetState
import com.jhaiian.clint.ui.theme.LocalClintColors
import kotlinx.coroutines.delay

private val EDITOR_SYMBOLS = listOf(
    "{", "}", "(", ")", "[", "]", ";", "=", "\"", "'", "`", ".", ",", ":", "<", ">", "/", "!", "&", "|", "+", "-"
)

private val INFO_DETAIL_KEYS = listOf(
    "name" to R.string.user_scripts_editor_info_name_label,
    "namespace" to R.string.user_scripts_editor_info_namespace_label,
    "version" to R.string.user_scripts_editor_info_version_label,
    "author" to R.string.user_scripts_editor_info_author_label,
    "description" to R.string.user_scripts_editor_info_description_label,
    "run-at" to R.string.user_scripts_editor_info_runat_label
)

private val INFO_LIST_KEYS = listOf(
    setOf("match") to R.string.user_scripts_editor_info_matches,
    setOf("include") to R.string.user_scripts_editor_info_includes,
    setOf("exclude", "exclude-match") to R.string.user_scripts_editor_info_excludes,
    setOf("grant") to R.string.user_scripts_editor_info_grants,
    setOf("connect") to R.string.user_scripts_editor_info_connects,
    setOf("require") to R.string.user_scripts_editor_info_requires,
    setOf("resource") to R.string.user_scripts_editor_info_resources
)

private val SIDE_PANEL_MIN_WIDTH = 840.dp
private const val COMPACT_TOP_BAR_WIDTH = 480

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserScriptEditorScreen(
    state: UserScriptEditorUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onInstall: () -> Unit,
    onDelete: () -> Unit,
    onWordWrapChange: (Boolean) -> Unit
) {
    val colors = LocalClintColors.current
    val controller = state.controller
    val fallbackName = stringResource(
        when {
            state.readOnly -> R.string.user_scripts_editor_view_title
            state.isNew -> R.string.user_scripts_editor_new_title
            else -> R.string.user_scripts_editor_edit_title
        }
    )
    var code by remember { mutableStateOf(state.initialCode) }
    LaunchedEffect(controller.contentVersion) {
        if (controller.contentVersion == 0) return@LaunchedEffect
        delay(300)
        code = controller.text
    }
    val title = remember(code, fallbackName) { UserScriptMetadataParser.parse(code, fallbackName).name }
    val headerEntries = remember(code) { userScriptHeaderEntries(code) }
    val compactTopBar = LocalConfiguration.current.screenWidthDp < COMPACT_TOP_BAR_WIDTH
    val showKeyRow = WindowInsets.isImeVisible && controller.isFocused && !state.readOnly

    GlassPage {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            GlassTopBarGroup(colors.surface) {
                EditorTopBar(
                    state = state,
                    title = title,
                    compact = compactTopBar,
                    onBack = onBack,
                    onSave = onSave,
                    onInstall = onInstall,
                    onDelete = onDelete,
                    onWordWrapChange = onWordWrapChange
                )
                if (state.findVisible) {
                    EditorFindBar(
                        controller = controller,
                        readOnly = state.readOnly,
                        focusRequest = state.findFocusRequest,
                        onClose = { state.findVisible = false }
                    )
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val sidePanel = maxWidth >= SIDE_PANEL_MIN_WIDTH
                Row(Modifier.fillMaxSize()) {
                    UserScriptCodeEditor(
                        controller = controller,
                        initialCode = state.initialCode,
                        readOnly = state.readOnly,
                        wordWrap = state.wordWrap,
                        textSizeSp = state.textSizeSp,
                        onTextSizeChange = { state.textSizeSp = it },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    if (sidePanel && state.infoVisible) {
                        VerticalDivider(color = colors.divider)
                        GlassPanel(
                            surface = GlassSurface.TOP_BARS,
                            shape = GlassBarShape,
                            color = colors.surface,
                            modifier = Modifier.width(320.dp).fillMaxHeight(),
                            castShadow = false,
                            backing = Color.Transparent
                        ) {
                            ScriptInfoContent(
                                entries = headerEntries,
                                onJump = controller::jumpToLine,
                                onClose = { state.infoVisible = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                if (!sidePanel && state.infoVisible) {
                    ScriptInfoSheet(
                        entries = headerEntries,
                        onJump = { line ->
                            state.infoVisible = false
                            controller.jumpToLine(line)
                        },
                        onDismiss = { state.infoVisible = false }
                    )
                }
            }
            GlassTopBarGroup(colors.surface) {
                if (showKeyRow) {
                    EditorKeyRow(controller)
                }
                EditorStatusBar(controller)
            }
        }
        Box(Modifier.fillMaxSize().imePadding()) {
            ClintSnackbarHost(snackbarHostState)
        }
    }
}

@Composable
private fun EditorTopBar(
    state: UserScriptEditorUiState,
    title: String,
    compact: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onInstall: () -> Unit,
    onDelete: () -> Unit,
    onWordWrapChange: (Boolean) -> Unit
) {
    val colors = LocalClintColors.current
    val controller = state.controller
    var overflowExpanded by remember { mutableStateOf(false) }
    val unsavedDesc = stringResource(R.string.user_scripts_editor_unsaved_desc)
    val infoDesc = stringResource(R.string.user_scripts_editor_info_desc)

    GlassTopBar(colors.surface, elevation = 3.dp) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = colors.iconTint)
            }
            Row(Modifier.weight(1f).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    color = colors.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (controller.isDirty && !state.readOnly) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .size(6.dp)
                            .background(colors.primary, CircleShape)
                            .semantics { contentDescription = unsavedDesc }
                    )
                }
            }
            if (!state.readOnly) {
                EditorIconButton(
                    Icons.AutoMirrored.Filled.Undo,
                    stringResource(R.string.user_scripts_editor_undo_desc),
                    enabled = controller.canUndo,
                    onClick = controller::undo
                )
                EditorIconButton(
                    Icons.AutoMirrored.Filled.Redo,
                    stringResource(R.string.user_scripts_editor_redo_desc),
                    enabled = controller.canRedo,
                    onClick = controller::redo
                )
            }
            EditorIconButton(
                Icons.Filled.Search,
                stringResource(R.string.user_scripts_editor_search_desc),
                selected = state.findVisible
            ) {
                state.findVisible = !state.findVisible
                if (state.findVisible) state.findFocusRequest++
            }
            if (!compact) {
                EditorIconButton(Icons.Filled.Info, infoDesc, selected = state.infoVisible) {
                    state.infoVisible = !state.infoVisible
                }
            }
            when {
                state.readOnly -> TextButton(onClick = onInstall) {
                    Text(state.reviewActionLabel.orEmpty(), color = colors.primary, fontWeight = FontWeight.Medium)
                }
                state.isSaving -> Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = colors.primary, strokeWidth = 2.dp)
                }
                else -> IconButton(onClick = onSave) {
                    Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.user_scripts_save_desc), tint = colors.primary)
                }
            }
            Box {
                IconButton(onClick = { overflowExpanded = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.user_scripts_editor_more_desc), tint = colors.iconTint)
                }
                ClintDropdownMenu(expanded = overflowExpanded, onDismissRequest = { overflowExpanded = false }) {
                    if (compact) {
                        ListMenuItem(Icons.Filled.Info, infoDesc, checked = state.infoVisible) {
                            overflowExpanded = false
                            state.infoVisible = !state.infoVisible
                        }
                    }
                    ListMenuItem(
                        Icons.AutoMirrored.Filled.WrapText,
                        stringResource(R.string.user_scripts_editor_word_wrap),
                        checked = state.wordWrap
                    ) {
                        overflowExpanded = false
                        onWordWrapChange(!state.wordWrap)
                    }
                    if (!state.readOnly && !state.isNew) {
                        ListMenuItem(Icons.Filled.Delete, stringResource(R.string.action_delete), checked = false) {
                            overflowExpanded = false
                            onDelete()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorIconButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalClintColors.current
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            icon,
            contentDescription = description,
            tint = when {
                !enabled -> colors.iconTint.copy(alpha = 0.38f)
                selected -> colors.primary
                else -> colors.iconTint
            }
        )
    }
}

@Composable
private fun EditorBar(content: @Composable () -> Unit) {
    Surface(color = if (LocalInsideGlass.current) Color.Transparent else LocalClintColors.current.surface, content = content)
}

@Composable
private fun EditorFindBar(
    controller: UserScriptEditorController,
    readOnly: Boolean,
    focusRequest: Int,
    onClose: () -> Unit
) {
    val colors = LocalClintColors.current
    var query by rememberSaveable { mutableStateOf("") }
    var replacement by rememberSaveable { mutableStateOf("") }
    var matchCase by rememberSaveable { mutableStateOf(false) }
    var wholeWord by rememberSaveable { mutableStateOf(false) }
    var regex by rememberSaveable { mutableStateOf(false) }
    var replaceOpen by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(focusRequest) { focusRequester.requestFocus() }
    LaunchedEffect(query, matchCase, wholeWord, regex) {
        controller.search(query, UserScriptFindOptions(matchCase, wholeWord, regex))
    }
    DisposableEffect(Unit) { onDispose { controller.stopSearch() } }

    val hasMatches = query.isNotEmpty() && controller.matchCount > 0
    EditorBar {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClintCompactTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.user_scripts_editor_find_hint),
                    isError = controller.hasInvalidPattern,
                    modifier = Modifier.weight(1f).padding(start = 4.dp).focusRequester(focusRequester)
                )
                val counter = when {
                    query.isEmpty() -> ""
                    controller.hasInvalidPattern -> stringResource(R.string.user_scripts_editor_find_invalid)
                    controller.matchCount == 0 -> stringResource(R.string.user_scripts_editor_find_no_matches)
                    controller.matchIndex >= 0 -> stringResource(
                        R.string.user_scripts_editor_find_count,
                        controller.matchIndex + 1,
                        controller.matchCount
                    )
                    else -> pluralStringResource(R.plurals.user_scripts_editor_find_results, controller.matchCount, controller.matchCount)
                }
                Text(
                    counter,
                    color = if (controller.hasInvalidPattern) colors.colorError else colors.secondaryText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .widthIn(max = 120.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
                EditorIconButton(
                    Icons.Filled.KeyboardArrowUp,
                    stringResource(R.string.user_scripts_editor_find_prev_desc),
                    enabled = hasMatches,
                    onClick = controller::previousMatch
                )
                EditorIconButton(
                    Icons.Filled.KeyboardArrowDown,
                    stringResource(R.string.user_scripts_editor_find_next_desc),
                    enabled = hasMatches,
                    onClick = controller::nextMatch
                )
                EditorIconButton(Icons.Filled.Close, stringResource(R.string.user_scripts_editor_find_close_desc), onClick = onClose)
            }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FindToggle(stringResource(R.string.user_scripts_editor_find_match_case), matchCase) { matchCase = it }
                FindToggle(stringResource(R.string.user_scripts_editor_find_whole_word), wholeWord, enabled = !regex) { wholeWord = it }
                FindToggle(stringResource(R.string.user_scripts_editor_find_regex), regex) { regex = it }
                if (!readOnly) {
                    FindToggle(stringResource(R.string.user_scripts_editor_replace_action), replaceOpen) { replaceOpen = it }
                }
            }
            if (replaceOpen && !readOnly) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ClintCompactTextField(
                        value = replacement,
                        onValueChange = { replacement = it },
                        placeholder = stringResource(R.string.user_scripts_editor_replace_hint),
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )
                    TextButton(onClick = { controller.replaceCurrent(replacement) }, enabled = hasMatches) {
                        Text(
                            stringResource(R.string.user_scripts_editor_replace_action),
                            color = if (hasMatches) colors.primary else colors.secondaryText,
                            fontSize = 13.sp
                        )
                    }
                    TextButton(onClick = { controller.replaceAll(replacement) }, enabled = hasMatches) {
                        Text(
                            stringResource(R.string.user_scripts_editor_replace_all_action),
                            color = if (hasMatches) colors.primary else colors.secondaryText,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
    HorizontalDivider(color = colors.divider)
}

@Composable
private fun FindToggle(label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalClintColors.current
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 32.dp)
            .clip(shape)
            .background(if (checked && enabled) colors.primary.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, if (checked && enabled) colors.primary else colors.divider, shape)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = when {
                !enabled -> colors.secondaryText.copy(alpha = 0.6f)
                checked -> colors.primary
                else -> colors.onSurface
            },
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun EditorKeyRow(controller: UserScriptEditorController) {
    val colors = LocalClintColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        EditorBar {
            Column {
                HorizontalDivider(color = colors.divider)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorKey(stringResource(R.string.user_scripts_editor_tab_desc), controller::indent) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardTab, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
                    }
                    EditorKey(stringResource(R.string.user_scripts_editor_cursor_left_desc), { controller.moveCursor(false) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
                    }
                    EditorKey(stringResource(R.string.user_scripts_editor_cursor_right_desc), { controller.moveCursor(true) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
                    }
                    EDITOR_SYMBOLS.forEach { symbol ->
                        EditorKey(null, { controller.insertSymbol(symbol) }) {
                            Text(symbol, color = colors.onSurface, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorKey(description: String?, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(width = 40.dp, height = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun EditorStatusBar(controller: UserScriptEditorController) {
    val colors = LocalClintColors.current
    EditorBar {
        Column {
            HorizontalDivider(color = colors.divider)
            Row(
                Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .heightIn(min = 28.dp)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.user_scripts_editor_status_position, controller.line, controller.column),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                if (controller.selectedLength > 0) {
                    Spacer(Modifier.width(16.dp))
                    Text(
                        pluralStringResource(R.plurals.user_scripts_editor_status_selected, controller.selectedLength, controller.selectedLength),
                        color = colors.primary,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.weight(1f).widthIn(min = 16.dp))
                Text(
                    pluralStringResource(R.plurals.user_scripts_editor_status_lines, controller.lineCount, controller.lineCount),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScriptInfoSheet(
    entries: List<UserScriptHeaderEntry>,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.8f
    ClintBottomSheet(onDismiss = onDismiss, sheetState = rememberClintSheetState()) {
        ScriptInfoContent(
            entries = entries,
            onJump = onJump,
            onClose = null,
            modifier = Modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
        )
    }
}

@Composable
private fun ScriptInfoContent(
    entries: List<UserScriptHeaderEntry>,
    onJump: (Int) -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.user_scripts_editor_info_title),
                color = colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            if (onClose != null) {
                EditorIconButton(Icons.Filled.Close, stringResource(R.string.user_scripts_editor_info_close_desc), onClick = onClose)
            } else {
                Spacer(Modifier.height(48.dp))
            }
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            if (entries.isEmpty()) {
                Text(
                    stringResource(R.string.user_scripts_editor_info_empty),
                    color = colors.secondaryText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                return@Column
            }
            INFO_DETAIL_KEYS.forEach { (key, labelRes) ->
                val entry = entries.firstOrNull { it.key == key && it.value.isNotBlank() } ?: return@forEach
                InfoDetailRow(stringResource(labelRes), entry, onJump)
            }
            INFO_LIST_KEYS.forEach { (keys, labelRes) ->
                val items = entries.filter { it.key in keys && it.value.isNotBlank() }
                if (items.isEmpty()) return@forEach
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(top = 8.dp))
                Text(
                    stringResource(labelRes),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp).semantics { heading() }
                )
                items.forEach { item ->
                    InfoValueRow(item, onJump) {
                        Text(item.value, color = colors.onSurface, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoDetailRow(label: String, entry: UserScriptHeaderEntry, onJump: (Int) -> Unit) {
    val colors = LocalClintColors.current
    InfoValueRow(entry, onJump) {
        Row {
            Text(label, color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.width(104.dp))
            Text(entry.value, color = colors.onSurface, fontSize = 13.sp, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun InfoValueRow(entry: UserScriptHeaderEntry, onJump: (Int) -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clickable(
                onClickLabel = stringResource(R.string.user_scripts_editor_info_jump, entry.line + 1),
                role = Role.Button
            ) { onJump(entry.line) }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}
