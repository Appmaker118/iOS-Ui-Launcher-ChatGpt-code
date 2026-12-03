
package com.liquidglass.launcher.storage

import android.content.Context

class LauncherPreferences(context: Context) {

    private val preferences = context.getSharedPreferences(
        "liquid_glass_launcher",
        Context.MODE_PRIVATE
    )

    fun isSetupComplete(): Boolean {
        return preferences.getBoolean("setup_complete", false)
    }

    fun setSetupComplete(value: Boolean) {
        preferences.edit()
            .putBoolean("setup_complete", value)
            .apply()
    }

    fun saveAppOrder(keys: List<String>) {
        preferences.edit()
            .putString("app_order", keys.joinToString("\n"))
            .apply()
    }

    fun getAppOrder(): List<String> {
        return preferences.getString("app_order", "")
            .orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }
    }
}
