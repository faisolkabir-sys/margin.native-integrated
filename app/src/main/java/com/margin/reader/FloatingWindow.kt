package com.margin.reader

import android.content.Context
import android.graphics.drawable.GradientDrawable

internal object FloatingWindow {
    fun background(c: Context): GradientDrawable =
        Ui.round(Ui.PANEL, Ui.dpf(c,16f),Ui.dp(c,1f),Ui.LINE)
    fun height(c: Context, available: Int, length: Int, hasImages: Boolean): Int {
        val target = if (hasImages) available*0.65f else Ui.dp(c, (130+length/3).coerceIn(160,550).toFloat()).toFloat()
        return minOf(available.coerceAtLeast(1),maxOf(1,minOf(target.toInt(),(available*.7f).toInt())))
    }
}
