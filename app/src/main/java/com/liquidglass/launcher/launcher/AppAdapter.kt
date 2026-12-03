
package com.liquidglass.launcher.launcher

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

import com.liquidglass.launcher.icons.AppIconLoader

import java.util.Collections

class AppAdapter(
    private val iconLoader: AppIconLoader,
    private val onLaunch: (LauncherApp) -> Unit,
    private val onOrderChanged: (List<LauncherApp>) -> Unit
) : RecyclerView.Adapter<AppAdapter.AppHolder>() {

    private val apps = ArrayList<LauncherApp>()

    private fun dp(value: Int): Int {
        return (value * iconDensity).toInt()
    }

    private var iconDensity = 1f

    fun setDensity(density: Float) {
        iconDensity = density
    }

    class AppHolder(
        val container: LinearLayout,
        val icon: ImageView,
        val label: TextView
    ) : RecyclerView.ViewHolder(container)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AppHolder {

        val container = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }

        val icon = ImageView(parent.context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        container.addView(
            icon,
            LinearLayout.LayoutParams(dp(53), dp(53))
        )

        val label = TextView(parent.context).apply {
            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            typeface = Typeface.create(
                "sans-serif",
                Typeface.NORMAL
            )
        }

        container.addView(
            label,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(6)
            }
        )

        return AppHolder(container, icon, label)
    }

    private fun dp(value: Int, parent: ViewGroup? = null): Int {
        return (value * (parent?.resources?.displayMetrics?.density
            ?: iconDensity)).toInt()
    }

    override fun onBindViewHolder(holder: AppHolder, position: Int) {

        val app = apps[position]

        holder.label.text = app.label

        holder.icon.setImageDrawable(null)
        iconLoader.load(app, holder.icon)

        holder.container.setOnClickListener {
            onLaunch(app)
        }

        holder.container.alpha = 1f
        holder.container.scaleX = 1f
        holder.container.scaleY = 1f
    }

    override fun getItemCount() = apps.size

    override fun getItemId(position: Int): Long {
        return apps[position].key.hashCode().toLong()
    }

    init {
        setHasStableIds(true)
    }

    fun submitApps(newApps: List<LauncherApp>) {
        apps.clear()
        apps.addAll(newApps)
        notifyDataSetChanged()
    }

    fun moveItem(from: Int, to: Int) {

        if (from !in apps.indices || to !in apps.indices) return

        Collections.swap(apps, from, to)

        notifyItemMoved(from, to)

        onOrderChanged(apps.toList())
    }

    fun getApps(): List<LauncherApp> = apps.toList()
}
