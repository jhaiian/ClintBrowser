package com.jhaiian.clint.userscripts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.ClintDialog
import com.jhaiian.clint.ui.ClintDialogActionFooter
import com.jhaiian.clint.ui.ClintDialogStatusBarEffect
import com.jhaiian.clint.ui.ClintOutlinedTextField
import com.jhaiian.clint.ui.rememberClintSheetState
import com.jhaiian.clint.ui.theme.LocalClintColors
import com.jhaiian.clint.util.RemoteTextFetch

@Composable
fun AddUserScriptFromLinkDialog(onSubmit: (url: String) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalClintColors.current
    var url by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    fun submit() {
        val trimmed = url.trim()
        if (RemoteTextFetch.isValidUrl(trimmed)) onSubmit(trimmed) else showError = true
    }

    ClintDialog(
        title = stringResource(R.string.user_scripts_add_link),
        onDismiss = onDismiss,
        footer = {
            ClintDialogActionFooter(
                onCancel = onDismiss,
                positiveLabel = stringResource(R.string.user_scripts_add_link_continue),
                onPositive = ::submit,
                positiveEnabled = url.isNotBlank()
            )
        }
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            ClintOutlinedTextField(
                value = url,
                onValueChange = {
                    url = it
                    showError = false
                },
                label = { Text(stringResource(R.string.user_scripts_add_link_label)) },
                placeholder = { Text(stringResource(R.string.user_scripts_add_link_placeholder)) },
                singleLine = true,
                isError = showError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                supportingText = {
                    Text(
                        stringResource(if (showError) R.string.user_scripts_add_link_error else R.string.user_scripts_add_link_help),
                        color = if (showError) colors.colorError else colors.secondaryText,
                        fontSize = 12.sp
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserScriptSheet(
    onWrite: () -> Unit,
    onLink: () -> Unit,
    onImport: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalClintColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberClintSheetState(),
        containerColor = colors.popupBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
    ) {
        ClintDialogStatusBarEffect()
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 12.dp)) {
            Text(
                stringResource(R.string.user_scripts_add_sheet_title),
                color = colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).semantics { heading() }
            )
            AddOptionRow(
                Icons.Filled.Code,
                stringResource(R.string.user_scripts_add_write),
                stringResource(R.string.user_scripts_add_write_summary),
                onWrite
            )
            AddOptionRow(
                Icons.Filled.Link,
                stringResource(R.string.user_scripts_add_link),
                stringResource(R.string.user_scripts_add_link_summary),
                onLink
            )
            AddOptionRow(
                Icons.Filled.UploadFile,
                stringResource(R.string.user_scripts_add_import),
                stringResource(R.string.user_scripts_add_import_summary),
                onImport
            )
        }
    }
}

@Composable
private fun AddOptionRow(icon: ImageVector, title: String, summary: String, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f).padding(start = 20.dp)) {
            Text(title, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(summary, color = colors.secondaryText, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
