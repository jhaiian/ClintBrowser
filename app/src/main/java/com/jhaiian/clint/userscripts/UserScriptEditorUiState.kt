package com.jhaiian.clint.userscripts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jhaiian.clint.util.BoolPref
import com.jhaiian.clint.util.IntPref

object UserScriptEditorPrefs {
    val WORD_WRAP = BoolPref("user_scripts_editor_word_wrap", false)
    val TEXT_SIZE = IntPref("user_scripts_editor_text_size", 14)
}

class UserScriptEditorUiState(
    val initialCode: String,
    savedCode: String,
    val readOnly: Boolean,
    val reviewActionLabel: String?,
    wordWrap: Boolean,
    textSizeSp: Float
) {
    val controller = UserScriptEditorController(savedCode)
    var scriptId by mutableLongStateOf(-1L)
    var isSaving by mutableStateOf(false)
    var findVisible by mutableStateOf(false)
    var findFocusRequest by mutableIntStateOf(0)
    var infoVisible by mutableStateOf(false)
    var wordWrap by mutableStateOf(wordWrap)
    var textSizeSp by mutableFloatStateOf(textSizeSp)

    val isNew: Boolean get() = scriptId < 0
}

fun defaultUserScriptTemplate(): String = """
// ==UserScript==
// @name         New Script
// @namespace    https://clintbrowser/
// @version      1.0
// @description
// @author
// @match        *://*/*
// @grant        none
// @run-at       document-idle
// ==/UserScript==

(function() {
    'use strict';

})();
""".trimIndent()
