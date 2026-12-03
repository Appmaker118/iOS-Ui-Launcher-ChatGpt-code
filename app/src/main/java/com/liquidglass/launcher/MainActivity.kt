
package com.liquidglass.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.os.Process
import android.os.UserHandle
import android.util.LruCache

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


data class LaunchableApp(
    val label: String,
    val componentName: ComponentName,
    val user: UserHandle,
    val activityInfo: LauncherActivityInfo
) {
    val key: String
        get() = componentName.flattenToString() + "_" + user.hashCode()
}


// Cache converted icons to avoid repeatedly decoding them.
private object AppIconCache {
    val cache = LruCache<String, ImageBitmap>(96)
}


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                LauncherScreen()
            }
        }
    }
}


// Convert a drawable into an image.
private fun drawableToBitmap(
    drawable: android.graphics.drawable.Drawable
): ImageBitmap {

    val width = drawable.intrinsicWidth.coerceAtLeast(1)
    val height = drawable.intrinsicHeight.coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(
        width,
        height,
        Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)

    drawable.setBounds(0, 0, width, height)
    drawable.draw(canvas)

    return bitmap.asImageBitmap()
}


// Load app information without loading every icon.
private fun loadInstalledApps(
    context: Context
): List<LaunchableApp> {

    val launcherApps =
        context.getSystemService(LauncherApps::class.java)

    return launcherApps
        .getActivityList(null, Process.myUserHandle())
        .map { info ->
            LaunchableApp(
                label = info.label.toString(),
                componentName = info.componentName,
                user = info.user,
                activityInfo = info
            )
        }
        .sortedBy { it.label.lowercase() }
}


// Load an individual icon in the background.
private fun loadAppIcon(
    app: LaunchableApp
): ImageBitmap? {

    AppIconCache.cache.get(app.key)?.let {
        return it
    }

    return try {

        val bitmap = drawableToBitmap(
            app.activityInfo.getIcon(0)
        )

        AppIconCache.cache.put(app.key, bitmap)

        bitmap

    } catch (_: Exception) {
        null
    }
}


@Composable
fun AppIcon(
    app: LaunchableApp,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val icon by produceState<ImageBitmap?>(
        initialValue = AppIconCache.cache.get(app.key),
        key1 = app.key
    ) {

        if (value == null) {
            value = withContext(Dispatchers.IO) {
                loadAppIcon(app)
            }
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {

        if (icon != null) {

            Image(
                bitmap = icon!!,
                contentDescription = app.label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )

        } else {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            )
        }
    }
}


@Composable
fun LauncherScreen() {

    val context = LocalContext.current

    val apps by produceState<List<LaunchableApp>>(
        initialValue = emptyList()
    ) {

        value = withContext(Dispatchers.IO) {
            loadInstalledApps(context)
        }
    }

    val launcherApps = remember {
        context.getSystemService(LauncherApps::class.java)
    }

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF17233C),
            Color(0xFF101827),
            Color(0xFF080D18)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp)
        ) {

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Good afternoon",
                color = Color.White,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Your apps",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp)
            ) {

                Text(
                    text = "Search",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                items(
                    items = apps,
                    key = { it.key },
                    contentType = { "app" }
                ) { app ->

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                try {
                                    launcherApps.startMainActivity(
                                        app.componentName,
                                        app.user,
                                        null,
                                        null
                                    )
                                } catch (_: Exception) {
                                }
                            }
                    ) {

                        AppIcon(
                            app = app,
                            modifier = Modifier.size(53.dp)
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = 0.13f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.20f),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(vertical = 12.dp, horizontal = 8.dp),

                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                apps.take(4).forEach { app ->

                    Box(
                        modifier = Modifier
                            .size(55.dp)
                            .clip(CircleShape)
                            .clickable {

                                try {
                                    launcherApps.startMainActivity(
                                        app.componentName,
                                        app.user,
                                        null,
                                        null
                                    )
                                } catch (_: Exception) {
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        AppIcon(
                            app = app,
                            modifier = Modifier.size(43.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
