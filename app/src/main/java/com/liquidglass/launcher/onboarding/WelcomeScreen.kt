
package com.liquidglass.launcher.onboarding

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class WelcomeScreen(
    private val activity: Activity,
    private val alreadyDefault: Boolean,
    private val onContinue: () -> Unit
) {

    val root = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(30), dp(36), dp(30), dp(36))

        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(39, 52, 83),
                Color.rgb(17, 25, 44),
                Color.rgb(7, 12, 23)
            )
        )
    }

    private fun dp(value: Int): Int {
        return (value * activity.resources.displayMetrics.density)
            .toInt()
    }

    init {
        createContent()
    }

    private fun createContent() {

        val symbol = TextView(activity).apply {
            text = "◈"
            textSize = 76f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        root.addView(
            symbol,
            LinearLayout.LayoutParams(-1, dp(115))
        )

        val title = TextView(activity).apply {
            text = "A new way\\nto experience Android."
            textSize = 31f
            setTextColor(Color.WHITE)
            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
            gravity = Gravity.CENTER
            setLineSpacing(dp(4).toFloat(), 1f)
        }

        root.addView(
            title,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(22)
            }
        )

        val description = TextView(activity).apply {
            text = "A beautifully designed home screen, inspired by the elegance of iOS and the freedom of Android."
            textSize = 15f
            setTextColor(0xFFBDC8DB.toInt())
            gravity = Gravity.CENTER
            setLineSpacing(dp(5).toFloat(), 1f)
        }

        root.addView(
            description,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(20)
            }
        )

        val privacy = TextView(activity).apply {
            text = "PRIVATE BY DESIGN\\nNo ads  ·  No tracking  ·  No internet permission"
            textSize = 12f
            setTextColor(0xFF9DAFC9.toInt())
            gravity = Gravity.CENTER
            setLineSpacing(dp(5).toFloat(), 1f)
        }

        root.addView(
            privacy,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(38)
            }
        )

        val button = TextView(activity).apply {
            text = if (alreadyDefault) {
                "Continue"
            } else {
                "Set as default Home app"
            }

            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                setColor(0xFF527CEB.toInt())
                cornerRadius = dp(20).toFloat()
            }

            setOnClickListener {
                onContinue()
            }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(-1, dp(58)).apply {
                topMargin = dp(48)
            }
        )

        val footer = TextView(activity).apply {
            text = "Designed for your Android device"
            textSize = 12f
            setTextColor(0xFF8291A8.toInt())
            gravity = Gravity.CENTER
        }

        root.addView(
            footer,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(24)
            }
        )
    }
}
