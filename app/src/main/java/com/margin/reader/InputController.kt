package com.margin.reader

import android.view.MotionEvent

/** Distinguish contact type and keep the active pen owned until its pointer ends. */
internal object InputController {
    fun isPen(event: MotionEvent, index: Int = event.actionIndex): Boolean =
        event.getToolType(index) == MotionEvent.TOOL_TYPE_STYLUS ||
        event.getToolType(index) == MotionEvent.TOOL_TYPE_ERASER
    fun permits(mode: Int, penKnown: Boolean, pen: Boolean): Boolean =
        pen || mode == 2 || (mode == 0 && !penKnown)
}
