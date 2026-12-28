package com.jhaiian.clint.userscripts

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.jhaiian.clint.ui.theme.ClintColors
import io.github.rosemoe.sora.lang.completion.CompletionHelper
import io.github.rosemoe.sora.lang.completion.CompletionItem
import io.github.rosemoe.sora.lang.completion.CompletionItemKind
import io.github.rosemoe.sora.lang.completion.CompletionPublisher
import io.github.rosemoe.sora.lang.completion.SimpleSnippetCompletionItem
import io.github.rosemoe.sora.lang.completion.SnippetDescription
import io.github.rosemoe.sora.lang.completion.filterCompletionItems
import io.github.rosemoe.sora.lang.completion.snippet.parser.CodeSnippetParser
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme
import io.github.rosemoe.sora.langs.textmate.TextMateLanguage
import io.github.rosemoe.sora.langs.textmate.registry.FileProviderRegistry
import io.github.rosemoe.sora.langs.textmate.registry.GrammarRegistry
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry
import io.github.rosemoe.sora.langs.textmate.registry.model.ThemeModel
import io.github.rosemoe.sora.langs.textmate.registry.provider.AssetsFileResolver
import io.github.rosemoe.sora.text.CharPosition
import io.github.rosemoe.sora.text.ContentReference
import io.github.rosemoe.sora.widget.component.EditorCompletionAdapter
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme
import org.eclipse.tm4e.core.grammar.IGrammar
import org.eclipse.tm4e.core.registry.IThemeSource
import org.eclipse.tm4e.languageconfiguration.internal.model.LanguageConfiguration
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private const val LANGUAGES_INDEX = "textmate/languages.json"
private const val JAVASCRIPT_SCOPE = "source.js"

private val JS_KEYWORDS = listOf(
    "async", "await", "break", "case", "catch", "class", "const", "continue", "default", "delete",
    "else", "export", "extends", "false", "finally", "for", "function", "if", "import", "in",
    "instanceof", "let", "new", "null", "return", "static", "super", "switch", "this", "throw",
    "true", "try", "typeof", "undefined", "var", "void", "while", "yield"
)

private val GM_API = listOf(
    "GM", "GM_info", "GM_log", "GM_setValue", "GM_getValue", "GM_deleteValue", "GM_listValues",
    "GM_addValueChangeListener", "GM_removeValueChangeListener", "GM_addStyle", "GM_addElement",
    "GM_xmlhttpRequest", "GM_openInTab", "GM_setClipboard", "GM_notification", "GM_download",
    "GM_getResourceText", "GM_getResourceURL", "GM_registerMenuCommand", "GM_unregisterMenuCommand",
    "unsafeWindow"
)

private val WEB_API = listOf(
    "console", "document", "window", "location", "navigator", "localStorage", "sessionStorage",
    "fetch", "setTimeout", "setInterval", "clearTimeout", "clearInterval", "requestAnimationFrame",
    "addEventListener", "removeEventListener", "querySelector", "querySelectorAll",
    "createElement", "getElementById", "MutationObserver", "IntersectionObserver",
    "JSON", "Promise", "Object", "Array", "String", "Number", "Boolean", "Math", "Date", "RegExp",
    "Map", "Set", "URL", "URLSearchParams"
)

private class UserScriptSnippet(val trigger: String, val body: String)

private val SNIPPETS = listOf(
    UserScriptSnippet("fn", "function \${1:name}(\$2) {\n    \$0\n}"),
    UserScriptSnippet("afn", "(\$1) => {\n    \$0\n}"),
    UserScriptSnippet("iife", "(function () {\n    'use strict';\n\n    \$0\n})();"),
    UserScriptSnippet("log", "console.log(\$0);"),
    UserScriptSnippet("qs", "document.querySelector('\$1')\$0"),
    UserScriptSnippet("qsa", "document.querySelectorAll('\$1')\$0"),
    UserScriptSnippet("listen", "\${1:element}.addEventListener('\${2:click}', (event) => {\n    \$0\n});"),
    UserScriptSnippet("try", "try {\n    \$1\n} catch (error) {\n    console.error(error);\n}\$0"),
    UserScriptSnippet("timeout", "setTimeout(() => {\n    \$0\n}, \${1:1000});"),
    UserScriptSnippet("interval", "setInterval(() => {\n    \$0\n}, \${1:1000});"),
    UserScriptSnippet("observe", "new MutationObserver(() => {\n    \$0\n}).observe(document.body, { childList: true, subtree: true });"),
    UserScriptSnippet("gmxhr", "GM_xmlhttpRequest({\n    method: '\${1:GET}',\n    url: '\$2',\n    onload: (response) => {\n        \$0\n    }\n});"),
    UserScriptSnippet("gmset", "GM_setValue('\${1:key}', \${2:value});"),
    UserScriptSnippet("gmget", "GM_getValue('\${1:key}', \${2:null})"),
    UserScriptSnippet("gmstyle", "GM_addStyle(`\n    \$0\n`);"),
    UserScriptSnippet("gmmenu", "GM_registerMenuCommand('\${1:Label}', () => {\n    \$0\n});")
)

class UserScriptCompletionLabels(
    val keyword: String,
    val gmApi: String,
    val webApi: String,
    val snippet: String,
    val identifier: String
)

private class UserScriptSyntaxPalette(
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val gm: Color,
    val regex: Color,
    val type: Color,
    val metadata: Color
)

private fun syntaxPaletteFor(colors: ClintColors): UserScriptSyntaxPalette = if (colors.isLight) {
    UserScriptSyntaxPalette(
        keyword = colors.primary,
        string = Color(0xFF13652A),
        number = Color(0xFF8A4400),
        comment = Color(0xFF4E5862),
        function = Color(0xFF6431B8),
        gm = Color(0xFF005E66),
        regex = Color(0xFF9A1D4C),
        type = Color(0xFF6F4800),
        metadata = Color(0xFF2440C8)
    )
} else {
    UserScriptSyntaxPalette(
        keyword = colors.primary,
        string = Color(0xFF8FD694),
        number = Color(0xFFF2A766),
        comment = Color(0xFFA3ACB5),
        function = Color(0xFFD0A8FF),
        gm = Color(0xFF5ED6DE),
        regex = Color(0xFFFF8FB8),
        type = Color(0xFFE8C46A),
        metadata = Color(0xFF8FA8FF)
    )
}

internal object UserScriptSyntax {

    @Volatile
    private var grammarsLoaded = false

    fun loadGrammars(context: Context) {
        if (grammarsLoaded) return
        synchronized(this) {
            if (grammarsLoaded) return
            FileProviderRegistry.getInstance().addFileProvider(AssetsFileResolver(context.applicationContext.assets))
            GrammarRegistry.getInstance().loadGrammars(LANGUAGES_INDEX)
            grammarsLoaded = true
        }
    }

    fun createColorScheme(colors: ClintColors): EditorColorScheme {
        GrammarRegistry.getInstance()
        val themeRegistry = ThemeRegistry.getInstance()
        val theme = buildTheme(colors)
        val name = "clint_userscript_${theme.toString().hashCode()}"
        theme.put("name", name)
        val model = ThemeModel(IThemeSource.fromString(IThemeSource.ContentType.JSON, theme.toString()), name)
        model.isDark = !colors.isLight
        themeRegistry.loadTheme(model)
        return UserScriptColorScheme(themeRegistry, themeRegistry.currentThemeModel, colors)
    }

    fun createLanguage(): TextMateLanguage? {
        val registry = GrammarRegistry.getInstance()
        val grammar = registry.findGrammar(JAVASCRIPT_SCOPE) ?: return null
        return UserScriptLanguage(grammar, registry.findLanguageConfiguration(JAVASCRIPT_SCOPE))
    }

    fun completionAdapter(labels: UserScriptCompletionLabels): EditorCompletionAdapter =
        UserScriptCompletionAdapter { item -> completionKindLabel(item, labels) }

    private fun completionKindLabel(item: CompletionItem, labels: UserScriptCompletionLabels): String {
        val label = item.label?.toString().orEmpty()
        return when {
            item.kind == CompletionItemKind.Snippet -> labels.snippet
            item.kind == CompletionItemKind.Identifier -> labels.identifier
            label in GM_API -> labels.gmApi
            label in WEB_API -> labels.webApi
            else -> labels.keyword
        }
    }

    private fun buildTheme(colors: ClintColors): JSONObject {
        val palette = syntaxPaletteFor(colors)
        val tokenColors = JSONArray()
            .put(tokenRule(listOf("comment", "punctuation.definition.comment"), palette.comment, "italic"))
            .put(tokenRule(listOf("string", "punctuation.definition.string"), palette.string))
            .put(tokenRule(listOf("string.regexp"), palette.regex))
            .put(tokenRule(listOf("constant.numeric", "constant.language", "constant.character.escape"), palette.number))
            .put(tokenRule(listOf("keyword", "storage.type", "storage.modifier", "variable.language", "punctuation.definition.template-expression"), palette.keyword))
            .put(tokenRule(listOf("keyword.operator", "punctuation.accessor"), colors.onSurface))
            .put(tokenRule(listOf("entity.name.function", "support.function", "meta.function-call entity.name.function"), palette.function))
            .put(tokenRule(listOf("entity.name.type", "entity.name.class", "entity.other.inherited-class", "support.class", "support.type"), palette.type))
            .put(tokenRule(listOf("support.function.gm.userscript"), palette.gm, "bold"))
            .put(tokenRule(listOf("keyword.control.userscript.header", "entity.other.attribute-name.userscript"), palette.metadata, "bold"))
        return JSONObject()
            .put("type", if (colors.isLight) "light" else "dark")
            .put(
                "colors",
                JSONObject()
                    .put("editor.background", hex(colors.background))
                    .put("editor.foreground", hex(colors.onSurface))
            )
            .put("tokenColors", tokenColors)
    }

    private fun tokenRule(scopes: List<String>, color: Color, fontStyle: String? = null): JSONObject {
        val settings = JSONObject().put("foreground", hex(color))
        if (fontStyle != null) settings.put("fontStyle", fontStyle)
        return JSONObject().put("scope", JSONArray(scopes)).put("settings", settings)
    }

    private fun hex(color: Color): String = String.format(Locale.ROOT, "#%06X", color.toArgb() and 0xFFFFFF)
}

private class UserScriptColorScheme(
    themeRegistry: ThemeRegistry,
    themeModel: ThemeModel,
    colors: ClintColors
) : TextMateColorScheme(themeRegistry, themeModel) {

    private var chrome: ClintColors? = colors

    init {
        applyDefault()
    }

    override fun applyDefault() {
        super.applyDefault()
        val colors = chrome ?: return
        val background = colors.background.toArgb()
        val primary = colors.primary
        setColor(WHOLE_BACKGROUND, background)
        setColor(LINE_NUMBER_BACKGROUND, background)
        setColor(LINE_NUMBER_PANEL, colors.popupBackground.toArgb())
        setColor(LINE_NUMBER_PANEL_TEXT, colors.popupText.toArgb())
        setColor(LINE_DIVIDER, colors.divider.toArgb())
        setColor(LINE_NUMBER, colors.secondaryText.copy(alpha = 0.7f).toArgb())
        setColor(LINE_NUMBER_CURRENT, colors.onSurface.toArgb())
        setColor(TEXT_NORMAL, colors.onSurface.toArgb())
        setColor(CURRENT_LINE, colors.surfaceVariant.toArgb())
        setColor(SELECTION_INSERT, primary.toArgb())
        setColor(SELECTION_HANDLE, primary.toArgb())
        setColor(SELECTED_TEXT_BACKGROUND, primary.copy(alpha = 0.3f).toArgb())
        setColor(MATCHED_TEXT_BACKGROUND, primary.copy(alpha = 0.22f).toArgb())
        setColor(MATCHED_TEXT_BORDER, primary.toArgb())
        setColor(HIGHLIGHTED_DELIMITERS_FOREGROUND, primary.toArgb())
        setColor(HIGHLIGHTED_DELIMITERS_BACKGROUND, primary.copy(alpha = 0.16f).toArgb())
        setColor(HIGHLIGHTED_DELIMITERS_UNDERLINE, android.graphics.Color.TRANSPARENT)
        setColor(BLOCK_LINE, colors.divider.toArgb())
        setColor(BLOCK_LINE_CURRENT, colors.secondaryText.copy(alpha = 0.5f).toArgb())
        setColor(SIDE_BLOCK_LINE, colors.secondaryText.copy(alpha = 0.5f).toArgb())
        setColor(NON_PRINTABLE_CHAR, colors.divider.toArgb())
        setColor(SCROLL_BAR_THUMB, colors.secondaryText.copy(alpha = 0.35f).toArgb())
        setColor(SCROLL_BAR_THUMB_PRESSED, primary.toArgb())
        setColor(SCROLL_BAR_TRACK, android.graphics.Color.TRANSPARENT)
        setColor(COMPLETION_WND_BACKGROUND, colors.popupBackground.toArgb())
        setColor(COMPLETION_WND_CORNER, colors.popupStroke.toArgb())
        setColor(COMPLETION_WND_TEXT_PRIMARY, colors.popupText.toArgb())
        setColor(COMPLETION_WND_TEXT_SECONDARY, colors.secondaryText.toArgb())
        setColor(COMPLETION_WND_TEXT_MATCHED, primary.toArgb())
        setColor(COMPLETION_WND_ITEM_CURRENT, primary.copy(alpha = 0.14f).toArgb())
        setColor(TEXT_ACTION_WINDOW_BACKGROUND, colors.popupBackground.toArgb())
        setColor(TEXT_ACTION_WINDOW_ICON_COLOR, colors.iconTint.toArgb())
        setColor(SNIPPET_BACKGROUND_EDITING, primary.copy(alpha = 0.22f).toArgb())
        setColor(SNIPPET_BACKGROUND_RELATED, primary.copy(alpha = 0.12f).toArgb())
        setColor(SNIPPET_BACKGROUND_INACTIVE, colors.surfaceVariant.toArgb())
        setColor(TEXT_HIGHLIGHT_BACKGROUND, primary.copy(alpha = 0.12f).toArgb())
        setColor(TEXT_HIGHLIGHT_STRONG_BACKGROUND, primary.copy(alpha = 0.2f).toArgb())
    }
}

private class UserScriptLanguage(
    grammar: IGrammar,
    configuration: LanguageConfiguration?
) : TextMateLanguage(grammar, configuration, GrammarRegistry.getInstance(), ThemeRegistry.getInstance(), true) {

    init {
        setCompleterKeywords((JS_KEYWORDS + GM_API + WEB_API).toTypedArray())
    }

    override fun requireAutoComplete(
        content: ContentReference,
        position: CharPosition,
        publisher: CompletionPublisher,
        extraArguments: Bundle
    ) {
        super.requireAutoComplete(content, position, publisher, extraArguments)
        val prefix = CompletionHelper.computePrefix(content, position) { Character.isJavaIdentifierPart(it) }
        if (prefix.isEmpty()) return
        val snippets = SNIPPETS
            .filter { it.trigger.startsWith(prefix, ignoreCase = true) }
            .map { snippet ->
                SimpleSnippetCompletionItem(
                    snippet.trigger,
                    SnippetDescription(prefix.length, CodeSnippetParser.parse(snippet.body), true)
                )
            }
        if (snippets.isNotEmpty()) publisher.addItems(filterCompletionItems(content, position, snippets))
    }
}

private class UserScriptCompletionAdapter(
    private val kindLabel: (CompletionItem) -> String
) : EditorCompletionAdapter() {

    override fun getItemHeight(): Int = dp(44f)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?, isCurrentCursorPosition: Boolean): View {
        val row = convertView as? CompletionRow ?: CompletionRow(context)
        val item = getItem(position)
        row.label.text = item.label
        row.label.setTextColor(getThemeColor(EditorColorScheme.COMPLETION_WND_TEXT_PRIMARY))
        row.kind.text = kindLabel(item)
        row.kind.setTextColor(getThemeColor(EditorColorScheme.COMPLETION_WND_TEXT_SECONDARY))
        row.setBackgroundColor(if (isCurrentCursorPosition) getThemeColor(EditorColorScheme.COMPLETION_WND_ITEM_CURRENT) else 0)
        return row
    }

    private fun dp(value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics).toInt()

    private inner class CompletionRow(context: Context) : LinearLayout(context) {
        val label = TextView(context).apply {
            typeface = Typeface.MONOSPACE
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        val kind = TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            maxLines = 1
        }

        init {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPaddingRelative(dp(14f), 0, dp(14f), 0)
            addView(label, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            addView(kind, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12f) })
            minimumHeight = getItemHeight()
        }
    }
}
