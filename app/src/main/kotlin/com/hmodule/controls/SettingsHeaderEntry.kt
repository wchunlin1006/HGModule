package com.hmodule.controls

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.roundToInt

/** A small header action; never reparents or resizes the host's scrolling content. */
object SettingsHeaderEntry {
    private const val TAG = "GUOPLUS_SETTINGS_HEADER"

    private fun findTitle(view: View): TextView? {
        if (view is TextView && view.tag != TAG && view.text?.toString() == "设置") return view
        if (view is ViewGroup) for (index in 0 until view.childCount) {
            findTitle(view.getChildAt(index))?.let { return it }
        }
        return null
    }

    private fun composeHost(view: View): View? {
        if (view.javaClass.name == "androidx.compose.ui.platform.ComposeView") return view
        if (view is ViewGroup) for (index in 0 until view.childCount) {
            composeHost(view.getChildAt(index))?.let { return it }
        }
        return null
    }

    fun attach(activity: Activity, onOpen: () -> Unit): TextView? {
        val content = activity.findViewById<FrameLayout>(android.R.id.content) ?: return null
        content.findViewWithTag<TextView>(TAG)?.let { return it }
        fun dp(value: Int) = (value * activity.resources.displayMetrics.density).roundToInt()
        // SettingsTitleBar uses 18sp / FontWeight.Medium and a 44dp content row.
        val nativePadding = if (activity.javaClass.name.endsWith(".KmpRootSettingsActivity")) {
            runCatching {
                activity.classLoader.loadClass("com.dragon.read.kmp.service.z2").getDeclaredMethod("i")
            }.getOrNull()
        } else null
        val button = TextView(activity).apply {
            tag = TAG
            text = "果+"
            contentDescription = "果+模块设置"
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = Typeface.create(Typeface.DEFAULT, 500, false)
            includeFontPadding = false
            setTextColor(if (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                Configuration.UI_MODE_NIGHT_YES) Color.WHITE else Color.rgb(26, 26, 26))
            val value = TypedValue()
            if (activity.theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, value, true)) {
                setBackgroundResource(value.resourceId)
            }
            setOnClickListener { onOpen() }
        }
        fun position() {
            val location = IntArray(2)
            content.getLocationOnScreen(location)
            val decor = activity.window.decorView
            val frame = Rect().also(decor::getWindowVisibleDisplayFrame)
            val insets = decor.rootWindowInsets
            val insetTop = if (Build.VERSION.SDK_INT >= 30) {
                insets?.getInsets(WindowInsets.Type.statusBars())?.top ?: 0
            } else {
                @Suppress("DEPRECATION")
                insets?.systemWindowInsetTop ?: 0
            }
            val resourceTop = runCatching {
                val id = activity.resources.getIdentifier("status_bar_height", "dimen", "android")
                if (id != 0) activity.resources.getDimensionPixelSize(id) else 0
            }.getOrDefault(0)
            val statusBottom = maxOf(frame.top, insetTop, resourceTop)
            val title = findTitle(content)?.takeIf { it.height > 0 }
            val top = if (title != null) {
                val titleLocation = IntArray(2)
                title.getLocationOnScreen(titleLocation)
                button.setTextSize(TypedValue.COMPLEX_UNIT_PX, title.textSize)
                button.typeface = title.typeface
                button.setTextColor(title.currentTextColor)
                (titleLocation[1] - location[1] + title.height / 2 - dp(44) / 2).coerceAtLeast(0)
            } else {
                val host = composeHost(content)
                val padding = runCatching { (nativePadding?.invoke(null) as? Number)?.toFloat() }
                    .getOrNull()?.let { (it * activity.resources.displayMetrics.density).roundToInt() }
                if (host != null && padding != null) {
                    val hostLocation = IntArray(2)
                    host.getLocationOnScreen(hostLocation)
                    // A temporarily zero KMP service result must not put the
                    // action in the status bar while Compose finishes layout.
                    (maxOf(hostLocation[1] + padding, statusBottom) - location[1]).coerceAtLeast(0)
                } else {
                    // Content insets may already be consumed by the host. Read the
                    // window's geometry instead of treating consumed zero as its header top.
                    (statusBottom - location[1]).coerceAtLeast(0)
                }
            }
            // Resolve in screen coordinates after the host has laid out. Changing
            // margins here would require another frame and can use stale origins.
            val actual = IntArray(2)
            button.getLocationOnScreen(actual)
            button.translationY += location[1] + top - actual[1]
        }
        content.addView(button, FrameLayout.LayoutParams(dp(56), dp(44), Gravity.TOP or Gravity.END).apply {
            marginEnd = dp(12)
        })
        // Compose can move/recompose independently of this sibling. Observe its
        // layout, then position at pre-draw rather than watching only our button.
        BeforeDrawViewSync(content) { position() }
        button.setOnApplyWindowInsetsListener { _, insets -> position(); insets }
        button.post { position(); button.requestApplyInsets() }
        return button
    }
}
