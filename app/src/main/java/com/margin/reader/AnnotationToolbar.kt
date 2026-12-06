package com.margin.reader

import android.content.Context
import android.view.View

/** Pure width policy, shared by the reading dock and action palette. */
internal object AnnotationToolbar {
    data class Action(val icon: Int, val label: String, val active: Boolean, val run: () -> Unit)
    fun visible(ids: List<String>, available: Int, unit: Int): List<String> =
        ids.take((available / unit.coerceAtLeast(1) - 1).coerceAtLeast(1))
    fun button(c: Context, action: Action): View =
        Ui.icon(c, action.icon, if(action.active) Ui.ACCENT else Ui.INK, 48f) { action.run() }.apply { contentDescription = action.label; isSelected=action.active; if(action.active) background=Ui.round(Ui.ACCENT_SOFT,Ui.dpf(c,14f)) }
}
