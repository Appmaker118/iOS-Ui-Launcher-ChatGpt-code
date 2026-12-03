
package com.liquidglass.launcher.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView

import com.liquidglass.launcher.launcher.LauncherApp

import java.util.concurrent.Executors

class AppIconLoader(context: Context) {

    private val density = context.resources.displayMetrics.density

    private val iconSize = (64 * density).toInt()

    private val executor = Executors.newFixedThreadPool(2)

    private val mainHandler = Handler(Looper.getMainLooper())

    private val cache = object : LruCache<String, Bitmap>(8192) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }
    }

    fun load(app: LauncherApp, target: ImageView) {

        target.tag = app.key

        val cached = synchronized(cache) {
            cache.get(app.key)
        }

        if (cached != null) {
            target.setImageBitmap(cached)
            return
        }

        executor.execute {

            val bitmap = try {

                val drawable = app.info.getIcon(0)

                val result = Bitmap.createBitmap(
                    iconSize,
                    iconSize,
                    Bitmap.Config.ARGB_8888
                )

                val canvas = Canvas(result)

                drawable.setBounds(
                    0,
                    0,
                    iconSize,
                    iconSize
                )

                drawable.draw(canvas)

                synchronized(cache) {
                    cache.put(app.key, result)
                }

                result

            } catch (_: Exception) {
                null
            }

            mainHandler.post {
                if (target.tag == app.key && bitmap != null) {
                    target.setImageBitmap(bitmap)
                }
            }
        }
    }

    fun shutdown() {
        executor.shutdownNow()
    }
}
