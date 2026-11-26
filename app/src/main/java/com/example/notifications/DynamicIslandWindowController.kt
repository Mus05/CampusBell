package com.example.notifications

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.transition.TransitionManager
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.MainActivity
import com.example.R
import com.example.data.CampusPreferences
import kotlin.math.roundToInt

/**
 * Displays a transient iOS-style Dynamic Island notification popup directly on Android's
 * system WindowManager (outside the app, over the home screen or any other app) whenever
 * a class/exam reminder fires or when the user previews/adjusts its position and size in Settings.
 */
object DynamicIslandWindowController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentView: View? = null
    private var currentParams: WindowManager.LayoutParams? = null
    private var autoDismissRunnable: Runnable? = null
    private var isExpandedState: Boolean = true

    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun showNotificationPopup(
        context: Context,
        title: String,
        subtitle: String,
        badge: String,
        accentColorInt: Int,
        prefs: CampusPreferences,
        startExpanded: Boolean = true,
        autoHideMillis: Long = 7500L,
        openDeadlinesOnTap: Boolean = false
    ): Boolean {
        if (!prefs.dynamicIslandEnabled || !canDrawOverlays(context)) return false

        val appContext = context.applicationContext
        mainHandler.post {
            try {
                dismissImmediate(appContext)
                val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                val inflater = LayoutInflater.from(appContext)
                val root = inflater.inflate(R.layout.overlay_dynamic_island, null)

                val scale = prefs.dynamicIslandScale.coerceIn(0.75f, 1.30f)
                isExpandedState = startExpanded

                val titleView = root.findViewById<TextView>(R.id.island_title)
                val badgeView = root.findViewById<TextView>(R.id.island_badge)
                val subtitleView = root.findViewById<TextView>(R.id.island_subtitle)
                val expandedBody = root.findViewById<LinearLayout>(R.id.island_expanded_body)
                val bellIcon = root.findViewById<ImageView>(R.id.island_bell_icon)
                val btnDismiss = root.findViewById<TextView>(R.id.island_btn_dismiss)
                val btnOpen = root.findViewById<TextView>(R.id.island_btn_open)

                titleView.text = title
                badgeView.text = badge
                subtitleView.text = subtitle
                bellIcon.imageTintList = ColorStateList.valueOf(accentColorInt)

                applyScaleTypography(root, scale)
                expandedBody.visibility = if (isExpandedState) View.VISIBLE else View.GONE

                val params = buildLayoutParams(appContext, prefs, isExpandedState)
                currentParams = params
                currentView = root

                // Tap pill to morph smoothly between compact Dynamic Island pill & expanded popup
                root.setOnClickListener {
                    isExpandedState = !isExpandedState
                    (root as? ViewGroup)?.let { TransitionManager.beginDelayedTransition(it) }
                    expandedBody.visibility = if (isExpandedState) View.VISIBLE else View.GONE
                    val updated = buildLayoutParams(appContext, prefs, isExpandedState)
                    params.width = updated.width
                    params.x = updated.x
                    params.y = updated.y
                    runCatching { wm.updateViewLayout(root, params) }
                    scheduleAutoDismiss(appContext, autoHideMillis)
                }

                btnDismiss.setOnClickListener {
                    dismissAnimated(appContext)
                }

                btnOpen.setOnClickListener {
                    dismissAnimated(appContext)
                    val openIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        if (openDeadlinesOnTap) {
                            putExtra(MainActivity.EXTRA_OPEN_DEADLINES, true)
                        }
                    }
                    runCatching { appContext.startActivity(openIntent) }
                }

                // Springy iOS Dynamic Island entrance animation
                root.alpha = 0f
                root.scaleX = 0.65f
                root.scaleY = 0.65f
                wm.addView(root, params)
                root.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300L)
                    .setInterpolator(OvershootInterpolator(1.15f))
                    .start()

                scheduleAutoDismiss(appContext, autoHideMillis)
            } catch (_: Exception) {
                dismissImmediate(appContext)
            }
        }
        return true
    }

    /**
     * Live-updates position and size on screen while the user drags Dynamic Island sliders in Settings.
     */
    fun updateLivePreview(
        context: Context,
        prefs: CampusPreferences,
        sampleTitle: String = "CS 204 • Class Reminder",
        sampleSubtitle: String = "Starts in 15 min • Room ENG-204"
    ) {
        if (!prefs.dynamicIslandEnabled || !canDrawOverlays(context)) {
            dismiss(context)
            return
        }
        val appContext = context.applicationContext
        mainHandler.post {
            val view = currentView
            val params = currentParams
            if (view != null && params != null && view.isAttachedToWindow) {
                val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
                val updated = buildLayoutParams(appContext, prefs, isExpandedState)
                params.width = updated.width
                params.x = updated.x
                params.y = updated.y
                applyScaleTypography(view, prefs.dynamicIslandScale.coerceIn(0.75f, 1.30f))
                runCatching { wm.updateViewLayout(view, params) }
                scheduleAutoDismiss(appContext, 5000L)
            } else {
                showNotificationPopup(
                    context = appContext,
                    title = sampleTitle,
                    subtitle = sampleSubtitle,
                    badge = "PREVIEW",
                    accentColorInt = 0xFFFF7A59.toInt(),
                    prefs = prefs,
                    startExpanded = true,
                    autoHideMillis = 5500L
                )
            }
        }
    }

    fun dismiss(context: Context) {
        val appContext = context.applicationContext
        mainHandler.post { dismissAnimated(appContext) }
    }

    private fun applyScaleTypography(root: View, scale: Float) {
        val density = root.resources.displayMetrics.density
        val titleView = root.findViewById<TextView>(R.id.island_title)
        val badgeView = root.findViewById<TextView>(R.id.island_badge)
        val subtitleView = root.findViewById<TextView>(R.id.island_subtitle)
        val container = root.findViewById<LinearLayout>(R.id.island_container)

        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, (13f * scale).coerceIn(11f, 17f))
        badgeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, (10f * scale).coerceIn(8.5f, 13f))
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, (12f * scale).coerceIn(10f, 15.5f))

        val padH = (14f * scale * density).roundToInt()
        val padV = (10f * scale * density).roundToInt()
        container.setPadding(padH, padV, padH, padV)
    }

    private fun buildLayoutParams(
        context: Context,
        prefs: CampusPreferences,
        expanded: Boolean
    ): WindowManager.LayoutParams {
        val metrics = context.resources.displayMetrics
        val density = metrics.density
        val screenWidth = metrics.widthPixels
        val scale = prefs.dynamicIslandScale.coerceIn(0.75f, 1.30f)

        val baseWidthDp = if (expanded) 316f else 196f
        val maxAllowedPx = (screenWidth - (20f * density)).roundToInt().coerceAtLeast(180)
        val desiredWidthPx = (baseWidthDp * scale * density).roundToInt().coerceAtMost(maxAllowedPx)

        val maxSlidePx = ((screenWidth - desiredWidthPx) / 2f - (8f * density)).coerceAtLeast(0f)
        val offsetXPx = (maxSlidePx * prefs.dynamicIslandOffsetX.coerceIn(-1f, 1f)).roundToInt()
        val offsetYPx = (prefs.dynamicIslandOffsetYDp.coerceIn(0, 72) * density).roundToInt()

        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        return WindowManager.LayoutParams(
            desiredWidthPx,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = offsetXPx
            y = offsetYPx
        }
    }

    private fun scheduleAutoDismiss(appContext: Context, delayMillis: Long) {
        autoDismissRunnable?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable { dismissAnimated(appContext) }
        autoDismissRunnable = runnable
        mainHandler.postDelayed(runnable, delayMillis)
    }

    private fun dismissAnimated(appContext: Context) {
        autoDismissRunnable?.let { mainHandler.removeCallbacks(it) }
        autoDismissRunnable = null
        val view = currentView ?: return
        view.animate()
            .alpha(0f)
            .scaleX(0.72f)
            .scaleY(0.72f)
            .setDuration(200L)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { dismissImmediate(appContext) }
            .start()
    }

    private fun dismissImmediate(appContext: Context) {
        autoDismissRunnable?.let { mainHandler.removeCallbacks(it) }
        autoDismissRunnable = null
        val view = currentView ?: return
        currentView = null
        currentParams = null
        val wm = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        runCatching {
            if (view.isAttachedToWindow) {
                wm.removeViewImmediate(view)
            }
        }
    }
}
