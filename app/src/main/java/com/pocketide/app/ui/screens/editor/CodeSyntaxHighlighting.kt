package com.pocketide.app.ui.screens.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle

private data class SyntaxToken(val start: Int, val end: Int, val color: Color)

private val codeKeyword = Color(0xFFC4A7FF)
private val codeString = Color(0xFFA6D9A9)
private val codeComment = Color(0xFF8294B2)
private val codeNumber = Color(0xFFFFB86C)
private val codeMarkup = Color(0xFF82C8FF)

private val sharedKeywords = """
    abstract actual annotation as break class companion const constructor continue data
    do else enum expect export extends external false final finally for fun if implements
    import in init interface internal is let native new null object open operator override
    package private protected public return sealed static super suspend switch this throw
    true try typealias typeof val var void while async await default delete from function
    get of set static yield def lambda pass raise with assert global nonlocal elif except
    None True False and or not self print select insert update delete create table where
    join left right inner outer group by order having limit offset primary key foreign
    references values into alter drop begin commit rollback
""".trimIndent().split(Regex("\\s+")).toSet()

private fun keywordsFor(extension: String): Set<String> = when (extension.lowercase()) {
    "json" -> setOf("true", "false", "null")
    "py", "pyw" -> sharedKeywords + setOf("self", "None", "True", "False", "async", "await", "yield")
    "sh", "bash", "zsh" -> sharedKeywords + setOf("if", "then", "fi", "done", "case", "esac", "echo", "export")
    "html", "xml", "svg", "css", "scss" -> emptySet()
    else -> sharedKeywords
}

private fun syntaxAnnotated(source: String, extension: String): AnnotatedString {
    if (source.isEmpty()) return AnnotatedString("")
    val occupied = BooleanArray(source.length)
    val tokens = mutableListOf<SyntaxToken>()

    fun collect(regex: Regex, color: Color) {
        regex.findAll(source).forEach { match ->
            val start = match.range.first
            val end = match.range.last + 1
            if (start >= 0 && end <= source.length && (start until end).none { occupied[it] }) {
                for (index in start until end) occupied[index] = true
                tokens += SyntaxToken(start, end, color)
            }
        }
    }

    // Tokenize strings first so comment markers inside URLs and literals remain strings.
    collect(Regex(""""(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|`[^`]*`"""), codeString)
    collect(Regex("""//[^\n]*|/\*[\s\S]*?\*/"""), codeComment)
    if (extension in setOf("py", "pyw", "sh", "bash", "yaml", "yml", "toml")) {
        collect(Regex("""#[^\n]*"""), codeComment)
    }

    if (extension in setOf("html", "xml", "svg")) {
        collect(Regex("""</?[A-Za-z][^>]*>"""), codeMarkup)
    } else {
        val keywordPattern = keywordsFor(extension).joinToString("|") { Regex.escape(it) }
        if (keywordPattern.isNotBlank()) {
            collect(Regex("""\b(?:$keywordPattern)\b"""), codeKeyword)
        }
    }
    collect(Regex("""\b\d+(?:\.\d+)?\b"""), codeNumber)

    val sorted = tokens.sortedBy { it.start }
    return buildAnnotatedString {
        var cursor = 0
        sorted.forEach { token ->
            if (token.start > cursor) append(source.substring(cursor, token.start))
            withStyle(SpanStyle(color = token.color)) {
                append(source.substring(token.start, token.end))
            }
            cursor = token.end
        }
        if (cursor < source.length) append(source.substring(cursor))
    }
}

/** Lightweight syntax coloring that preserves character offsets and editor selection. */
internal fun pocketCodeSyntaxTransformation(filePath: String): VisualTransformation {
    val extension = filePath.substringAfterLast('.', "").lowercase()
    return VisualTransformation { text ->
        TransformedText(
            text = syntaxAnnotated(text.text, extension),
            offsetMapping = OffsetMapping.Identity
        )
    }
}
