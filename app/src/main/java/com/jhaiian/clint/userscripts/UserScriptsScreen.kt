package com.jhaiian.clint.userscripts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.settings.common.SettingsRow
import com.jhaiian.clint.ui.AdaptiveWidthContainer
import com.jhaiian.clint.ui.ClintSwitch
import com.jhaiian.clint.ui.glass.GlassPage
import com.jhaiian.clint.ui.glass.GlassSurface
import com.jhaiian.clint.ui.glass.GlassTopBar
import com.jhaiian.clint.ui.glass.GlassTopBarScaffold
import com.jhaiian.clint.ui.glass.glassCard
import com.jhaiian.clint.ui.glass.glassSelection
import com.jhaiian.clint.ui.listscreen.ClintSearchField
import com.jhaiian.clint.ui.listscreen.ListFastScroller
import com.jhaiian.clint.ui.listscreen.ListSortKey
import com.jhaiian.clint.ui.listscreen.ListSortOrder
import com.jhaiian.clint.ui.listscreen.SelectionOptionsMenu
import com.jhaiian.clint.ui.listscreen.SortMenu
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
fun UserScriptsScreen(
    state: UserScriptsUiState,
    maxContentWidth: Dp?,
    onExit: () -> Unit,
    onToggleMasterEnabled: (Boolean) -> Unit,
    onCreateNew: () -> Unit,
    onAddFromLink: () -> Unit,
    onOpenScript: (UserScript) -> Unit,
    onToggleScriptEnabled: (UserScript, Boolean) -> Unit,
    onDeleteSelected: () -> Unit,
    onRefreshClick: () -> Unit,
    onItemCheckUpdate: (UserScript) -> Unit,
    onItemForceUpdate: (UserScript) -> Unit,
    onItemRemove: (UserScript) -> Unit,
    onItemCopyName: (UserScript) -> Unit,
    onItemCopyLink: (UserScript) -> Unit,
    onItemShareLink: (UserScript) -> Unit,
    onSelectionCheckUpdate: () -> Unit,
    onSelectionForceUpdate: () -> Unit,
    onSelectionCopyName: () -> Unit,
    onSelectionCopyLink: () -> Unit,
    onSelectionShareLink: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit
) {
    val colors = LocalClintColors.current
    val untitled = stringResource(R.string.user_scripts_untitled)
    val allItems = remember(state.scripts, untitled) { buildListItems(state.scripts, untitled) }
    val displayed = remember(allItems, state.searchQuery, state.sortKey, state.sortOrder) {
        filterAndSortUserScripts(allItems, state.searchQuery, state.sortKey, state.sortOrder)
    }
    val listState = rememberLazyListState()
    val locked = state.isUpdateRunning

    fun handleBack() {
        when {
            state.isSearchMode -> { state.isSearchMode = false; state.searchQuery = "" }
            state.isInSelectionMode -> state.exitSelectionMode()
            else -> onExit()
        }
    }

    GlassPage {
        GlassTopBarScaffold(
            topBar = {
                UserScriptsToolbar(
                    state = state,
                    onBack = ::handleBack,
                    onSelectAll = { state.selectAll(displayed.map { it.script.id }) },
                    onInvertSelection = { state.invertSelection(displayed.map { it.script.id }) },
                    onRefreshClick = onRefreshClick,
                    onSelectionCheckUpdate = onSelectionCheckUpdate,
                    onSelectionForceUpdate = onSelectionForceUpdate,
                    onSelectionRemove = onDeleteSelected,
                    onSelectionCopyName = onSelectionCopyName,
                    onSelectionCopyLink = onSelectionCopyLink,
                    onSelectionShareLink = onSelectionShareLink,
                    onCheckUpdateActive = onCheckUpdateActive,
                    onCheckUpdateAll = onCheckUpdateAll,
                    onForceUpdateActive = onForceUpdateActive,
                    onForceUpdateAll = onForceUpdateAll
                )
                HorizontalDivider(color = colors.divider, thickness = 1.dp)
            }
        ) { topInset ->
            Box(Modifier.fillMaxSize()) {
                AdaptiveWidthContainer(maxContentWidth) {
                    if (state.scripts.isEmpty()) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = topInset)) {
                            MasterSwitchRow(state.isEnabled, onToggleMasterEnabled)
                            UserScriptsEmptyState(onCreateNew = onCreateNew, onAddFromLink = onAddFromLink)
                        }
                    } else {
                        Column(Modifier.fillMaxSize().padding(top = topInset)) {
                            MasterSwitchRow(state.isEnabled, onToggleMasterEnabled)
                            if (!state.isEnabled) {
                                UserScriptsOffBanner { onToggleMasterEnabled(true) }
                            }
                            Text(
                                stringResource(R.string.user_scripts_section_scripts),
                                color = colors.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
                            )
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                if (displayed.isEmpty()) {
                                    Text(
                                        stringResource(R.string.user_scripts_empty_search, state.searchQuery.trim()),
                                        color = colors.secondaryText,
                                        fontSize = 14.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                                    )
                                } else {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(top = 2.dp, bottom = 100.dp)
                                    ) {
                                        items(displayed, key = { it.script.id }) { item ->
                                            UserScriptRow(
                                                item = item,
                                                isSelected = item.script.id in state.selectedKeys,
                                                isUpdating = item.script.id in state.updatingIds,
                                                interactionLocked = locked,
                                                isInSelectionMode = state.isInSelectionMode,
                                                onClick = {
                                                    if (state.isInSelectionMode) state.toggleSelection(item.script.id) else onOpenScript(item.script)
                                                },
                                                onLongClick = { state.enterSelectionWith(item.script.id) },
                                                onToggleEnabled = { enabled -> onToggleScriptEnabled(item.script, enabled) },
                                                onCheckUpdate = { onItemCheckUpdate(item.script) },
                                                onForceUpdate = { onItemForceUpdate(item.script) },
                                                onRemove = { onItemRemove(item.script) },
                                                onCopyName = { onItemCopyName(item.script) },
                                                onCopyLink = { onItemCopyLink(item.script) },
                                                onShareLink = { onItemShareLink(item.script) }
                                            )
                                        }
                                    }
                                    ListFastScroller(
                                        listState = listState,
                                        itemCount = displayed.size,
                                        isInteractive = !state.isSearchMode && state.sortKey == ListSortKey.TITLE,
                                        sectionLetterAt = { index -> sectionLetterForUserScript(displayed[index], state.sortKey) },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                UserScriptsFab(
                    showDelete = state.isInSelectionMode && state.selectedKeys.isNotEmpty(),
                    showAdd = !state.isInSelectionMode && state.scripts.isNotEmpty(),
                    onDeleteClick = onDeleteSelected,
                    onAddClick = { state.addSheetOpen = true }
                )
            }
        }
    }
}

@Composable
private fun MasterSwitchRow(masterEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    SettingsRow(
        icon = Icons.Filled.Code,
        title = stringResource(R.string.user_scripts_master_switch_title),
        summary = stringResource(R.string.user_scripts_master_switch_summary),
        colors = LocalClintColors.current,
        onClick = { onToggle(!masterEnabled) },
        trailing = { ClintSwitch(checked = masterEnabled) }
    )
}

@Composable
private fun UserScriptsOffBanner(onTurnOn: () -> Unit) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .glassCard(GlassSurface.SETTINGS_CARDS, RoundedCornerShape(14.dp), colors.surfaceVariant)
            .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(stringResource(R.string.user_scripts_off_banner_title), color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(stringResource(R.string.user_scripts_off_banner_message), color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
        }
        TextButton(onClick = onTurnOn) {
            Text(stringResource(R.string.user_scripts_off_banner_action), color = colors.primary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun UserScriptsEmptyState(onCreateNew: () -> Unit, onAddFromLink: () -> Unit) {
    val colors = LocalClintColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Code, contentDescription = null, tint = colors.primary, modifier = Modifier.size(36.dp))
        }
        Text(
            stringResource(R.string.user_scripts_empty),
            color = colors.onSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp)
        )
        Text(
            stringResource(R.string.user_scripts_empty_message),
            color = colors.secondaryText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp).padding(top = 8.dp)
        )
        Column(
            Modifier.padding(top = 24.dp).widthIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCreateNew,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.user_scripts_add_write), modifier = Modifier.padding(start = 8.dp))
            }
            OutlinedButton(
                onClick = onAddFromLink,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Link, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.user_scripts_add_link), color = colors.primary, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun UserScriptsToolbar(
    state: UserScriptsUiState,
    onBack: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onRefreshClick: () -> Unit,
    onSelectionCheckUpdate: () -> Unit,
    onSelectionForceUpdate: () -> Unit,
    onSelectionRemove: () -> Unit,
    onSelectionCopyName: () -> Unit,
    onSelectionCopyLink: () -> Unit,
    onSelectionShareLink: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit
) {
    val colors = LocalClintColors.current
    val showToolbarIcons = !state.isInSelectionMode && !state.isSearchMode
    var selectionItemOptionsMenuOpen by remember { mutableStateOf(false) }

    GlassTopBar(colors.surface, elevation = 4.dp) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    if (state.isInSelectionMode) Icons.Filled.Close else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(if (state.isInSelectionMode) R.string.history_cancel_selection_desc else R.string.back),
                    tint = colors.onSurface
                )
            }

            if (state.isSearchMode) {
                ClintSearchField(
                    query = state.searchQuery,
                    onQueryChange = { state.searchQuery = it },
                    hint = stringResource(R.string.user_scripts_search_hint),
                    onClose = { state.isSearchMode = false; state.searchQuery = "" }
                )
            } else {
                Text(
                    text = if (state.isInSelectionMode) stringResource(R.string.history_selected_count, state.selectedKeys.size) else stringResource(R.string.user_scripts_title),
                    color = colors.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }

            if (showToolbarIcons) {
                if (state.scripts.isNotEmpty()) {
                    IconButton(onClick = { state.isSearchMode = true }) {
                        Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.history_search), tint = colors.iconTint)
                    }
                    IconButton(onClick = onRefreshClick, enabled = !state.isUpdateRunning) {
                        Icon(Icons.Filled.Update, contentDescription = stringResource(R.string.filter_list_menu_check_update), tint = colors.iconTint)
                    }
                    Box {
                        IconButton(onClick = { state.sortMenuOpen = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = stringResource(R.string.history_sort), tint = colors.iconTint)
                        }
                        SortMenu(
                            expanded = state.sortMenuOpen,
                            onDismiss = { state.sortMenuOpen = false },
                            sortKey = state.sortKey, sortOrder = state.sortOrder,
                            onSortByTitle = { state.sortKey = ListSortKey.TITLE; state.sortOrder = ListSortOrder.ASCENDING },
                            onSortByDateAdded = { state.sortKey = ListSortKey.DATE_ADDED; state.sortOrder = ListSortOrder.DESCENDING },
                            onSortAscending = { state.sortOrder = ListSortOrder.ASCENDING },
                            onSortDescending = { state.sortOrder = ListSortOrder.DESCENDING }
                        )
                    }
                    Box {
                        IconButton(onClick = { state.scriptActionsMenuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.history_more_options), tint = colors.iconTint)
                        }
                        UserScriptActionsMenu(
                            expanded = state.scriptActionsMenuOpen,
                            onDismiss = { state.scriptActionsMenuOpen = false },
                            onCheckUpdateActive = onCheckUpdateActive,
                            onCheckUpdateAll = onCheckUpdateAll,
                            onForceUpdateActive = onForceUpdateActive,
                            onForceUpdateAll = onForceUpdateAll
                        )
                    }
                }
            }
            if (state.isInSelectionMode) {
                Box {
                    IconButton(onClick = { state.selectionOptionsMenuOpen = true }) {
                        Icon(Icons.Filled.Checklist, contentDescription = stringResource(R.string.history_more_options), tint = colors.primary)
                    }
                    SelectionOptionsMenu(
                        expanded = state.selectionOptionsMenuOpen,
                        onDismiss = { state.selectionOptionsMenuOpen = false },
                        onSelectAll = onSelectAll, onInvertSelection = onInvertSelection,
                        onDeselectAll = { state.deselectAll() }
                    )
                }
                if (state.selectedKeys.isNotEmpty()) {
                    Box {
                        IconButton(onClick = { selectionItemOptionsMenuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.user_scripts_selection_actions_desc), tint = colors.iconTint)
                        }
                        UserScriptItemOptionsMenu(
                            expanded = selectionItemOptionsMenuOpen,
                            isLocal = false,
                            onDismiss = { selectionItemOptionsMenuOpen = false },
                            onCheckUpdate = onSelectionCheckUpdate,
                            onForceUpdate = onSelectionForceUpdate,
                            onRemove = onSelectionRemove,
                            onCopyName = onSelectionCopyName,
                            onCopyLink = onSelectionCopyLink,
                            onShareLink = onSelectionShareLink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserScriptRow(
    item: UserScriptListItem,
    isSelected: Boolean,
    isUpdating: Boolean,
    interactionLocked: Boolean,
    isInSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onForceUpdate: () -> Unit,
    onRemove: () -> Unit,
    onCopyName: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit
) {
    var optionsMenuOpen by remember { mutableStateOf(false) }
    val colors = LocalClintColors.current
    val script = item.script
    val name = item.metadata.name
    val cardColor = if (isSelected) lerp(colors.cardBackground, colors.primary, 0.22f) else colors.cardBackground
    val source = userScriptSourceHost(script.sourceUrl) ?: stringResource(R.string.user_scripts_source_local)
    val subtitle = when {
        isUpdating -> stringResource(R.string.user_scripts_item_updating)
        item.metadata.version.isNotBlank() -> stringResource(
            R.string.user_scripts_item_subtitle,
            stringResource(R.string.user_scripts_item_version, item.metadata.version),
            source
        )
        else -> source
    }
    val moreDesc = stringResource(R.string.user_scripts_item_more_desc, name)

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .glassCard(GlassSurface.SETTINGS_CARDS, RoundedCornerShape(14.dp), cardColor)
            .glassSelection(GlassSurface.SETTINGS_CARDS, isSelected)
            .combinedClickable(enabled = !interactionLocked, onClick = onClick, onLongClick = onLongClick)
            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserScriptIcon(item.metadata, script.sourceUrl, 40.dp)
        Column(Modifier.weight(1f).padding(start = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    color = if (script.enabled) colors.onSurface else colors.secondaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (!script.enabled) {
                    Text(
                        stringResource(R.string.user_scripts_item_off),
                        color = colors.secondaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .border(1.dp, colors.divider, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                subtitle,
                color = colors.secondaryText,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        if (!isInSelectionMode) {
            if (isUpdating) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = colors.primary, strokeWidth = 2.dp)
                }
            } else {
                Box(
                    Modifier
                        .toggleable(
                            value = script.enabled,
                            enabled = !interactionLocked,
                            role = Role.Switch,
                            onValueChange = onToggleEnabled
                        )
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center
                ) {
                    ClintSwitch(checked = script.enabled)
                }
            }
        }
        Box {
            IconButton(onClick = { optionsMenuOpen = true }, enabled = !interactionLocked) {
                Icon(Icons.Filled.MoreVert, contentDescription = moreDesc, tint = colors.iconTint)
            }
            UserScriptItemOptionsMenu(
                expanded = optionsMenuOpen,
                isLocal = script.isLocal,
                onDismiss = { optionsMenuOpen = false },
                onCheckUpdate = onCheckUpdate,
                onForceUpdate = onForceUpdate,
                onRemove = onRemove,
                onCopyName = onCopyName,
                onCopyLink = onCopyLink,
                onShareLink = onShareLink
            )
        }
    }
}

@Composable
private fun BoxScope.UserScriptsFab(
    showDelete: Boolean,
    showAdd: Boolean,
    onDeleteClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val colors = LocalClintColors.current
    val modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(bottom = 24.dp, end = 20.dp)
    when {
        showDelete -> FloatingActionButton(
            onClick = onDeleteClick,
            containerColor = colors.buttonBackground,
            contentColor = colors.buttonIconTint,
            modifier = modifier
        ) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
        }
        showAdd -> FloatingActionButton(
            onClick = onAddClick,
            containerColor = colors.buttonBackground,
            contentColor = colors.buttonIconTint,
            modifier = modifier
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.user_scripts_add_desc))
        }
    }
}
