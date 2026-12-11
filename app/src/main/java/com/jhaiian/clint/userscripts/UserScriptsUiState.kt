package com.jhaiian.clint.userscripts

import com.jhaiian.clint.ui.listscreen.SelectionState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jhaiian.clint.ui.status.UpdateProgressUi
import com.jhaiian.clint.ui.status.UpdateRunState
import com.jhaiian.clint.ui.status.UpdateResultUi
import com.jhaiian.clint.ui.listscreen.ConfirmDialogConfig
import com.jhaiian.clint.ui.listscreen.ListSortKey
import com.jhaiian.clint.ui.listscreen.ListSortOrder

sealed class AddUserScriptLinkFetchStatus {
    object Idle : AddUserScriptLinkFetchStatus()
    data class Fetching(val bytesRead: Long, val totalBytes: Long) : AddUserScriptLinkFetchStatus()
    data class Fetched(val code: String, val metadataName: String) : AddUserScriptLinkFetchStatus()
    data class Error(val message: String) : AddUserScriptLinkFetchStatus()
}

class UserScriptsUiState : SelectionState<Long>(), UpdateRunState {
    var scripts by mutableStateOf(emptyList<UserScript>())
    var isEnabled by mutableStateOf(true)
    var bannerText by mutableStateOf<String?>(null)

    var isSearchMode by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var sortKey by mutableStateOf(ListSortKey.TITLE)
    var sortOrder by mutableStateOf(ListSortOrder.ASCENDING)

    var isFabMenuOpen by mutableStateOf(false)
    var sortMenuOpen by mutableStateOf(false)
    var scriptActionsMenuOpen by mutableStateOf(false)
    var selectionOptionsMenuOpen by mutableStateOf(false)

    override var isUpdateRunning by mutableStateOf(false)
    var updatingIds by mutableStateOf<Set<Long>>(emptySet())

    var confirmDialog by mutableStateOf<ConfirmDialogConfig?>(null)
    override var updateProgress by mutableStateOf<UpdateProgressUi?>(null)
    var updateResult by mutableStateOf<UpdateResultUi?>(null)

    var addFromLinkDialogOpen by mutableStateOf(false)
    var addLinkFetchStatus by mutableStateOf<AddUserScriptLinkFetchStatus>(AddUserScriptLinkFetchStatus.Idle)
}

data class UserScriptListItem(val script: UserScript, val metadata: UserScriptMetadata)

fun buildListItems(scripts: List<UserScript>): List<UserScriptListItem> =
    scripts.map { UserScriptListItem(it, UserScriptMetadataParser.parse(it.code, "Untitled Script")) }

fun matchPatternCount(metadata: UserScriptMetadata): Int = metadata.matches.size + metadata.includes.size
