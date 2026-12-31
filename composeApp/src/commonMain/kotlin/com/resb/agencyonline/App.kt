package com.resb.agencyonline

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.resb.agencyonline.presentation.navigation.AppNavigator
import com.resb.agencyonline.presentation.navigation.AppDestination
import com.resb.agencyonline.presentation.ui.screens.MainScreen
import com.resb.agencyonline.presentation.ui.screens.LoginScreen
import com.resb.agencyonline.presentation.ui.screens.SplashScreen
import com.resb.agencyonline.presentation.ui.screens.auth.RegistrationScreen
import com.resb.agencyonline.data.repository.LocalRepository
import com.arkivanov.decompose.router.stack.replaceCurrent

@Composable
fun App() {
    val localRepository: LocalRepository = org.koin.compose.koinInject()
    val appNavigator = remember {
        AppNavigator(DefaultComponentContext(LifecycleRegistry()))
    }
    val childStack by appNavigator.childStack.subscribeAsState()

    MaterialTheme {
        when (val child = childStack.active.instance) {
            is AppNavigator.SplashComponent -> SplashScreen(navigator = appNavigator)
            is AppNavigator.LoginComponent -> LoginScreen(navigator = appNavigator)
            is AppNavigator.RegistrationComponent -> RegistrationScreen(
                onBack = { appNavigator.router.pop() },
            )
            is AppNavigator.MainComponent -> MainScreen(
                appNavigator = child,
                onLogout = {
                    localRepository.clearSession()
                    appNavigator.router.replaceCurrent(AppDestination.Login)
                },
            )
        }
    }
}
