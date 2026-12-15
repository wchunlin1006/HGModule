package com.hmodule.controls

import android.app.Activity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BeforeDrawViewSyncTest {
    @Test fun hiddenChannelsAndLateNavigationAreSuppressedBeforeTheirFirstDraw() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val root = FrameLayout(activity)
        val channel = TextView(activity)
        root.addView(channel)
        activity.setContentView(root)
        val manager = ControlVisibilityManager { it() }
        manager.policy = ControlPolicy(true, true, setOf(ControlTarget.TOP_TABS, ControlTarget.MALL))
        manager.bind(channel, ControlTarget.TOP_TABS)
        var scans = 0
        val gate = BeforeDrawViewSync(root) { scans++; manager.sync(it) }
        assertEquals(View.VISIBLE, channel.visibility)
        assertTrue(gate.onPreDraw())
        assertEquals(View.INVISIBLE, channel.visibility)
        repeat(10) { assertTrue(gate.onPreDraw()) }
        assertEquals(1, scans)
        val mall = TextView(activity)
        root.addView(mall)
        manager.bind(mall, ControlTarget.MALL)
        gate.onGlobalLayout()
        assertEquals(View.VISIBLE, mall.visibility)
        assertTrue(gate.onPreDraw())
        assertEquals(View.GONE, mall.visibility)
        assertEquals(2, scans)
        manager.policy = manager.policy.copy(masterEnabled = false)
        gate.onGlobalLayout()
        assertTrue(gate.onPreDraw())
        assertEquals(View.VISIBLE, channel.visibility)
        assertEquals(View.VISIBLE, mall.visibility)
    }
}
