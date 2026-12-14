package com.boxstandby.tv

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(96), dp(32), dp(96), dp(32))
            setBackgroundColor(0xFF111318.toInt())
        }

        val title = TextView(this).apply {
            text = getString(R.string.title)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 32f)
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(0xFFED5C25.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = getString(R.string.subtitle)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTextColor(0xFFCCCCCC.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(24))
        }

        // The power symbol itself is the button: a large round target, not a rectangular box.
        val size = minOf(dp(260), (resources.displayMetrics.heightPixels * 0.25f).toInt())
        val standby = ImageButton(this).apply {
            background = null
            setImageResource(R.drawable.power_button)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = getString(R.string.standby_button)
            isFocusable = true
            isFocusableInTouchMode = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) defaultFocusHighlightEnabled = false
            setOnFocusChangeListener { v, has ->
                v.animate().scaleX(if (has) 1.08f else 1f).scaleY(if (has) 1.08f else 1f)
                    .setDuration(120).start()
            }
            setOnClickListener {
                if (!StandbyAccessibilityService.requestStandby()) {
                    val connected = StandbyAccessibilityService.isConnected()
                    val message = when {
                        !connected -> R.string.enable_service
                        !StandbyAccessibilityService.isSupported() -> R.string.unsupported
                        else -> R.string.action_failed
                    }
                    Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                    if (!connected) {
                        runCatching { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                    }
                }
            }
        }

        val note = TextView(this).apply {
            text = getString(R.string.note)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTextColor(0xFFAAAAAA.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, 0)
        }

        root.addView(title, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(subtitle, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(standby, LinearLayout.LayoutParams(size, size))
        root.addView(note, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(root)
        standby.requestFocus()
    }
}
