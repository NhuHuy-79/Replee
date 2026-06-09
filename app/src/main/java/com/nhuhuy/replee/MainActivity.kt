package com.nhuhuy.replee

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.nhuhuy.replee.core.common.di.ScopeHolder
import com.nhuhuy.replee.core.design_system.theme.DynamicRepleeTheme
import com.nhuhuy.replee.core.model.settings.ThemeMode
import com.nhuhuy.replee.core.presentation.ObserveEffect
import com.nhuhuy.replee.core.presentation.navigator.Authentication
import com.nhuhuy.replee.core.presentation.navigator.Home
import com.nhuhuy.replee.core.presentation.navigator.Navigator
import com.nhuhuy.replee.core.presentation.navigator.NavigatorEvent
import com.nhuhuy.replee.deeplink.DeepLinkDispatcher
import com.nhuhuy.replee.deeplink.DeepLinkResult
import com.nhuhuy.replee.feature_chat.utils.toPrimaryColor
import com.nhuhuy.replee.navigation.MainGraph
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val deepLinkDispatcher by lazy { DeepLinkDispatcher() }

    @Inject
    lateinit var scopeHolder: ScopeHolder

    @Inject
    lateinit var navigator: Navigator
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT
            )
        )
        splashScreen.setKeepOnScreenCondition {
            viewModel.state.value.showSplashScreen
        }
        handleIntent(intent = intent)
        setContent {
            val state: MainState by viewModel.state.collectAsStateWithLifecycle()
            val appTheme: Boolean = when (state.themeMode) {
                ThemeMode.DEFAULT -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            LaunchedEffect(appTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (!appTheme) {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (!appTheme) {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    }
                )
            }

            DynamicRepleeTheme(
                seedColor = state.dynamicColor.toPrimaryColor(),
                isDark = appTheme
            ) {
                MainGraph(
                    scopeHolder = scopeHolder,
                    backStack = rememberNavigationState(
                        uid = state.currentUserId,
                        isLogged = state.currentUserId != null
                    )
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.dataString
        Timber.tag("DeepLinkDispatcher").d("MainActivity: handleIntent raw URI: $uri")
        if (uri != null) {
            deepLinkDispatcher.submitIntent(uri)
        }
    }

    @Composable
    fun rememberNavigationState(
        uid: String?,
        isLogged: Boolean,
    ): NavBackStack<NavKey> {
        val startDestination = remember(uid) {
            uid?.let { Home(it) }
                ?: Authentication.Login
        }
        val backStack = rememberNavBackStack(startDestination)
        ObserveEffect(deepLinkDispatcher.uriData) { uri ->
            if (uri != null) {
                Timber.tag("DeepLinkDispatcher").d("MainGraph: Received URI: $uri")
                deepLinkDispatcher.dispatchEvent(
                    isLogged = isLogged,
                    uri = uri,
                    currentList = backStack.toList()
                )
            }
        }

        ObserveEffect(deepLinkDispatcher.event) { result ->
            Timber.tag("DeepLinkDispatcher").d("DeepLinkDispatcher: $result")
            result?.let {
                when (result) {
                    is DeepLinkResult.Fallback -> {
                        backStack.clear()
                        backStack.add(result.navKey)
                    }

                    is DeepLinkResult.NeedSyntheticBackStack -> {
                        backStack.clear()
                        backStack.addAll(result.backstack)
                    }

                    is DeepLinkResult.Success -> {
                        backStack.add(result.destination)
                    }
                }
            }
            deepLinkDispatcher.release()
        }

        ObserveEffect(navigator.navigationEvent) { event ->
            when (event) {
                NavigatorEvent.NavigateBack -> backStack.removeLastOrNull()
                is NavigatorEvent.NavigateTo -> {
                    backStack.add(event.destination)
                    backStack.removeIf { key ->
                        event.clearBackStack && key != event.destination
                    }
                }

                is NavigatorEvent.ReplaceWithDestination -> {
                    backStack.removeLastOrNull()
                    backStack.add(event.destination)
                }
            }

        }

        return backStack
    }
}