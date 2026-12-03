
package com.liquidglass.launcher.launcher

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

import com.liquidglass.launcher.icons.AppIconLoader

class HomeScreen(
    private val activity: Activity,
    private val apps: List<LauncherApp>,
    private val iconLoader: AppIconLoader,
    private val onLaunch: (LauncherApp) -> Unit,
    private val onOrderChanged: (List<LauncherApp>) -> Unit
) {

    private val density =
        activity.resources.displayMetrics.density

    private fun dp(value: Int) = (value * density).toInt()

    private val backgroundColor = Color.rgb(12, 19, 34)

    val root = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(backgroundColor)
        setPadding(dp(20), dp(28), dp(20), dp(8))
    }

    private val adapter = AppAdapter(
        iconLoader,
        onLaunch,
        onOrderChanged
    ).apply {
        setDensity(density)
        submitApps(apps)
    }

    private val dock = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(dp(8), dp(9), dp(8), dp(9))
        background = roundedBackground(0x25FFFFFF, 28)
    }

    init {
        createHeader()
        createGrid()
        createDock()
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), 0x28FFFFFF)
        }
    }

    private fun createHeader() {

        val greeting = TextView(activity).apply {
            text = "Good afternoon"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        root.addView(
            greeting,
            LinearLayout.LayoutParams(-1, -2)
        )

        val subtitle = TextView(activity).apply {
            text = "Your apps"
            textSize = 15f
            setTextColor(0xFFADB9CE.toInt())
        }

        root.addView(
            subtitle,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(5)
            }
        )
    }

    private fun createGrid() {

        val recycler = RecyclerView(activity).apply {

            layoutManager = GridLayoutManager(activity, 4)

            setHasFixedSize(true)
            itemViewCacheSize = 12
            setItemViewCacheSize(12)
            setItemAnimator(null)

            overScrollMode = View.OVER_SCROLL_NEVER

            clipToPadding = false

            setPadding(0, dp(26), 0, dp(20))

            adapter = this@HomeScreen.adapter
        }

        val dragHelper = ItemTouchHelper(
            AppDragController(adapter)
        )

        dragHelper.attachToRecyclerView(recycler)

        root.addView(
            recycler,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )
    }

    private fun createDock() {

        val dockApps = apps.take(4)

        dockApps.forEach { app ->

            val frame = FrameLayout(activity)

            val icon = ImageView(activity).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(5), dp(5), dp(5), dp(5))
            }

            frame.addView(
                icon,
                FrameLayout.LayoutParams(
                    dp(52),
                    dp(52),
                    Gravity.CENTER
                )
            )

            frame.setOnClickListener {
                onLaunch(app)
            }

            dock.addView(
                frame,
                LinearLayout.LayoutParams(
                    0,
                    dp(56),
                    1f
                )
            )

            iconLoader.load(app, icon)
        }

        root.addView(
            dock,
            LinearLayout.LayoutParams(
                -1,
                dp(74)
            ).apply {
                bottomMargin = dp(5)
            }
        )
    }
}
