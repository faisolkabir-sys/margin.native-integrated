package com.margin.reader

import android.content.Context
import android.provider.Settings
import android.view.View

internal object UiMotion {
    fun duration(c: Context, normal: Long): Long = when {
        Settings.Global.getFloat(c.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f -> 0L
        Store.motion(c)==2 -> 0L
        Store.motion(c)==1 -> normal/2
        else -> normal
    }
    fun reveal(v: View, ms: Long) {
        v.animate().cancel()
        v.alpha=0f
        v.animate().alpha(1f).setDuration(duration(v.context,ms)).start()
    }
}
