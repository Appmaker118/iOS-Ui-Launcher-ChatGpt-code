
package com.liquidglass.launcher.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle

import com.liquidglass.launcher.storage.LauncherPreferences

data class LauncherApp(
    val label: String,
    val component: ComponentName,
    val user: UserHandle,
    val info: LauncherActivityInfo
) {
    val key: String
        get() = component.flattenToString() + "_" + user.hashCode()
}

class AppRepository(context: Context) {

    private val launcherApps =
        context.getSystemService(LauncherApps::class.java)

    private val preferences = LauncherPreferences(context)

    fun getApps(): List<LauncherApp> {

        val apps = launcherApps
            .getActivityList(null, Process.myUserHandle())
            .map { info ->
                LauncherApp(
                    label = info.label.toString(),
                    component = info.componentName,
                    user = info.user,
                    info = info
                )
            }

        val savedOrder = preferences.getAppOrder()
        val positions = savedOrder.withIndex()
            .associate { it.value to it.index }

        return apps.sortedWith(
            compareBy<LauncherApp> {
                positions[it.key] ?: Int.MAX_VALUE
            }.thenBy {
                it.label.lowercase()
            }
        )
    }

    fun saveOrder(apps: List<LauncherApp>) {
        preferences.saveAppOrder(apps.map { it.key })
    }
}
