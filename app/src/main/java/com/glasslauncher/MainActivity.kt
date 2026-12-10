package com.glasslauncher

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.glasslauncher.system.AppWidgetHostManager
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
        // Smooth home-return transition on Android 14/15/16+ (API 34+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                OVERRIDE_TRANSITION_OPEN,
                R.anim.home_enter,
                android.R.anim.fade_out,
                Color.TRANSPARENT
            )
        }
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
        appWidgetHostManager.startListening()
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
