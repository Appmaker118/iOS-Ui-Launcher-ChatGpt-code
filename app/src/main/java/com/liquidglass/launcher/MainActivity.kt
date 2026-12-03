
package com.liquidglass.launcher

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.util.LruCache
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

import java.util.concurrent.Executors
import kotlin.math.roundToInt


data class LauncherApp(
    val label: String,
    val component: ComponentName,
    val user: UserHandle,
    val info: android.content.pm.LauncherActivityInfo
) {
    val key: String
        get() = component.flattenToString() + "_" + user.hashCode()
}


class MainActivity : Activity() {

    private lateinit var launcherApps: LauncherApps
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AppAdapter
    private lateinit var dock: LinearLayout

    private val mainHandler = Handler(Looper.getMainLooper())

    private val loader = Executors.newFixedThreadPool(2)

    private val iconCache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 8 / 1024).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount / 1024
        }
    }

    private val backgroundColor = Color.rgb(14, 20, 35)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        launcherApps = getSystemService(LauncherApps::class.java)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        createInterface()
        loadApps()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).roundToInt()
    }

    private fun createInterface() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
            setPadding(dp(18), dp(22), dp(18), dp(8))
        }

        val greeting = TextView(this).apply {
            text = "Good afternoon"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
        }

        root.addView(
            greeting,
            LinearLayout.LayoutParams(
                -1,
                -2
            )
        )

        val subtitle = TextView(this).apply {
            text = "Your apps"
            textSize = 15f
            setTextColor(0xFFAAB4C8.toInt())
        }

        root.addView(
            subtitle,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                topMargin = dp(5)
            }
        )

        val search = TextView(this).apply {
            text = "Search"
            textSize = 15f
            setTextColor(0xFFBBC5D5.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), 0)
            background = roundedBackground(
                0x22FFFFFF,
                24
            )
        }

        root.addView(
            search,
            LinearLayout.LayoutParams(
                -1,
                dp(52)
            ).apply {
                topMargin = dp(22)
            }
        )

        recyclerView = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(
                this@MainActivity,
                4
            )

            setHasFixedSize(true)
            itemViewCacheSize = 16
            setItemAnimator(null)
            overScrollMode = View.OVER_SCROLL_NEVER

            setPadding(0, dp(18), 0, dp(12))
            clipToPadding = false
        }

        adapter = AppAdapter(
            context = this,
            iconCache = iconCache,
            loader = loader,
            mainHandler = mainHandler,
            onAppClick = { app ->
                launchApp(app)
            }
        )

        recyclerView.adapter = adapter

        root.addView(
            recyclerView,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(9), dp(8), dp(9))
            background = roundedBackground(
                0x22FFFFFF,
                30
            )
        }

        root.addView(
            dock,
            LinearLayout.LayoutParams(
                -1,
                dp(78)
            ).apply {
                bottomMargin = dp(4)
            }
        )

        setContentView(root)
    }

    private fun roundedBackground(
        color: Int,
        radius: Int
    ): android.graphics.drawable.Drawable {

        return android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(
                dp(1),
                0x25FFFFFF
            )
        }
    }

    private fun loadApps() {

        loader.execute {

            val apps = try {

                launcherApps
                    .getActivityList(
                        null,
                        Process.myUserHandle()
                    )
                    .map { info ->

                        LauncherApp(
                            label = info.label.toString(),
                            component = info.componentName,
                            user = info.user,
                            info = info
                        )
                    }
                    .sortedBy {
                        it.label.lowercase()
                    }

            } catch (_: Exception) {
                emptyList()
            }

            mainHandler.post {

                adapter.submitList(apps)
                updateDock(apps)
            }
        }
    }

    private fun launchApp(app: LauncherApp) {

        try {
            launcherApps.startMainActivity(
                app.component,
                app.user,
                null,
                null
            )
        } catch (_: Exception) {
        }
    }

    private fun updateDock(apps: List<LauncherApp>) {

        dock.removeAllViews()

        apps.take(4).forEach { app ->

            val frame = FrameLayout(this)

            val icon = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(5), dp(5), dp(5), dp(5))
            }

            frame.addView(
                icon,
                FrameLayout.LayoutParams(
                    dp(54),
                    dp(54),
                    Gravity.CENTER
                )
            )

            frame.setOnClickListener {
                launchApp(app)
            }

            dock.addView(
                frame,
                LinearLayout.LayoutParams(
                    0,
                    dp(58),
                    1f
                )
            )

            loadIcon(app) { bitmap ->
                icon.setImageBitmap(bitmap)
            }
        }
    }

    private fun loadIcon(
        app: LauncherApp,
        callback: (Bitmap?) -> Unit
    ) {

        val cached = iconCache.get(app.key)

        if (cached != null) {
            callback(cached)
            return
        }

        loader.execute {

            val bitmap = try {

                val drawable = app.info.getIcon(0)

                val size = dp(96)

                val output = Bitmap.createBitmap(
                    size,
                    size,
                    Bitmap.Config.ARGB_8888
                )

                val canvas = Canvas(output)

                drawable.setBounds(
                    0,
                    0,
                    size,
                    size
                )

                drawable.draw(canvas)

                output

            } catch (_: Exception) {
                null
            }

            if (bitmap != null) {
                synchronized(iconCache) {
                    iconCache.put(app.key, bitmap)
                }
            }

            mainHandler.post {
                callback(bitmap)
            }
        }
    }

    override fun onDestroy() {
        loader.shutdownNow()
        super.onDestroy()
    }
}


class AppAdapter(
    private val context: Context,
    private val iconCache: LruCache<String, Bitmap>,
    private val loader: java.util.concurrent.ExecutorService,
    private val mainHandler: Handler,
    private val onAppClick: (LauncherApp) -> Unit
) : RecyclerView.Adapter<AppAdapter.AppViewHolder>() {

    private val apps = ArrayList<LauncherApp>()

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density)
            .roundToInt()
    }

    class AppViewHolder(
        val container: LinearLayout,
        val icon: ImageView,
        val label: TextView
    ) : RecyclerView.ViewHolder(container)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AppViewHolder {

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(2),
                dp(3),
                dp(2),
                dp(3)
            )
        }

        val icon = ImageView(context).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        container.addView(
            icon,
            LinearLayout.LayoutParams(
                dp(53),
                dp(53)
            )
        )

        val label = TextView(context).apply {
            textSize = 11f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        container.addView(
            label,
            LinearLayout.LayoutParams(
                -1,
                -2
            ).apply {
                topMargin = dp(7)
            }
        )

        return AppViewHolder(
            container,
            icon,
            label
        )
    }

    override fun onBindViewHolder(
        holder: AppViewHolder,
        position: Int
    ) {

        val app = apps[position]

        holder.label.text = app.label
        holder.icon.setImageDrawable(null)

        holder.container.setOnClickListener {
            onAppClick(app)
        }

        val cached = iconCache.get(app.key)

        if (cached != null) {
            holder.icon.setImageBitmap(cached)
            return
        }

        val requestedKey = app.key

        holder.icon.tag = requestedKey

        loader.execute {

            val bitmap = try {

                val size = dp(96)

                val output = Bitmap.createBitmap(
                    size,
                    size,
                    Bitmap.Config.ARGB_8888
                )

                val canvas = Canvas(output)

                val drawable = app.info.getIcon(0)

                drawable.setBounds(
                    0,
                    0,
                    size,
                    size
                )

                drawable.draw(canvas)

                output

            } catch (_: Exception) {
                null
            }

            if (bitmap != null) {
                synchronized(iconCache) {
                    iconCache.put(requestedKey, bitmap)
                }
            }

            mainHandler.post {

                if (holder.icon.tag == requestedKey) {
                    if (bitmap != null) {
                        holder.icon.setImageBitmap(bitmap)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return apps.size
    }

    override fun getItemId(position: Int): Long {
        return apps[position].key.hashCode().toLong()
    }

    init {
        setHasStableIds(true)
    }

    fun submitList(newApps: List<LauncherApp>) {
        apps.clear()
        apps.addAll(newApps)
        notifyDataSetChanged()
    }
}
