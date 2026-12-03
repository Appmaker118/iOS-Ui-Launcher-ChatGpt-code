
package com.liquidglass.launcher.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

import com.liquidglass.launcher.icons.AppIconLoader

class HomeScreen(
    private val context: Context,
    private val iconLoader: AppIconLoader,
    private val onAppOrderChanged: (List<LauncherApp>) -> Unit,
    private val onAppClick: (LauncherApp) -> Unit
) {

    private val density =
        context.resources.displayMetrics.density

    private fun dp(value: Int): Int =
        (value * density).toInt()

    private lateinit var adapter: AppAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var dock: LinearLayout

    private val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.rgb(12, 19, 34))
        setPadding(dp(20), dp(28), dp(20), dp(12))
    }

    fun createView(): View {

        val heading = TextView(context).apply {
            text = "Good afternoon"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        val subtitle = TextView(context).apply {
            text = "Your apps"
            textSize = 15f
            setTextColor(0xFFADB9CE.toInt())
            setPadding(0, dp(5), 0, dp(12))
        }

        root.addView(heading)
        root.addView(subtitle)

        adapter = AppAdapter(
            iconLoader = iconLoader,
            onLaunch = onAppClick,
            onOrderChanged = onAppOrderChanged
        )

        adapter.setDensity(density)

        recyclerView = RecyclerView(context).apply {
            layoutManager = GridLayoutManager(context, 4)
            setHasFixedSize(true)
            setItemViewCacheSize(12)
            setItemAnimator(null)
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
            setPadding(0, dp(15), 0, dp(15))
            this.adapter = this@HomeScreen.adapter
        }

        val dragHelper = ItemTouchHelper(
            AppDragController(adapter)
        )

        dragHelper.attachToRecyclerView(recyclerView)

        root.addView(
            recyclerView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        dock = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(9), dp(8), dp(9))
            background = GradientDrawable().apply {
                setColor(0x30FFFFFF)
                cornerRadius = dp(25).toFloat()
                setStroke(dp(1), 0x35FFFFFF)
            }
        }

        root.addView(
            dock,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(76)
            )
        )

        return root
    }

    fun submitApps(apps: List<LauncherApp>) {
        adapter.submitApps(apps)
        updateDock(apps)
    }

    private fun updateDock(apps: List<LauncherApp>) {

        if (!::dock.isInitialized) return

        dock.removeAllViews()

        apps.take(4).forEach { app ->

            val frame = FrameLayout(context)

            val icon = ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            frame.addView(
                icon,
                FrameLayout.LayoutParams(
                    dp(48),
                    dp(48),
                    Gravity.CENTER
                )
            )

            iconLoader.load(app, icon)

            frame.setOnClickListener {
                onAppClick(app)
            }

            dock.addView(
                frame,
                LinearLayout.LayoutParams(
                    0,
                    dp(56),
                    1f
                )
            )
        }
    }
}
