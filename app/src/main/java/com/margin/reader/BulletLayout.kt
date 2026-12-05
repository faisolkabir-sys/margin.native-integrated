package com.margin.reader

import android.graphics.Paint
import android.text.Spannable
import android.text.Spanned
import android.text.style.LeadingMarginSpan

/** Literal prefixes remain compatible with old PDFs; wrapped lines hang under the bullet text. */
object BulletLayout {
    private val prefix = Regex("^ *• ")
    fun prefixLength(line: String) = prefix.find(line)?.value?.length ?: 0
    fun apply(text: Spannable, paint: Paint) {
        // Only this module creates LeadingMarginSpan.Standard on Margin editor content.
        for (span in text.getSpans(0, text.length, LeadingMarginSpan.Standard::class.java)) text.removeSpan(span)
        var start = 0
        val value = text.toString()
        while (start < value.length) {
            val newline = value.indexOf('\n', start)
            val end = if (newline < 0) value.length else newline + 1
            val len = prefixLength(value.substring(start, end))
            if (len > 0) {
                val width = paint.measureText(value.substring(start, start + len)).toInt().coerceAtLeast(0)
                text.setSpan(LeadingMarginSpan.Standard(0, width), start, end, Spanned.SPAN_PARAGRAPH)
            }
            start = end
        }
    }
}
