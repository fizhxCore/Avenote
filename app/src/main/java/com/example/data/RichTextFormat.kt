package com.example.data

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.json.JSONArray
import org.json.JSONObject

data class FormatSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false
)

object RichTextCodec {
    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun encode(spans: List<FormatSpan>): String {
        val clean = normalize(spans)
        val array = JSONArray()
        clean.forEach { span ->
            val obj = JSONObject()
            obj.put("s", span.start)
            obj.put("e", span.end)
            obj.put("b", span.bold)
            obj.put("i", span.italic)
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(json: String, maxLength: Int = Int.MAX_VALUE): List<FormatSpan> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            val result = mutableListOf<FormatSpan>()
            for (index in 0 until array.length()) {
                val obj = array.optJSONObject(index) ?: continue
                val start = obj.optInt("s", 0).coerceIn(0, maxLength)
                val end = obj.optInt("e", 0).coerceIn(0, maxLength)
                val bold = obj.optBoolean("b", false)
                val italic = obj.optBoolean("i", false)
                if (end > start && (bold || italic)) {
                    result.add(FormatSpan(start, end, bold, italic))
                }
            }
            normalize(result)
        }.getOrDefault(emptyList())
    }

    fun buildAnnotatedString(text: String, spans: List<FormatSpan>): AnnotatedString {
        val builder = AnnotatedString.Builder(text)
        val maxLen = text.length
        spans.forEach { span ->
            val safeStart = span.start.coerceIn(0, maxLen)
            val safeEnd = span.end.coerceIn(0, maxLen)
            if (safeEnd > safeStart && (span.bold || span.italic)) {
                builder.addStyle(
                    style = SpanStyle(
                        fontWeight = if (span.bold) FontWeight.Bold else null,
                        fontStyle = if (span.italic) FontStyle.Italic else null
                    ),
                    start = safeStart,
                    end = safeEnd
                )
            }
        }
        return builder.toAnnotatedString()
    }

    /**
     * Adjusts existing character spans after a text change, and applies active typing styles
     * to newly inserted characters.
     */
    fun adjustSpansForTextChange(
        oldText: String,
        newText: String,
        oldSpans: List<FormatSpan>,
        activeBold: Boolean,
        activeItalic: Boolean
    ): List<FormatSpan> {
        if (oldText == newText) return oldSpans
        val prefixLen = commonPrefixLength(oldText, newText)
        val oldSuffixStart = oldText.length
        val newSuffixStart = newText.length
        var suffixLen = 0
        while (
            suffixLen < (oldSuffixStart - prefixLen) &&
            suffixLen < (newSuffixStart - prefixLen) &&
            oldText[oldText.length - 1 - suffixLen] == newText[newText.length - 1 - suffixLen]
        ) {
            suffixLen++
        }

        val editStart = prefixLen
        val oldEditEnd = oldText.length - suffixLen
        val newEditEnd = newText.length - suffixLen
        val delta = newEditEnd - oldEditEnd

        val updated = mutableListOf<FormatSpan>()
        val maxLen = newText.length

        for (span in oldSpans) {
            when {
                span.end <= editStart -> updated.add(span)
                span.start >= oldEditEnd -> {
                    val s = (span.start + delta).coerceIn(0, maxLen)
                    val e = (span.end + delta).coerceIn(0, maxLen)
                    if (e > s) updated.add(span.copy(start = s, end = e))
                }
                else -> {
                    // Span overlaps the edited region: preserve left and right untouched parts
                    if (span.start < editStart) {
                        val rightEnd = editStart.coerceIn(0, maxLen)
                        if (rightEnd > span.start) {
                            updated.add(span.copy(start = span.start, end = rightEnd))
                        }
                    }
                    if (span.end > oldEditEnd) {
                        val shiftedStart = newEditEnd.coerceIn(0, maxLen)
                        val shiftedEnd = (span.end + delta).coerceIn(0, maxLen)
                        if (shiftedEnd > shiftedStart) {
                            updated.add(span.copy(start = shiftedStart, end = shiftedEnd))
                        }
                    }
                }
            }
        }

        if (newEditEnd > editStart && (activeBold || activeItalic)) {
            updated.add(
                FormatSpan(
                    start = editStart,
                    end = newEditEnd,
                    bold = activeBold,
                    italic = activeItalic
                )
            )
        }

        return normalize(updated, maxLen)
    }

    /**
     * Toggles Bold or Italic over [selStart, selEnd).
     */
    fun toggleRangeStyle(
        textLength: Int,
        spans: List<FormatSpan>,
        selStart: Int,
        selEnd: Int,
        toggleBold: Boolean = false,
        toggleItalic: Boolean = false
    ): List<FormatSpan> {
        val start = minOf(selStart, selEnd).coerceIn(0, textLength)
        val end = maxOf(selStart, selEnd).coerceIn(0, textLength)
        if (end <= start) return spans

        val boldFlags = BooleanArray(textLength)
        val italicFlags = BooleanArray(textLength)
        spans.forEach { span ->
            val s = span.start.coerceIn(0, textLength)
            val e = span.end.coerceIn(0, textLength)
            for (i in s until e) {
                if (span.bold) boldFlags[i] = true
                if (span.italic) italicFlags[i] = true
            }
        }

        if (toggleBold) {
            val allBold = (start until end).all { boldFlags[it] }
            for (i in start until end) boldFlags[i] = !allBold
        }
        if (toggleItalic) {
            val allItalic = (start until end).all { italicFlags[it] }
            for (i in start until end) italicFlags[i] = !allItalic
        }

        return flagsToSpans(boldFlags, italicFlags)
    }

    fun isSelectionAllBold(textLength: Int, spans: List<FormatSpan>, selStart: Int, selEnd: Int): Boolean {
        val start = minOf(selStart, selEnd).coerceIn(0, textLength)
        val end = maxOf(selStart, selEnd).coerceIn(0, textLength)
        if (end <= start) return false
        return (start until end).all { idx -> spans.any { it.bold && idx in it.start until it.end } }
    }

    fun isSelectionAllItalic(textLength: Int, spans: List<FormatSpan>, selStart: Int, selEnd: Int): Boolean {
        val start = minOf(selStart, selEnd).coerceIn(0, textLength)
        val end = maxOf(selStart, selEnd).coerceIn(0, textLength)
        if (end <= start) return false
        return (start until end).all { idx -> spans.any { it.italic && idx in it.start until it.end } }
    }

    private fun normalize(spans: List<FormatSpan>, maxLen: Int = Int.MAX_VALUE): List<FormatSpan> {
        if (spans.isEmpty()) return emptyList()
        val effectiveLen = if (maxLen == Int.MAX_VALUE) {
            spans.maxOfOrNull { it.end } ?: 0
        } else {
            maxLen
        }
        if (effectiveLen <= 0) return emptyList()
        val boldFlags = BooleanArray(effectiveLen)
        val italicFlags = BooleanArray(effectiveLen)
        spans.forEach { span ->
            val s = span.start.coerceIn(0, effectiveLen)
            val e = span.end.coerceIn(0, effectiveLen)
            for (i in s until e) {
                if (span.bold) boldFlags[i] = true
                if (span.italic) italicFlags[i] = true
            }
        }
        return flagsToSpans(boldFlags, italicFlags)
    }

    private fun flagsToSpans(boldFlags: BooleanArray, italicFlags: BooleanArray): List<FormatSpan> {
        val result = mutableListOf<FormatSpan>()
        val n = boldFlags.size
        var i = 0
        while (i < n) {
            val b = boldFlags[i]
            val it = italicFlags[i]
            if (!b && !it) {
                i++
                continue
            }
            val start = i
            while (i < n && boldFlags[i] == b && italicFlags[i] == it) {
                i++
            }
            result.add(FormatSpan(start, i, bold = b, italic = it))
        }
        return result
    }

    private fun commonPrefixLength(a: String, b: String): Int {
        val min = minOf(a.length, b.length)
        var i = 0
        while (i < min && a[i] == b[i]) i++
        return i
    }
}
