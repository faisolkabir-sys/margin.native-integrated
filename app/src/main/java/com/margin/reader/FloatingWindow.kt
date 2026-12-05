package com.margin.reader

import android.content.Context
import android.graphics.Rect
import android.graphics.Color
import android.graphics.drawable.Drawable

/** Shared geometry for movable/resizable reader surfaces. Coordinates are parent-local pixels. */
object FloatingWindow {
    fun inset(c: Context, width: Int, height: Int): Int =
        minOf(Ui.dp(c, 12f), maxOf(0, (minOf(width, height) - 1) / 2))

    fun bounds(width: Int, height: Int, desiredWidth: Int, desiredHeight: Int,
               desiredX: Int, desiredY: Int, inset: Int): Rect {
        val w = desiredWidth.coerceIn(1, maxOf(1, width - 2 * inset))
        val h = desiredHeight.coerceIn(1, maxOf(1, height - 2 * inset))
        val x = desiredX.coerceIn(inset, maxOf(inset, width - w - inset))
        val y = desiredY.coerceIn(inset, maxOf(inset, height - h - inset))
        return Rect(x, y, x + w, y + h)
    }
    fun surface(c: Context, color: Int = Color.WHITE): Drawable =
        Ui.round(color, Ui.dpf(c, 16f), Ui.dp(c, 1f), Ui.LINE)
}
