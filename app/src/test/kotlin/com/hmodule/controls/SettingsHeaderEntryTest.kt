package com.hmodule.controls

import android.app.Activity
import android.graphics.Typeface
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsHeaderEntryTest {
    @Test fun headerFollowsTheHostWhenItsStatusPaddingArrivesAfterInitialLayout() {
        val activity = Robolectric.buildActivity(
            com.dragon.read.component.biz.impl.mine.settings.KmpRootSettingsActivity::class.java,
        ).setup().get()
        val compose = androidx.compose.ui.platform.ComposeView(activity)
        activity.setContentView(compose)
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        content.layout(0, 0, 600, 1000)
        compose.layout(0, 0, 600, 1000)
        com.dragon.read.kmp.service.z2.statusPadding = 0f
        try {
            val button = SettingsHeaderEntry.attach(activity) {}!!
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            content.measure(View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY))
            content.layout(0, 0, 600, 1000)
            content.viewTreeObserver.dispatchOnGlobalLayout()
            content.viewTreeObserver.dispatchOnPreDraw()
            // The native Compose header becomes ready without relaying out our sibling.
            com.dragon.read.kmp.service.z2.statusPadding = 48f
            content.viewTreeObserver.dispatchOnGlobalLayout()
            content.viewTreeObserver.dispatchOnPreDraw()
            val location = IntArray(2)
            button.getLocationOnScreen(location)
            assertEquals((48 * activity.resources.displayMetrics.density).toInt(), location[1])
        } finally { com.dragon.read.kmp.service.z2.statusPadding = 48f }
    }

    @Test fun kmpHeaderUsesNativeStatusPaddingWhenContentInsetsAreConsumed() {
        val activity = Robolectric.buildActivity(
            com.dragon.read.component.biz.impl.mine.settings.KmpRootSettingsActivity::class.java,
        ).setup().get()
        val compose = androidx.compose.ui.platform.ComposeView(activity)
        activity.setContentView(compose)
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        content.layout(0, 0, 600, 1000)
        compose.layout(0, 0, 600, 1000)
        val button = SettingsHeaderEntry.attach(activity) {}!!
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(48f * activity.resources.displayMetrics.density, button.y, 0.01f)
        assertEquals(18f * activity.resources.displayMetrics.scaledDensity, button.textSize, 0.01f)
        // Legacy Robolectric stores the requested weight in FontDesc.style;
        // Typeface.getWeight() remains an unimplemented native field (zero).
        assertEquals(500, Shadows.shadowOf(button.typeface).fontDescription.style)
        assertSame(content, compose.parent)
    }

    @Test fun consumedInsetsStillAlignEntryWithTheNativeTitleAndCopyTypography() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val native = FrameLayout(activity)
        val title = TextView(activity).apply {
            text = "设置"
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 36f)
            typeface = Typeface.create(Typeface.DEFAULT, 500, false)
        }
        native.addView(title, FrameLayout.LayoutParams(100, 88).apply { topMargin = 160 })
        activity.setContentView(native)
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        content.layout(0, 0, 600, 1000)
        native.layout(0, 0, 600, 1000)
        title.layout(250, 160, 350, 248)
        val button = SettingsHeaderEntry.attach(activity) {}!!
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val lp = button.layoutParams as FrameLayout.LayoutParams
        assertEquals((title.top + title.height / 2).toFloat(), button.y + lp.height / 2, 0.01f)
        assertEquals(title.textSize, button.textSize, 0f)
        assertEquals(title.typeface, button.typeface)
    }

    @Test fun entryPreservesTheOriginalScrollHierarchyAndLayout() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val scroll = ScrollView(activity)
        val body = TextView(activity).apply { text = "native settings" }
        scroll.addView(body)
        activity.setContentView(scroll)
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        val originalParams = scroll.layoutParams
        var opened = 0
        val button = SettingsHeaderEntry.attach(activity) { opened++ }!!
        assertSame(content, scroll.parent)
        assertSame(scroll, body.parent)
        assertSame(originalParams, scroll.layoutParams)
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, scroll.layoutParams.height)
        assertEquals(2, content.childCount)
        val lp = button.layoutParams as FrameLayout.LayoutParams
        assertEquals(Gravity.TOP or Gravity.END, lp.gravity)
        assertTrue(lp.width > 0)
        assertTrue(lp.height > 0)
        assertEquals("果+", button.text.toString())
        button.performClick()
        assertEquals(1, opened)
        assertSame(button, SettingsHeaderEntry.attach(activity) { opened += 10 })
        assertEquals(2, content.childCount)
        assertEquals(View.VISIBLE, scroll.visibility)
    }
}
