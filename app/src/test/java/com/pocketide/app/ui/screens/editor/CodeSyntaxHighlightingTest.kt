package com.pocketide.app.ui.screens.editor

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CodeSyntaxHighlightingTest {
    @Test
    fun highlightingPreservesSourceTextAndCharacterOffsets() {
        val source = "fun main() { val answer = 42 }"
        val transformed = pocketCodeSyntaxTransformation("Main.kt").filter(AnnotatedString(source))

        assertEquals(source, transformed.text.text)
        assertEquals(7, transformed.offsetMapping.originalToTransformed(7))
        assertEquals(7, transformed.offsetMapping.transformedToOriginal(7))
        assertFalse(transformed.text.spanStyles.isEmpty())
    }

    @Test
    fun stringLiteralsAreNotMistakenForComments() {
        val source = "val url = \"https://example.com\""
        val transformed = pocketCodeSyntaxTransformation("Main.kt").filter(AnnotatedString(source))

        assertEquals(source, transformed.text.text)
        val stringStart = source.indexOf('"')
        val stringSpan = transformed.text.spanStyles.firstOrNull {
            it.start == stringStart && it.item.color == Color(0xFFA6D9A9)
        }
        org.junit.Assert.assertNotNull(stringSpan)
    }
}
