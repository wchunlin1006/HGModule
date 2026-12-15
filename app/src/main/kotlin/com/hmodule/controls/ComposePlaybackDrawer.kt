package com.hmodule.controls

import android.app.Dialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import java.lang.reflect.Method
import java.lang.reflect.Proxy
import java.util.WeakHashMap

/** Bridge to the host's Compose panel without bundling a second Compose runtime. */
class ComposePlaybackDrawer(
    private val loader: ClassLoader,
    private val policy: () -> ControlPolicy,
    private val toggle: () -> Unit,
    private val openSettings: () -> Unit,
) {
    private fun cls(name: String) = Class.forName(name, false, loader)
    val assembleMethod: Method = cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.a")
        .getDeclaredMethod("c", cls("uh5.m"))
    val renderMethod: Method = cls("vh5.i").declaredMethods.single {
        it.name == "a" && it.parameterCount == 9 && it.parameterTypes[0].name == "uh5.d" &&
            it.parameterTypes[6].name == "androidx.compose.runtime.Composer"
    }
    private val modelClass = cls("uh5.d")
    private val stateClass = cls("uh5.l")
    private val sourceClass = cls("uh5.f")
    private val externalClass = cls("sh5.b")
    private val visualClass = cls("sh5.d")
    private val toneClass = cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.extension.MorePanelItemTone")
    private val slotClass = cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.extension.MorePanelSlot")
    private val models = WeakHashMap<Any, Any>()
    private val dialogs = WeakHashMap<Dialog, Boolean>()
    private val functionClass = cls("kotlin.jvm.functions.Function1")
    private val unit = cls("kotlin.Unit").getField("INSTANCE").get(null)
    private val modifier = cls("androidx.compose.ui.Modifier").getField("Companion").get(null)
    private val composerClass = cls("androidx.compose.runtime.Composer")
    private val consume = composerClass.methods.single { it.name == "consume" && it.parameterCount == 1 }
    private val theme = cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.ui.t")
    private val iconResource = cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.ui.u")
        .getDeclaredMethod("c", modelClass,
            cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.host.MorePanelBrandStrategy"),
            cls("com.dragon.read.component.shortvideo.ssbiz.panel.more.config.MorePanelControlIconStyle"),
            Boolean::class.javaPrimitiveType)
    private val fontToken = cls("f46.c").getDeclaredMethod("d", Int::class.javaPrimitiveType,
        composerClass, Int::class.javaPrimitiveType)
    private val androidView = cls("androidx.compose.ui.viewinterop.AndroidView_androidKt").declaredMethods.single {
        it.parameterCount == 6 && it.parameterTypes[0] == functionClass &&
            it.parameterTypes[3].name == "androidx.compose.runtime.Composer"
    }

    fun track(dialog: Dialog) {
        if (dialog.javaClass.name == "com.dragon.read.biz.kmp.dialog.t") dialogs[dialog] = true
    }

    fun owns(model: Any?) = model != null && models.containsKey(model)

    /** Copy the state and just the changed list before the panel's first composition. */
    fun prepare(state: Any?): Any? {
        if (state == null || !stateClass.isInstance(state)) return state
        val fields = listOf("a", "b", "c", "d", "e", "f").map { stateClass.getDeclaredField(it).get(state) }.toMutableList()
        for (index in 1..4) {
            val items = fields[index] as? List<*> ?: continue
            if (items.any(::owns)) return state
            val nativeIndex = items.indexOfFirst { item ->
                item != null && modelClass.isInstance(item) &&
                    (modelClass.getDeclaredMethod("c").invoke(item) as? Enum<*>)?.name == "CLEAR_SCREEN"
            }
            if (nativeIndex < 0) continue
            val native = items[nativeIndex]!!
            val source = modelClass.getDeclaredField("a").get(native)
            val visual = visualClass.declaredConstructors.single { it.parameterCount == 4 }
                .newInstance(policy().drawerTitle(), null, toneClass.enumConstants.first(), 14)
            val external = Proxy.newProxyInstance(loader, arrayOf(externalClass)) { proxy, method, args ->
                when (method.name) {
                    "getId" -> ENTRY_ID
                    "getOrder" -> 0
                    "a" -> visual
                    "b" -> true
                    "c" -> slotClass.enumConstants.first()
                    "hashCode" -> System.identityHashCode(proxy)
                    "equals" -> proxy === args?.firstOrNull()
                    "toString" -> ENTRY_ID
                    else -> null
                }
            }
            val externalSource = cls("uh5.f\$b").getConstructor(externalClass).newInstance(external)
            // Preserve the native item's rendering flags, but give this row a distinct stable key.
            val args = listOf("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k")
                .map { modelClass.getDeclaredField(it).get(native) }.toMutableList()
            check(sourceClass.isInstance(source))
            args[0] = externalSource
            args[9] = "长按进入设置"
            val added = modelClass.declaredConstructors.single { it.parameterCount == 11 }.newInstance(*args.toTypedArray())
            val copy = ArrayList(items)
            copy.add(nativeIndex + 1, added)
            fields[index] = copy
            val result = stateClass.declaredConstructors.single { it.parameterCount == 6 }.newInstance(*fields.toTypedArray())
            models[added] = native
            return result
        }
        return state
    }

    /** Called in the native renderer's existing lazy item composition slot. */
    fun render(model: Any, composer: Any, color: Long) {
        val textColor = (color ushr 32).toInt()
        fun local(name: String) = consume.invoke(composer, theme.getField(name).get(null))
        val brandStyle = local("c")!!
        val textStyle = brandStyle.javaClass.getField("a").get(brandStyle)
        val fontSize = textStyle.javaClass.getField("a").getInt(textStyle)
        val weight = textStyle.javaClass.getField("b").get(textStyle) as Enum<*>
        // Use the same font token conversion and native drawable as neighbouring rows.
        val token = fontToken.invoke(null, fontSize, composer, 0)
        val textSp = Float.fromBits(token.javaClass.getField("c").getLong(token).toInt())
        val textWeight = when (weight.name) { "BOLD" -> 700; "MEDIUM" -> 500; else -> 400 }
        val resource = iconResource.invoke(null, models[model], local("b"), local("e"), local("f"))
        val iconId = resource?.javaClass?.getField("a")?.getInt(resource) ?: 0
        val factory = function { context -> createRow(context as Context, textColor, textSp, textWeight, iconId) }
        val update = function { view ->
            val row = view as View
            row.contentDescription = "${policy().drawerTitle()}，长按进入设置"
            row.findViewWithTag<TextView>(TITLE_TAG)?.apply {
                text = policy().drawerTitle()
                textSize = textSp
                typeface = Typeface.create(Typeface.DEFAULT, textWeight, false)
                setTextColor(textColor)
            }
            row.findViewWithTag<TextView>(HINT_TAG)?.setTextColor(textColor)
            row.findViewWithTag<ImageView>(ICON_TAG)?.apply {
                setImageResource(iconId)
                imageTintList = android.content.res.ColorStateList.valueOf(textColor)
            }
            unit
        }
        androidView.invoke(null, factory, modifier, update, composer, 0, 0)
    }

    private fun function(block: (Any?) -> Any?) = Proxy.newProxyInstance(loader, arrayOf(functionClass)) { proxy, method, args ->
        when (method.name) {
            "invoke" -> block(args?.firstOrNull())
            "hashCode" -> System.identityHashCode(proxy)
            "equals" -> proxy === args?.firstOrNull()
            "toString" -> ENTRY_ID
            else -> null
        }
    }

    internal fun createRow(context: Context, color: Int, textSp: Float, textWeight: Int, iconId: Int): View {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density + 0.5f).toInt()
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54))
            minimumHeight = dp(54); setPadding(dp(12), 0, dp(16), 0)
            isClickable = true; isFocusable = true
            contentDescription = "${policy().drawerTitle()}，长按进入设置"
        }
        row.addView(ImageView(context).apply {
            tag = ICON_TAG
            if (iconId != 0) setImageResource(iconId)
            imageTintList = android.content.res.ColorStateList.valueOf(color)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(24),dp(24)).apply { marginEnd=dp(6) })
        row.addView(TextView(context).apply {
            tag=TITLE_TAG; text=policy().drawerTitle(); textSize=textSp; includeFontPadding=false
            typeface = Typeface.create(Typeface.DEFAULT, textWeight, false)
            setTextColor(color)
        }, LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        row.addView(TextView(context).apply {
            tag=HINT_TAG; text="长按进入设置"; textSize=12f; includeFontPadding=false; setTextColor(color); alpha=0.6f
        })
        fun dismiss() { dialogs.keys.toList().firstOrNull { it.window?.decorView === row.rootView }?.dismiss() }
        row.setOnClickListener { dismiss(); toggle() }
        row.setOnLongClickListener { dismiss(); openSettings(); true }
        return row
    }

    companion object {
        private const val ENTRY_ID = "guoplus.clear_screen"
        private const val TITLE_TAG = "GUOPLUS_COMPOSE_DRAWER_TITLE"
        private const val HINT_TAG = "GUOPLUS_COMPOSE_DRAWER_HINT"
        private const val ICON_TAG = "GUOPLUS_COMPOSE_DRAWER_ICON"
    }
}
