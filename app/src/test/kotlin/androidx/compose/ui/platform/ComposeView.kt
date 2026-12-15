package androidx.compose.ui.platform

/** Only the host boundary is needed; tests do not bundle the Compose runtime. */
class ComposeView(context: android.content.Context) : android.widget.FrameLayout(context)
