package com.jhaiian.clint.quiver

import android.icu.text.CompactDecimalFormat
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.quiver.engine.BlockedRequestCounter
import com.jhaiian.clint.ui.AdaptiveWidthContainer
import com.jhaiian.clint.ui.ClintSwitch
import com.jhaiian.clint.ui.glass.GlassCard
import com.jhaiian.clint.ui.glass.GlassPage
import com.jhaiian.clint.ui.glass.GlassSurface
import com.jhaiian.clint.ui.glass.GlassTopBar
import com.jhaiian.clint.ui.glass.GlassTopBarScaffold
import com.jhaiian.clint.ui.glass.glassCard
import com.jhaiian.clint.ui.glass.glassSelection
import com.jhaiian.clint.ui.glass.insideGlass
import com.jhaiian.clint.ui.listscreen.ClintSearchField
import com.jhaiian.clint.ui.listscreen.ListFastScroller
import com.jhaiian.clint.ui.listscreen.ListSortKey
import com.jhaiian.clint.ui.listscreen.ListSortOrder
import com.jhaiian.clint.ui.listscreen.SelectionOptionsMenu
import com.jhaiian.clint.ui.listscreen.SortMenu
import com.jhaiian.clint.ui.rememberClintFavicon
import com.jhaiian.clint.ui.status.FilterListItemOptionsMenu
import com.jhaiian.clint.ui.theme.LocalClintColors
import com.jhaiian.clint.util.formatFileSize
import java.text.NumberFormat
import java.util.Date

private val GroupOuterRadius = 20.dp
private val GroupInnerRadius = 6.dp

@Composable
fun QuiverGuardScreen(
    state: QuiverGuardUiState,
    maxContentWidth: Dp?,
    onExit: () -> Unit,
    onMasterToggle: (Boolean) -> Unit,
    onAutoUpdateToggle: (Boolean) -> Unit,
    onManualFilterClick: () -> Unit,
    onItemClick: (FilterList) -> Unit,
    onAddFromFileClick: () -> Unit,
    onAddFromLinkClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFabPrimaryClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onFilterListActionsClick: () -> Unit,
    onItemCheckUpdate: (FilterList) -> Unit,
    onItemForceUpdate: (FilterList) -> Unit,
    onItemRemove: (FilterList) -> Unit,
    onItemCopyName: (FilterList) -> Unit,
    onItemCopyLink: (FilterList) -> Unit,
    onItemShareLink: (FilterList) -> Unit,
    onSelectionCheckUpdate: () -> Unit,
    onSelectionForceUpdate: () -> Unit,
    onSelectionRemove: () -> Unit,
    onSelectionCopyName: () -> Unit,
    onSelectionCopyLink: () -> Unit,
    onSelectionShareLink: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit,
    onRecompile: () -> Unit
) {
    val colors = LocalClintColors.current
    val displayed = remember(state.filterLists, state.searchQuery, state.sortKey, state.sortOrder) {
        filterAndSortFilterLists(state.filterLists, state.searchQuery, state.sortKey, state.sortOrder)
    }
    val activeLists = remember(state.filterLists) { state.filterLists.filter { it.isEnabled && it.isDownloaded } }
    val manualRules = if (state.manualFilterSummary.isEnabled) state.manualFilterSummary.ruleCount.toLong() else 0L
    val ruleTotal = activeLists.sumOf { it.ruleCount } + manualRules
    val blockedCount by BlockedRequestCounter.globalCount.collectAsState()
    val listState = rememberLazyListState()
    val atTop by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    val dirty = state.isConfigurationDirty()
    val locked = state.isCompileRunning || state.isUpdateRunning
    val fastScrollerInteractive = !state.isSearchMode && state.sortKey == ListSortKey.TITLE
    val showDeleteFab = state.isInSelectionMode && state.selectedKeys.isNotEmpty()
    val showPrimaryFab = !state.isInSelectionMode
    val bannerText = state.bannerText
    val headerItemCount = if (bannerText != null) 4 else 3

    fun handleBack() {
        when {
            state.isFabMenuOpen -> state.isFabMenuOpen = false
            state.isSearchMode -> { state.isSearchMode = false; state.searchQuery = "" }
            state.isInSelectionMode -> state.exitSelectionMode()
            else -> onExit()
        }
    }

    GlassPage {
        GlassTopBarScaffold(
            topBar = {
                QuiverGuardToolbar(
                    state = state,
                    onBack = ::handleBack,
                    onSelectAll = { state.selectAll(displayed.map { it.id }) },
                    onInvertSelection = { state.invertSelection(displayed.map { it.id }) },
                    onRefreshClick = onRefreshClick,
                    onFilterListActionsClick = onFilterListActionsClick,
                    onSelectionCheckUpdate = onSelectionCheckUpdate,
                    onSelectionForceUpdate = onSelectionForceUpdate,
                    onSelectionRemove = onSelectionRemove,
                    onSelectionCopyName = onSelectionCopyName,
                    onSelectionCopyLink = onSelectionCopyLink,
                    onSelectionShareLink = onSelectionShareLink,
                    onCheckUpdateActive = onCheckUpdateActive,
                    onCheckUpdateAll = onCheckUpdateAll,
                    onForceUpdateActive = onForceUpdateActive,
                    onForceUpdateAll = onForceUpdateAll,
                    onRecompile = onRecompile
                )
                HorizontalDivider(color = colors.divider, thickness = 1.dp)
            }
        ) { topInset ->
            Box(Modifier.fillMaxSize()) {
                AdaptiveWidthContainer(maxContentWidth) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp + topInset, bottom = 104.dp)
                    ) {
                        if (bannerText != null) {
                            item(key = "banner") { QuiverGuardBanner(bannerText) }
                        }
                        item(key = "hero") {
                            QuiverGuardHero(
                                masterEnabled = state.masterEnabled,
                                activeListCount = activeLists.size,
                                ruleTotal = ruleTotal,
                                blockedCount = blockedCount,
                                onToggle = onMasterToggle
                            )
                        }
                        item(key = "tools") {
                            QuiverGuardToolTiles(
                                autoUpdateEnabled = state.autoUpdateEnabled,
                                manualFilterSummary = state.manualFilterSummary,
                                masterEnabled = state.masterEnabled,
                                interactionLocked = locked,
                                onAutoUpdateToggle = onAutoUpdateToggle,
                                onManualFilterClick = onManualFilterClick
                            )
                        }
                        item(key = "lists_header") {
                            FilterListsHeader(
                                activeCount = activeLists.size,
                                totalCount = state.filterLists.size,
                                masterEnabled = state.masterEnabled
                            )
                        }
                        if (displayed.isEmpty() && state.searchQuery.isNotBlank()) {
                            item(key = "search_empty") { FilterListSearchEmpty(state.searchQuery.trim()) }
                        }
                        itemsIndexed(displayed, key = { _, filterList -> filterList.id }) { index, filterList ->
                            FilterListRow(
                                filterList = filterList,
                                shape = groupedShape(index, displayed.size),
                                isSelected = filterList.id in state.selectedKeys,
                                isDownloading = filterList.id in state.downloadingIds,
                                masterEnabled = state.masterEnabled,
                                interactionLocked = locked,
                                isInSelectionMode = state.isInSelectionMode,
                                onClick = {
                                    if (state.isInSelectionMode) state.toggleSelection(filterList.id) else onItemClick(filterList)
                                },
                                onLongClick = { state.enterSelectionWith(filterList.id) },
                                onCheckUpdate = { onItemCheckUpdate(filterList) },
                                onForceUpdate = { onItemForceUpdate(filterList) },
                                onRemove = { onItemRemove(filterList) },
                                onCopyName = { onItemCopyName(filterList) },
                                onCopyLink = { onItemCopyLink(filterList) },
                                onShareLink = { onItemShareLink(filterList) }
                            )
                        }
                    }
                    ListFastScroller(
                        listState = listState,
                        itemCount = displayed.size,
                        isInteractive = fastScrollerInteractive,
                        sectionLetterAt = { index -> sectionLetterForFilterList(displayed[index], state.sortKey) },
                        modifier = Modifier.fillMaxSize().padding(top = topInset),
                        headerItemCount = headerItemCount
                    )
                }

                QuiverGuardFab(
                    isOpen = state.isFabMenuOpen,
                    dirty = dirty,
                    expanded = dirty || state.isFabMenuOpen || atTop,
                    enabled = state.masterEnabled && !locked,
                    showDeleteFab = showDeleteFab,
                    showPrimaryFab = showPrimaryFab,
                    onScrimClick = { state.isFabMenuOpen = false },
                    onToggleMenu = { state.isFabMenuOpen = !state.isFabMenuOpen },
                    onPrimaryClick = onFabPrimaryClick,
                    onDeleteClick = onDeleteClick,
                    onFileClick = { state.isFabMenuOpen = false; onAddFromFileClick() },
                    onLinkClick = { state.isFabMenuOpen = false; onAddFromLinkClick() }
                )
            }
        }
    }
}

private fun groupedShape(index: Int, count: Int): Shape {
    val top = if (index == 0) GroupOuterRadius else GroupInnerRadius
    val bottom = if (index == count - 1) GroupOuterRadius else GroupInnerRadius
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
private fun QuiverGuardBanner(message: String) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.colorErrorContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.colorError, modifier = Modifier.size(20.dp))
        Text(message, color = colors.colorOnErrorContainer, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun QuiverGuardHero(
    masterEnabled: Boolean,
    activeListCount: Int,
    ruleTotal: Long,
    blockedCount: Long,
    onToggle: (Boolean) -> Unit
) {
    val colors = LocalClintColors.current
    val locale = LocalConfiguration.current.locales[0]
    val compactFormat = remember(locale) { CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT) }
    val containerColor by animateColorAsState(
        if (masterEnabled) lerp(colors.cardBackground, colors.primary, 0.16f) else colors.cardBackground,
        label = "quiverHeroContainer"
    )
    val badgeColor by animateColorAsState(
        if (masterEnabled) colors.primary else colors.surfaceVariant,
        label = "quiverHeroBadge"
    )
    val statsAlpha by animateFloatAsState(if (masterEnabled) 1f else 0.5f, label = "quiverHeroStats")

    GlassCard(
        surface = GlassSurface.SETTINGS_CARDS,
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .toggleable(value = masterEnabled, role = Role.Switch, onValueChange = onToggle),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(badgeColor), contentAlignment = Alignment.Center) {
                    Icon(
                        if (masterEnabled) Icons.Filled.GppGood else Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = if (masterEnabled) colors.onPrimary else colors.iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(
                        stringResource(if (masterEnabled) R.string.quiver_guard_hero_on else R.string.quiver_guard_hero_off),
                        color = colors.onSurface, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(if (masterEnabled) R.string.quiver_guard_hero_on_summary else R.string.quiver_guard_hero_off_summary),
                        color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                ClintSwitch(checked = masterEnabled)
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).height(IntrinsicSize.Min).alpha(statsAlpha),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroStat(
                    value = compactFormat.format(activeListCount.toLong()),
                    label = stringResource(R.string.quiver_guard_stat_lists),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                HeroStat(
                    value = compactFormat.format(ruleTotal),
                    label = stringResource(R.string.quiver_guard_stat_rules),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                HeroStat(
                    value = compactFormat.format(blockedCount),
                    label = stringResource(R.string.quiver_guard_stat_blocked),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier) {
    val colors = LocalClintColors.current
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(insideGlass(colors.background.copy(alpha = 0.55f)))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            value,
            color = colors.onSurface, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            label,
            color = colors.secondaryText, fontSize = 12.sp, lineHeight = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun QuiverGuardToolTiles(
    autoUpdateEnabled: Boolean,
    manualFilterSummary: ManualFilterSummary,
    masterEnabled: Boolean,
    interactionLocked: Boolean,
    onAutoUpdateToggle: (Boolean) -> Unit,
    onManualFilterClick: () -> Unit
) {
    val colors = LocalClintColors.current
    val ruleCount = NumberFormat.getNumberInstance().format(manualFilterSummary.ruleCount)
    val manualStatus = when {
        manualFilterSummary.ruleCount == 0 -> stringResource(R.string.quiver_guard_manual_filter_status_empty)
        manualFilterSummary.isEnabled -> stringResource(R.string.quiver_guard_manual_filter_status_enabled, ruleCount)
        else -> stringResource(R.string.quiver_guard_manual_filter_status_disabled, ruleCount)
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(IntrinsicSize.Min)
            .alpha(if (masterEnabled) 1f else 0.38f),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolTile(
            icon = Icons.Filled.Update,
            title = stringResource(R.string.quiver_guard_auto_update_short),
            summary = stringResource(
                if (autoUpdateEnabled) R.string.quiver_guard_auto_update_on_summary else R.string.quiver_guard_auto_update_off_summary
            ),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            interaction = Modifier.toggleable(
                value = autoUpdateEnabled,
                enabled = masterEnabled,
                role = Role.Switch,
                onValueChange = onAutoUpdateToggle
            ),
            trailing = { ClintSwitch(checked = autoUpdateEnabled) }
        )
        ToolTile(
            icon = Icons.Filled.Tune,
            title = stringResource(R.string.quiver_guard_manual_filter_title),
            summary = manualStatus,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            interaction = Modifier.clickable(enabled = masterEnabled && !interactionLocked, onClick = onManualFilterClick),
            trailing = {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null, tint = colors.iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        )
    }
}

@Composable
private fun ToolTile(
    icon: ImageVector,
    title: String,
    summary: String,
    modifier: Modifier,
    interaction: Modifier,
    trailing: @Composable () -> Unit
) {
    val colors = LocalClintColors.current
    Column(
        modifier
            .glassCard(GlassSurface.SETTINGS_CARDS, RoundedCornerShape(24.dp), colors.cardBackground)
            .then(interaction)
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(colors.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            trailing()
        }
        Text(
            title,
            color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            summary,
            color = colors.secondaryText, fontSize = 12.sp, lineHeight = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun FilterListsHeader(activeCount: Int, totalCount: Int, masterEnabled: Boolean) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 24.dp, bottom = 10.dp)
            .alpha(if (masterEnabled) 1f else 0.38f)
    ) {
        Text(
            stringResource(R.string.quiver_guard_lists_heading),
            color = colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).alignByBaseline()
        )
        Text(
            stringResource(R.string.quiver_guard_lists_active_count, activeCount, totalCount),
            color = colors.secondaryText, fontSize = 12.sp,
            maxLines = 1,
            modifier = Modifier.padding(start = 12.dp).alignByBaseline()
        )
    }
}

@Composable
private fun FilterListSearchEmpty(query: String) {
    val colors = LocalClintColors.current
    Text(
        stringResource(R.string.quiver_guard_search_empty, query),
        color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp,
        modifier = Modifier
            .fillMaxWidth()
            .glassCard(GlassSurface.SETTINGS_CARDS, RoundedCornerShape(GroupOuterRadius), colors.cardBackground)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    )
}

@Composable
private fun FilterListRow(
    filterList: FilterList,
    shape: Shape,
    isSelected: Boolean,
    isDownloading: Boolean,
    masterEnabled: Boolean,
    interactionLocked: Boolean,
    isInSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCheckUpdate: () -> Unit,
    onForceUpdate: () -> Unit,
    onRemove: () -> Unit,
    onCopyName: () -> Unit,
    onCopyLink: () -> Unit,
    onShareLink: () -> Unit
) {
    var optionsMenuOpen by remember { mutableStateOf(false) }
    val colors = LocalClintColors.current
    val containerColor = if (isSelected) lerp(colors.cardBackground, colors.primary, 0.22f) else colors.cardBackground
    val rowAlpha = when {
        !masterEnabled -> 0.38f
        isDownloading -> 0.6f
        else -> 1f
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
            .alpha(rowAlpha)
            .glassCard(GlassSurface.SETTINGS_CARDS, shape, containerColor)
            .glassSelection(GlassSurface.SETTINGS_CARDS, isSelected)
            .combinedClickable(enabled = masterEnabled && !interactionLocked, onClick = onClick, onLongClick = onLongClick)
            .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterListIcon(filterList = filterList, isSelected = isSelected)
        Column(Modifier.weight(1f).padding(start = 14.dp, end = 8.dp)) {
            Text(
                filterList.name,
                color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            FilterListStatus(filterList = filterList, isDownloading = isDownloading, modifier = Modifier.padding(top = 6.dp))
        }
        if (!isInSelectionMode) {
            ClintSwitch(checked = filterList.isEnabled)
        }
        Box {
            IconButton(onClick = { optionsMenuOpen = true }, enabled = masterEnabled && !interactionLocked) {
                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = colors.iconTint)
            }
            FilterListItemOptionsMenu(
                expanded = optionsMenuOpen,
                isLocal = filterList.isLocal,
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
private fun FilterListIcon(filterList: FilterList, isSelected: Boolean) {
    val colors = LocalClintColors.current
    val favicon = rememberClintFavicon(filterList.downloadUrl)
    val background by animateColorAsState(if (isSelected) colors.primary else colors.surfaceVariant, label = "quiverListIcon")
    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(background), contentAlignment = Alignment.Center) {
        when {
            isSelected -> Icon(Icons.Filled.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(22.dp))
            favicon != null -> Image(bitmap = favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(24.dp))
            filterList.isLocal -> Icon(Icons.Filled.Description, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(22.dp))
            else -> Icon(Icons.Filled.Security, contentDescription = null, tint = colors.iconTint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun FilterListStatus(filterList: FilterList, isDownloading: Boolean, modifier: Modifier) {
    val colors = LocalClintColors.current
    val context = LocalContext.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        when {
            isDownloading -> {
                CircularProgressIndicator(color = colors.primary, strokeWidth = 1.5.dp, modifier = Modifier.size(12.dp))
                Text(
                    stringResource(R.string.filter_list_status_downloading),
                    color = colors.secondaryText, fontSize = 12.sp, maxLines = 1,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
            filterList.isDownloaded -> {
                Text(
                    pluralStringResource(
                        R.plurals.quiver_guard_rule_count,
                        filterList.ruleCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                        NumberFormat.getNumberInstance().format(filterList.ruleCount)
                    ),
                    color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.primary.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    stringResource(
                        R.string.quiver_guard_list_meta,
                        formatFileSize(filterList.fileSizeBytes),
                        DateFormat.getMediumDateFormat(context).format(Date(filterList.downloadedAt))
                    ),
                    color = colors.secondaryText, fontSize = 12.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            else -> {
                Icon(Icons.Outlined.CloudDownload, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                Text(
                    stringResource(R.string.quiver_guard_list_tap_to_download),
                    color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun QuiverGuardToolbar(
    state: QuiverGuardUiState,
    onBack: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onRefreshClick: () -> Unit,
    onFilterListActionsClick: () -> Unit,
    onSelectionCheckUpdate: () -> Unit,
    onSelectionForceUpdate: () -> Unit,
    onSelectionRemove: () -> Unit,
    onSelectionCopyName: () -> Unit,
    onSelectionCopyLink: () -> Unit,
    onSelectionShareLink: () -> Unit,
    onCheckUpdateActive: () -> Unit,
    onCheckUpdateAll: () -> Unit,
    onForceUpdateActive: () -> Unit,
    onForceUpdateAll: () -> Unit,
    onRecompile: () -> Unit
) {
    val colors = LocalClintColors.current
    val showToolbarIcons = !state.isInSelectionMode && !state.isSearchMode
    var selectionItemOptionsMenuOpen by remember { mutableStateOf(false) }

    GlassTopBar(colors.surface, elevation = 4.dp) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    if (state.isInSelectionMode) Icons.Filled.Close else Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null, tint = colors.onSurface
                )
            }

            if (state.isSearchMode) {
                ClintSearchField(
                    query = state.searchQuery,
                    onQueryChange = { state.searchQuery = it },
                    hint = stringResource(R.string.filter_list_search_hint),
                    onClose = { state.isSearchMode = false; state.searchQuery = "" }
                )
            } else {
                Text(
                    text = if (state.isInSelectionMode) stringResource(R.string.history_selected_count, state.selectedKeys.size) else stringResource(R.string.quiver_guard),
                    color = colors.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
            }

            if (showToolbarIcons) {
                IconButton(onClick = { state.isSearchMode = true }) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = colors.iconTint)
                }
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Filled.Update, contentDescription = null, tint = colors.iconTint)
                }
                Box {
                    IconButton(onClick = { state.sortMenuOpen = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = colors.iconTint)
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
                    IconButton(onClick = onFilterListActionsClick) {
                        Icon(Icons.Filled.MoreVert, contentDescription = null, tint = colors.iconTint)
                    }
                    FilterListActionsMenu(
                        expanded = state.filterListActionsMenuOpen,
                        onDismiss = { state.filterListActionsMenuOpen = false },
                        onCheckUpdateActive = onCheckUpdateActive,
                        onCheckUpdateAll = onCheckUpdateAll,
                        onForceUpdateActive = onForceUpdateActive,
                        onForceUpdateAll = onForceUpdateAll,
                        onRecompile = onRecompile
                    )
                }
            }
            if (state.isInSelectionMode) {
                Box {
                    IconButton(onClick = { state.selectionOptionsMenuOpen = true }) {
                        Icon(Icons.Filled.Checklist, contentDescription = null, tint = colors.iconTint)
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
                            Icon(Icons.Filled.MoreVert, contentDescription = null, tint = colors.iconTint)
                        }
                        FilterListItemOptionsMenu(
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
private fun BoxScope.QuiverGuardFab(
    isOpen: Boolean,
    dirty: Boolean,
    expanded: Boolean,
    enabled: Boolean,
    showDeleteFab: Boolean,
    showPrimaryFab: Boolean,
    onScrimClick: () -> Unit,
    onToggleMenu: () -> Unit,
    onPrimaryClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFileClick: () -> Unit,
    onLinkClick: () -> Unit
) {
    val colors = LocalClintColors.current
    val rotation by animateFloatAsState(if (isOpen) 45f else 0f, label = "fabMenuRotation")

    if (isOpen) {
        Box(Modifier.fillMaxSize().background(colors.background.copy(alpha = 0.6f)).clickable(onClick = onScrimClick))
    }

    if (showDeleteFab) {
        FloatingActionButton(
            onClick = onDeleteClick,
            containerColor = colors.buttonBackground, contentColor = colors.buttonIconTint,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(bottom = 24.dp, end = 20.dp)
        ) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
        }
    }

    if (showPrimaryFab) {
        AnimatedVisibility(
            visible = isOpen,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(bottom = 96.dp, end = 20.dp),
            enter = fadeIn(), exit = fadeOut()
        ) {
            Column(horizontalAlignment = Alignment.End) {
                FabMenuPill(text = stringResource(R.string.filter_list_add_menu_from_file), icon = Icons.Filled.Description, onClick = onFileClick)
                Spacer(Modifier.height(10.dp))
                FabMenuPill(text = stringResource(R.string.filter_list_add_menu_from_link), icon = Icons.Filled.Link, onClick = onLinkClick)
            }
        }

        ExtendedFloatingActionButton(
            onClick = { if (dirty) onPrimaryClick() else onToggleMenu() },
            expanded = expanded,
            containerColor = colors.buttonBackground, contentColor = colors.buttonIconTint,
            icon = {
                Icon(
                    if (dirty) Icons.Filled.Save else Icons.Filled.Add,
                    contentDescription = null,
                    modifier = if (dirty) Modifier else Modifier.rotate(rotation)
                )
            },
            text = {
                Text(
                    stringResource(if (dirty) R.string.quiver_guard_fab_apply else R.string.quiver_guard_fab_add),
                    fontWeight = FontWeight.Medium
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd).navigationBarsPadding().padding(bottom = 24.dp, end = 20.dp)
                .alpha(if (!enabled) 0.38f else 1f)
        )
    }
}

@Composable
private fun FabMenuPill(text: String, icon: ImageVector, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.buttonBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = colors.buttonTextColor, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(end = 10.dp))
        Icon(icon, contentDescription = null, tint = colors.buttonIconTint, modifier = Modifier.size(18.dp))
    }
}
