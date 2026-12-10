package com.glasslauncher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.glasslauncher.system.AppWidgetHostManager
import com.glasslauncher.system.GestureNavContractHandler
import com.glasslauncher.system.ParallaxSensorController
import com.glasslauncher.ui.home.HomeScreen
import com.glasslauncher.ui.home.HomeViewModel
import com.glasslauncher.ui.theme.GlassLauncherTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    @Inject
    lateinit var parallaxController: ParallaxSensorController

    @Inject
    lateinit var appWidgetHostManager: AppWidgetHostManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Never show Android 14+ system splash screen logo on a home launcher
        splashScreen.setOnExitAnimationListener { it.remove() }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        if (intent?.getBooleanExtra("replay_onboarding", false) == true) {
            viewModel.requestOnboardingPreview()
        }
        setContent {
            GlassLauncherTheme {
                HomeScreen(
                    viewModel = viewModel,
                    parallaxController = parallaxController,
                    appWidgetHostManager = appWidgetHostManager
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Respond immediately to Android's GestureNavContract so app-close morphs straight into the home icon
        GestureNavContractHandler.handleIntent(intent, window.decorView)
        // Swiping up on the Android Home gesture pill while inside the drawer closes it smoothly & hides IME
        hideKeyboard()
        if (intent.getBooleanExtra("replay_onboarding", false)) {
            viewModel.requestOnboardingPreview()
        } else {
            viewModel.onHomeGestureTriggered()
        }
    }

    override fun onStart() {
        super.onStart()
        // Post widget IPC slightly after frame 0 so app-return never stalls on AppWidgetService
        window.decorView.post { appWidgetHostManager.startListening() }
    }

    override fun onResume() {
        super.onResume()
        parallaxController.start()
        hideKeyboard()
        // Defer non-critical context queries slightly so frame 0 on app-exit renders with zero delay
        window.decorView.postDelayed({ viewModel.refreshContextSignals() }, 180L)
    }

    private fun hideKeyboard() {
        currentFocus?.clearFocus()
        WindowInsetsControllerCompat(window, window.decorView)
            .hide(WindowInsetsCompat.Type.ime())
    }

    override fun onPause() {
        // Immediately stop gyroscope listener to save battery when not on Home
        parallaxController.stop()
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        appWidgetHostManager.stopListening()
    }
}
