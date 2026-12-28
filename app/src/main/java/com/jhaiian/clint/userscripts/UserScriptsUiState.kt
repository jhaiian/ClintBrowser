package com.jhaiian.clint.userscripts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ListSortKey
import com.jhaiian.clint.ui.listscreen.ListSortOrder
import com.jhaiian.clint.ui.listscreen.SelectionState
import com.jhaiian.clint.ui.status.UpdateProgressUi
import com.jhaiian.clint.ui.status.UpdateResultUi
import com.jhaiian.clint.ui.status.UpdateRunState

class UserScriptsUiState : SelectionState<Long>(), UpdateRunState {
    var scripts by mutableStateOf(emptyList<UserScript>())
    var isEnabled by mutableStateOf(true)

    var isSearchMode by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var sortKey by mutableStateOf(ListSortKey.TITLE)
    var sortOrder by mutableStateOf(ListSortOrder.ASCENDING)

    var sortMenuOpen by mutableStateOf(false)
    var scriptActionsMenuOpen by mutableStateOf(false)
    var selectionOptionsMenuOpen by mutableStateOf(false)

    override var isUpdateRunning by mutableStateOf(false)
    var updatingIds by mutableStateOf<Set<Long>>(emptySet())

    var confirmDialog by mutableStateOf<ConfirmDialogConfig?>(null)
    override var updateProgress by mutableStateOf<UpdateProgressUi?>(null)
    var updateResult by mutableStateOf<UpdateResultUi?>(null)

    var addSheetOpen by mutableStateOf(false)
    var addFromLinkDialogOpen by mutableStateOf(false)
    var reviewSource by mutableStateOf<UserScriptReviewSource?>(null)
    var detailsScriptId by mutableStateOf<Long?>(null)
}

data class UserScriptListItem(val script: UserScript, val metadata: UserScriptMetadata)

fun buildListItems(scripts: List<UserScript>, fallbackName: String): List<UserScriptListItem> =
    scripts.map { UserScriptListItem(it, UserScriptMetadataParser.parse(it.code, fallbackName)) }
