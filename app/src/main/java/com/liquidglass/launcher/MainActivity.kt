
package com.liquidglass.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager

import androidx.core.view.WindowCompat

import com.liquidglass.launcher.icons.AppIconLoader
import com.liquidglass.launcher.launcher.AppRepository
import com.liquidglass.launcher.launcher.HomeScreen
import com.liquidglass.launcher.onboarding.WelcomeScreen
import com.liquidglass.launcher.storage.LauncherPreferences

import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var preferences: LauncherPreferences

    private lateinit var repository: AppRepository

    private lateinit var iconLoader: AppIconLoader

    private val executor = Executors.newSingleThreadExecutor()

    private val homeRoleRequest = 1001

    private var isShowingHome = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(
            window,
            true
        )

        window.statusBarColor = android.graphics.Color.rgb(12, 19, 34)
        window.navigationBarColor = android.graphics.Color.rgb(12, 19, 34)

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

        isShowingHome = false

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

            startActivityForResult(
                intent,
                homeRoleRequest
            )
        }
    }

    @Deprecated("Deprecated by Android API; retained for compatibility")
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

        isShowingHome = true

        executor.execute {

            val apps = try {
                repository.getApps()
            } catch (_: Exception) {
                emptyList()
            }

            runOnUiThread {

                if (isFinishing || isDestroyed) return@runOnUiThread

                val home = HomeScreen(
                    activity = this,
                    apps = apps,
                    iconLoader = iconLoader,
                    onLaunch = { app ->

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
                    },
                    onOrderChanged = { reorderedApps ->
                        repository.saveOrder(reorderedApps)
                    }
                )

                setContentView(home.root)
            }
        }
    }

    override fun onDestroy() {

        executor.shutdownNow()
        iconLoader.shutdown()

        super.onDestroy()
    }
}
