package app.stillgrove.focus.blocking

import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

internal class BlockingOverlay(private val service: FocusAccessibilityService) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    internal var root: View? = null
        private set
    private lateinit var heading: TextView
    private lateinit var details: TextView
    private lateinit var returnButton: Button

    val isShowing: Boolean
        get() = root != null

    fun show(appLabel: String, sessionId: String?, scheduleLabel: String?) {
        if (root == null) {
            createContent()
            val parameters = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            )
            try {
                windowManager.addView(root, parameters)
            } catch (_: RuntimeException) {
                root = null
                return
            }
        }
        heading.setText(if (sessionId != null) "Your tree is still growing" else "This is quiet time")
        details.text = if (sessionId != null) {
            "$appLabel is outside your focus choices.\n\nReturn to Still Grove to keep your tree. You can end the session from the app if you need to."
        } else {
            "$appLabel is blocked by ${scheduleLabel ?: "Time Guard"}.\n\nReturn to Still Grove to change or pause this schedule."
        }
        returnButton.setText(if (sessionId != null) "Return to my tree" else "Open Still Grove")
    }

    fun dismiss() {
        root?.let {
            try {
                windowManager.removeView(it)
            } catch (_: IllegalArgumentException) {
            }
        }
        root = null
    }

    private fun createContent() {
        val padding = dp(28)
        val background = Color.rgb(246, 245, 237)
        val foreground = Color.rgb(31, 77, 54)
        root = LinearLayout(service).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(background)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        }
        heading = TextView(service).apply {
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setTextColor(foreground)
            gravity = Gravity.CENTER
        }
        details = TextView(service).apply {
            textSize = 18f
            setTextColor(Color.rgb(69, 81, 69))
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.2f)
            setPadding(0, dp(28), 0, dp(36))
        }
        returnButton = Button(service).apply {
            textSize = 17f
            isAllCaps = false
            setTextColor(Color.WHITE)
            minHeight = dp(56)
            contentDescription = "Return to Still Grove"
            setBackground(GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(foreground)
            })
            setOnClickListener { service.returnToFocusFromOverlay() }
        }
        (root as LinearLayout).apply {
            addView(heading)
            addView(details)
            addView(returnButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun dp(value: Int): Int = (value * service.resources.displayMetrics.density).toInt()
}
