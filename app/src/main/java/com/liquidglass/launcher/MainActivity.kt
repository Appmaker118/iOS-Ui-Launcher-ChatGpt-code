
package com.liquidglass.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.os.Bundle

import androidx.core.view.WindowCompat

import com.liquidglass.launcher.icons.AppIconLoader
import com.liquidglass.launcher.launcher.AppRepository
import com.liquidglass.launcher.launcher.HomeScreen
import com.liquidglass.launcher.launcher.LauncherApp
import com.liquidglass.launcher.onboarding.WelcomeScreen
import com.liquidglass.launcher.storage.LauncherPreferences

import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var preferences: LauncherPreferences
    private lateinit var repository: AppRepository
    private lateinit var iconLoader: AppIconLoader

    private val executor = Executors.newSingleThreadExecutor()

    private val homeRoleRequest = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        window.statusBarColor = Color.rgb(12, 19, 34)
        window.navigationBarColor = Color.rgb(12, 19, 34)

        preferences = LauncherPreferences(this)
        repository = AppRepository(this)
        iconLoader = AppIconLoader(this)

        if (preferences.isSetupComplete() && isDefaultHome()) {
            showHome()
        } else {
            showWelcome()
        }
    }

    private fun isDefaultHome(): Boolean {
        val roleManager = getSystemService(RoleManager::class.java)

        return roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
            roleManager.isRoleHeld(RoleManager.ROLE_HOME)
    }

    private fun showWelcome() {
        val welcome = WelcomeScreen(
            activity = this,
            alreadyDefault = isDefaultHome(),
            onContinue = {
                continueSetup()
            }
        )

        setContentView(welcome.root)
    }

    private fun continueSetup() {
        if (isDefaultHome()) {
            preferences.setSetupComplete(true)
            showHome()
            return
        }

        val roleManager = getSystemService(RoleManager::class.java)

        if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            val intent = roleManager.createRequestRoleIntent(
                RoleManager.ROLE_HOME
            )

            startActivityForResult(intent, homeRoleRequest)
        }
    }

    @Deprecated("Required for this activity result implementation")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == homeRoleRequest) {
            if (isDefaultHome()) {
                preferences.setSetupComplete(true)
                showHome()
            } else {
                showWelcome()
            }
        }
    }

    private fun showHome() {

        executor.execute {

            val apps: List<LauncherApp> = try {
                repository.getApps()
            } catch (_: Exception) {
                emptyList()
            }

            runOnUiThread {

                if (isFinishing || isDestroyed) return@runOnUiThread

                val home = HomeScreen(
                    context = this,
                    iconLoader = iconLoader,

                    onAppOrderChanged = { reorderedApps ->
                        repository.saveOrder(reorderedApps)
                    },

                    onAppClick = { app ->
                        launchApp(app)
                    }
                )

                setContentView(home.createView())
                home.submitApps(apps)
            }
        }
    }

    private fun launchApp(app: LauncherApp) {
        try {
            val launcherApps =
                getSystemService(
                    android.content.pm.LauncherApps::class.java
                )

            launcherApps.startMainActivity(
                app.component,
                app.user,
                null,
                null
            )
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        iconLoader.shutdown()
        super.onDestroy()
    }
}
