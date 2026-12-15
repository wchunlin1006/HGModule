package com.hmodule.controls

import android.view.View
import android.view.ViewTreeObserver
import java.lang.ref.WeakReference

/** Syncs changed layouts before drawing, never polling or cancelling the host's frame. */
class BeforeDrawViewSync(root: View, private val sync: (View) -> Unit) :
    ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnPreDrawListener,
    View.OnAttachStateChangeListener {
    private val root = WeakReference(root)
    private var dirty = true

    init {
        root.addOnAttachStateChangeListener(this)
        listen(root)
    }

    private fun listen(view: View) {
        val observer = view.viewTreeObserver
        observer.removeOnGlobalLayoutListener(this)
        observer.removeOnPreDrawListener(this)
        observer.addOnGlobalLayoutListener(this)
        observer.addOnPreDrawListener(this)
        dirty = true
    }

    override fun onGlobalLayout() { dirty = true }

    override fun onPreDraw(): Boolean {
        if (dirty) {
            dirty = false
            root.get()?.let(sync)
        }
        return true
    }

    override fun onViewAttachedToWindow(view: View) { listen(view) }

    override fun onViewDetachedFromWindow(view: View) {
        val observer = view.viewTreeObserver
        if (observer.isAlive) {
            observer.removeOnGlobalLayoutListener(this)
            observer.removeOnPreDrawListener(this)
        }
    }
}
