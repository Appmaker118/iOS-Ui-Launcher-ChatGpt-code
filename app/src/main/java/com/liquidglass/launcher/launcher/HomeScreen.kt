
package com.liquidglass.launcher.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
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

    private lateinit var adapter: AppAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var dock: LinearLayout

    private val density = context.resources.displayMetrics.density

    private fun dp(value: Int): Int {
        return (value * density).toInt()
    }

    fun createView(): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 245, 245))
            setPadding(dp(20), dp(28), dp(20), dp(12))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val heading = TextView(context).apply {
            text = "Good day"
            textSize = 30f
            setTextColor(Color.rgb(25, 25, 25))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        val subtitle = TextView(context).apply {
            text = "Your apps, beautifully organized."
            textSize = 14f
            setTextColor(Color.rgb(110, 110, 110))
            setPadding(0, dp(5), 0, dp(18))
        }

        recyclerView = RecyclerView(context).apply {
            layoutManager = GridLayoutManager(context, 4)
            setHasFixedSize(true)
            setItemViewCacheSize(12)
            setItemAnimator(null)
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
        }

        adapter = AppAdapter(
            iconLoader = iconLoader,
            onAppClick = onAppClick
        )

        adapter.setDensity(density)
        recyclerView.adapter = adapter

        val dragCallback = AppDragController { updatedApps ->
            onAppOrderChanged(updatedApps)
            updateDock(updatedApps)
        }

        ItemTouchHelper(dragCallback).attachToRecyclerView(recyclerView)

        val recyclerParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        root.addView(heading)
        root.addView(subtitle)
        root.addView(recyclerView, recyclerParams)

        dock = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(225, 225, 225))
            setPadding(dp(8), dp(10), dp(8), dp(10))
        }

        val dockParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(76)
        ).apply {
            topMargin = dp(12)
        }

        root.addView(dock, dockParams)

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
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(8), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    1f
                )
                setOnClickListener {
                    onAppClick(app)
                }
            }

            val icon = android.widget.ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(42),
                    dp(42)
                )
                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            }

            iconLoader.load(app, icon)

            val label = TextView(context).apply {
                text = app.label
                textSize = 10f
                setTextColor(Color.rgb(45, 45, 45))
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(0, dp(3), 0, 0)
            }

            item.addView(icon)
            item.addView(label)
            dock.addView(item)
        }
    }
}
