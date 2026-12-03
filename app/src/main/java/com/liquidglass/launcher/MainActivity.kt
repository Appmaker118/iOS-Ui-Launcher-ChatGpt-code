package com.liquidglass.launcher

import android.content.ComponentName
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.os.Process

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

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

import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale

import android.graphics.drawable.Drawable
import android.os.UserHandle


data class LaunchableApp(
    val label: String,
    val componentName: ComponentName,
    val user: UserHandle,
    val icon: ImageBitmap
)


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


private fun Drawable.toImageBitmap(): ImageBitmap {

    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(
        width,
        height,
        Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(bitmap)

    setBounds(0, 0, width, height)
    draw(canvas)

    return bitmap.asImageBitmap()
}


private fun loadInstalledApps(
    context: android.content.Context
): List<LaunchableApp> {

    val launcherApps =
        context.getSystemService(LauncherApps::class.java)

    return launcherApps
        .getActivityList(null, Process.myUserHandle())
        .mapNotNull { info ->

            try {

                LaunchableApp(
                    label = info.label.toString(),
                    componentName = info.componentName,
                    user = info.user,
                    icon = info.getIcon(0).toImageBitmap()
                )

            } catch (_: Exception) {
                null
            }

        }
        .sortedBy { it.label.lowercase() }
}


@Composable
fun LauncherScreen() {

    val context = LocalContext.current

    val apps = remember {
        loadInstalledApps(context)
    }

    val launcherApps =
        remember {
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
                contentPadding = PaddingValues(
                    bottom = 20.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                items(
                    items = apps,
                    key = { it.componentName.flattenToString() }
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

                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(53.dp),
                            contentScale = ContentScale.Fit
                        )

                        Spacer(
                            modifier = Modifier.height(7.dp)
                        )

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

                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier.size(43.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
