package com.margin.reader

import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator

/** Short, cancellable view-property transitions; never animate PDF render jobs per frame. */
object UiMotion {
    private fun duration(view: View, normal: Long): Long {
        val system = try { Settings.Global.getFloat(view.context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) } catch (_: Exception) { 1f }
        if (system == 0f) return 0L
        return when (Store.interfaceMotion(view.context)) { 1 -> normal / 2; 2 -> 0L; else -> normal }
    }

    fun enter(view: View, duration: Long, shift: Float = 0f, scale: Boolean = false, shiftX: Float = 0f, alphaFrom: Float = 0f) {
        view.animate().cancel()
        val targetY = view.translationY
        val targetX = view.translationX
        val ms = duration(view, duration)
        if (ms == 0L) { view.alpha = 1f; view.scaleX = 1f; view.scaleY = 1f; return }
        view.alpha = alphaFrom
        if (scale) { view.scaleX = .98f; view.scaleY = .98f }
        if (shift != 0f) view.translationY = targetY + shift
        if (shiftX != 0f) view.translationX = targetX + shiftX
        val anim = view.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(ms).setInterpolator(DecelerateInterpolator())
        if (shift != 0f) anim.translationY(targetY)
        if (shiftX != 0f) anim.translationX(targetX)
        anim.start()
    }

    fun exit(view: View, duration: Long, done: () -> Unit) {
        view.animate().cancel()
        val ms = duration(view, duration)
        if (ms == 0L) { done(); return }
        view.animate().alpha(0f).setDuration(ms).setInterpolator(DecelerateInterpolator()).withEndAction { done() }.start()
    }

    fun translate(view: View, x: Float? = null, y: Float? = null, duration: Long) {
        view.animate().cancel()
        val anim = view.animate().setDuration(duration(view, duration)).setInterpolator(DecelerateInterpolator())
        x?.let { anim.translationX(it) }; y?.let { anim.translationY(it) }
        anim.start()
    }
}
