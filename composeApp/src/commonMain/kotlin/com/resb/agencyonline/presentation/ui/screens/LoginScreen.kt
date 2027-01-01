package com.resb.agencyonline.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.router.stack.replaceCurrent
import com.resb.agencyonline.core.time.currentLocalDate
import com.resb.agencyonline.presentation.navigation.AppDestination
import com.resb.agencyonline.presentation.navigation.AppNavigator
import com.resb.agencyonline.presentation.viewmodel.LoginViewModel
import org.jetbrains.compose.resources.painterResource
import allbillgo_agency.composeapp.generated.resources.Res
import allbillgo_agency.composeapp.generated.resources.allbillgo_logo

private val LoginNavy = Color(0xFF0056B9)
private val LoginBlue = Color(0xFF0056B9)
private val LoginRed = Color(0xFFE41E26)
private val LoginFieldBorder = Color(0xFFD1D1D1)

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = org.koin.compose.koinInject(),
    navigator: AppNavigator,
) {
    val uiState by viewModel.state.collectAsState()
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isWide = screenWidth >= 900.dp
    val isCompact = screenWidth < 600.dp
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(viewModel) {
        email = viewModel.email
        username = viewModel.username
        password = viewModel.password
        rememberMe = viewModel.rememberMe
    }

    LaunchedEffect(uiState) {
        if (uiState is LoginViewModel.State.Success) {
            navigator.router.replaceCurrent(AppDestination.Main())
        }
    }

    val isFormValid = email.isNotBlank() && username.isNotBlank() && password.isNotBlank()
    fun handleLogin() {
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.email = email
        viewModel.username = username
        viewModel.password = password
        viewModel.rememberMe = rememberMe
        viewModel.login()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            if (isWide) {
                Row(Modifier.fillMaxSize()) {
                    LoginBrandPanel(Modifier.weight(1f).fillMaxHeight())
                    LoginFormPanel(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        email = email,
                        username = username,
                        password = password,
                        rememberMe = rememberMe,
                        showPassword = showPassword,
                        isFormValid = isFormValid,
                        uiState = uiState,
                        onEmailChange = {
                            email = it
                            viewModel.email = it
                            viewModel.clearError()
                        },
                        onUsernameChange = {
                            username = it
                            viewModel.username = it
                            viewModel.clearError()
                        },
                        onPasswordChange = {
                            password = it
                            viewModel.password = it
                            viewModel.clearError()
                        },
                        onRememberMeChange = {
                            rememberMe = it
                            viewModel.rememberMe = it
                        },
                        onTogglePassword = { showPassword = !showPassword },
                        onLogin = ::handleLogin,
                        onRegister = { navigator.router.push(AppDestination.Registration()) },
                        isCompact = false,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    LoginBrandPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        compact = true,
                    )
                    LoginFormPanel(
                        modifier = Modifier.fillMaxWidth(),
                        email = email,
                        username = username,
                        password = password,
                        rememberMe = rememberMe,
                        showPassword = showPassword,
                        isFormValid = isFormValid,
                        uiState = uiState,
                        onEmailChange = {
                            email = it
                            viewModel.email = it
                            viewModel.clearError()
                        },
                        onUsernameChange = {
                            username = it
                            viewModel.username = it
                            viewModel.clearError()
                        },
                        onPasswordChange = {
                            password = it
                            viewModel.password = it
                            viewModel.clearError()
                        },
                        onRememberMeChange = {
                            rememberMe = it
                            viewModel.rememberMe = it
                        },
                        onTogglePassword = { showPassword = !showPassword },
                        onLogin = ::handleLogin,
                        onRegister = { navigator.router.push(AppDestination.Registration()) },
                        isCompact = isCompact,
                        scrollContent = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginBrandPanel(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(Color(0xFF0056B9), Color(0xFF003B86)))),
    ) {
        // Red curve decoration
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, LoginRed.copy(alpha = 0.1f))
                    )
                )
        )
        if (!compact) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(0.82f)
                    .width(5.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                    .background(Brush.verticalGradient(listOf(LoginRed, Color(0xFFFF7378), LoginRed))),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 24.dp else 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BrandWordmark(compact = compact)
            Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
            Text(
                "Smart Billing | Faster Business",
                color = Color.White,
                fontSize = if (compact) 14.sp else 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(if (compact) 12.dp else 32.dp))
            if (compact) {
                Icon(
                    Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(72.dp),
                )
            } else {
                BusinessIllustration(Modifier.fillMaxWidth(0.78f))
            }
        }
    }
}

@Composable
private fun BrandWordmark(modifier: Modifier = Modifier, compact: Boolean = false) {
    Image(
        painter = painterResource(Res.drawable.allbillgo_logo),
        contentDescription = "AllbillGo",
        contentScale = ContentScale.Fit,
        modifier = modifier.fillMaxWidth().height(if (compact) 76.dp else 120.dp),
    )
}

@Composable
private fun BusinessIllustration(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(178.dp)
                .padding(end = 4.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(Color(0xFF0C3F91))
                .border(3.dp, Color(0xFFBDEBFF), RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF1687E8))
                    .padding(10.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Icon(Icons.Default.Analytics, null, tint = Color.White, modifier = Modifier.size(30.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().height(74.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    listOf(0.38f, 0.58f, 0.75f, 1f).forEach { bar ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(bar)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(Color.White.copy(alpha = 0.88f)),
                        )
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .padding(start = 6.dp, bottom = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Default.Print, null, tint = LoginBlue, modifier = Modifier.size(58.dp))
            Spacer(Modifier.height(4.dp))
            Icon(Icons.Default.Computer, null, tint = LoginNavy, modifier = Modifier.size(36.dp))
        }
    }
}

@Composable
private fun LoginFormPanel(
    modifier: Modifier,
    email: String,
    username: String,
    password: String,
    rememberMe: Boolean,
    showPassword: Boolean,
    isFormValid: Boolean,
    uiState: LoginViewModel.State,
    onEmailChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onTogglePassword: () -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    isCompact: Boolean,
    scrollContent: Boolean = true,
) {
    Column(
        modifier = modifier
            .then(if (scrollContent) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = if (isCompact) 28.dp else 64.dp, vertical = if (isCompact) 32.dp else 48.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Sign In",
            color = Color.Black,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Welcome back! Please login to your account.",
            color = Color.Gray,
            fontSize = 16.sp,
        )
        Spacer(Modifier.height(32.dp))

        LoginField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Email",
            icon = Icons.Default.Email,
            error = uiState is LoginViewModel.State.Error && email.isBlank(),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        )
        Spacer(Modifier.height(16.dp))
        LoginField(
            value = username,
            onValueChange = onUsernameChange,
            placeholder = "Username",
            icon = Icons.Default.Person,
            error = uiState is LoginViewModel.State.Error && username.isBlank(),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
        )
        Spacer(Modifier.height(16.dp))
        LoginField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Password",
            icon = Icons.Default.Lock,
            error = uiState is LoginViewModel.State.Error && password.isBlank(),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            password = true,
            showPassword = showPassword,
            onTogglePassword = onTogglePassword,
            onDone = onLogin,
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = onRememberMeChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = LoginBlue,
                    ),
                )
                Text(
                    "Remember Me",
                    fontSize = 14.sp,
                    color = Color.Black,
                )
            }
            TextButton(onClick = {}) {
                Text("Forgot Password?", color = LoginBlue, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onLogin,
            enabled = isFormValid && uiState !is LoginViewModel.State.Loading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LoginBlue,
            ),
        ) {
            if (uiState is LoginViewModel.State.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, null)
                }
            }
        }

        if (uiState is LoginViewModel.State.Error) {
            Text(
                text = uiState.message,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Spacer(Modifier.height(32.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account? ", color = Color.Gray)
            Text(
                "Register",
                color = LoginRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onRegister() }
            )
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    error: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: () -> Unit = {},
    onDone: () -> Unit = {},
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color(0xFF61799C), fontSize = 15.sp) },
        leadingIcon = {
            Icon(icon, contentDescription = null, tint = LoginNavy, modifier = Modifier.size(22.dp))
        },
        trailingIcon = if (password) {
            {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (showPassword) "Hide password" else "Show password",
                        tint = Color(0xFF526B8B),
                    )
                }
            }
        } else null,
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        singleLine = true,
        isError = error,
        visualTransformation = if (password && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LoginBlue,
            unfocusedBorderColor = LoginFieldBorder,
            errorBorderColor = Color(0xFFB3261E),
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
    )
}

@Composable
private fun LoginSeparator() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFD7E7FA)))
        Box(Modifier.size(9.dp).clip(CircleShape).background(LoginBlue))
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFD7E7FA)))
    }
}

@Composable
private fun OrSeparator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFD7E7FA)))
        Text("OR", color = Color(0xFF395783), fontWeight = FontWeight.Medium)
        Box(Modifier.weight(1f).height(1.dp).background(Color(0xFFD7E7FA)))
    }
}
