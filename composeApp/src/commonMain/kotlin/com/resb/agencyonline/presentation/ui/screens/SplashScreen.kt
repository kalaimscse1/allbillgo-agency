package com.resb.agencyonline.presentation.ui.screens
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.resb.agencyonline.presentation.navigation.AppDestination
import com.resb.agencyonline.presentation.navigation.AppNavigator
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing
import com.resb.agencyonline.presentation.viewmodel.SplashViewModel
import androidx.compose.runtime.collectAsState
import com.arkivanov.decompose.router.stack.replaceCurrent
import org.jetbrains.compose.resources.painterResource
import allbillgo_agency.composeapp.generated.resources.Res
import allbillgo_agency.composeapp.generated.resources.allbillgo_logo

@Composable
fun SplashScreen(
    viewModel: SplashViewModel = org.koin.compose.koinInject(),
    navigator: AppNavigator,
) {
    val spacing = rememberResponsiveSpacing()

    // Observe view model state
    val navigationEvent by viewModel.navigationEvent.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Handle navigation based on state
    androidx.compose.runtime.LaunchedEffect(navigationEvent) {
        when (navigationEvent) {
            SplashViewModel.NavigationEvent.GoToDashboard -> {
                navigator.router.replaceCurrent(AppDestination.Main())
                viewModel.consumeNavigationEvent()
            }
            SplashViewModel.NavigationEvent.GoToLogin -> {
                navigator.router.replaceCurrent(AppDestination.Login())
                viewModel.consumeNavigationEvent()
            }
            is SplashViewModel.NavigationEvent.ShowError -> Unit
            null -> Unit
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.material3.MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.allbillgo_logo),
                    contentDescription = "AllbillGo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(110.dp)
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(spacing.xl))

                // Loading indicator
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    trackColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                    strokeWidth = 4.dp
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(spacing.lg))

                // Status text
                Text(
                    text = when (val event = navigationEvent) {
                        is SplashViewModel.NavigationEvent.ShowError -> "Error: ${event.message}"
                        else -> if (isLoading) "Initializing..." else "Starting..."
                    },
                    fontSize = 14.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(spacing.xl))

                // Version info
                Text(
                    text = "Version 1.0.0",
                    fontSize = 12.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
