package com.resb.agencyonline.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

private val LoginNavy = Color(0xFF073985)
private val LoginBlue = Color(0xFF0875E1)
private val LoginCyan = Color(0xFF37D5FF)
private val LoginFieldBorder = Color(0xFFB8D8FF)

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
        color = Color(0xFFE7F5FF),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFD8F1FF), Color(0xFFF4FAFF), Color(0xFFD9EDFF)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isWide) {
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 38.dp, vertical = 34.dp)
                        .widthIn(max = 1440.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 18.dp),
                ) {
                    Row(Modifier.fillMaxSize()) {
                        LoginBrandPanel(Modifier.weight(0.96f).fillMaxHeight())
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
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(if (isCompact) 14.dp else 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (!isCompact) {
                        LoginBrandPanel(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
                            compact = true,
                        )
                    } else {
                        BrandWordmark(Modifier.padding(bottom = 16.dp))
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        shape = RoundedCornerShape(
                            topStart = if (isCompact) 26.dp else 0.dp,
                            topEnd = if (isCompact) 26.dp else 0.dp,
                            bottomStart = 26.dp,
                            bottomEnd = 26.dp,
                        ),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    ) {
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
}

@Composable
private fun LoginBrandPanel(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .background(Brush.linearGradient(listOf(Color(0xFF0756B9), Color(0xFF0678D8), Color(0xFF003B86)))),
    ) {
        Box(
            Modifier
                .align(Alignment.TopStart)
                .offset(x = (-70).dp, y = (-150).dp)
                .size(360.dp)
                .rotate(-35f)
                .clip(RoundedCornerShape(80.dp))
                .background(Color(0xFF12AFFF).copy(alpha = 0.28f)),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 130.dp, y = 110.dp)
                .size(460.dp)
                .rotate(-35f)
                .clip(RoundedCornerShape(100.dp))
                .background(Color(0xFF19C2FF).copy(alpha = 0.2f)),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (compact) 28.dp else 56.dp, vertical = if (compact) 18.dp else 44.dp),
            horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start,
        ) {
            BrandWordmark()
            if (compact) return@Column

            Spacer(Modifier.height(46.dp))
            Text(
                "Complete Billing Solution",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "for Your Business",
                color = LoginCyan,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(18.dp))
            listOf("Fast & Secure", "Easy to Use", "Powerful Reports").forEach { benefit ->
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .background(LoginCyan),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Check, null, tint = LoginNavy, modifier = Modifier.size(19.dp))
                    }
                    Text(
                        benefit,
                        Modifier.padding(start = 14.dp),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            BusinessIllustration(Modifier.fillMaxWidth().height(250.dp))
        }
    }
}

@Composable
private fun BrandWordmark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.allbillgo_logo),
        contentDescription = "AllbillGo",
        contentScale = ContentScale.Fit,
        modifier = modifier.fillMaxWidth().height(120.dp),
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
            .padding(horizontal = if (isCompact) 22.dp else 46.dp, vertical = if (isCompact) 24.dp else 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(3.dp, Color(0xFFB9D9FF), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Store, contentDescription = null, tint = LoginBlue, modifier = Modifier.size(43.dp))
        }
        Text(
            "Welcome Back",
            color = LoginNavy,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            "Sign in to your AllBillGo account",
            color = Color(0xFF395783),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        LoginSeparator()

        LoginField(
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Email Address",
            icon = Icons.Default.Email,
            error = uiState is LoginViewModel.State.Error && email.isBlank(),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        )
        LoginField(
            value = username,
            onValueChange = onUsernameChange,
            placeholder = "Username",
            icon = Icons.Default.Person,
            error = uiState is LoginViewModel.State.Error && username.isBlank(),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
        )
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = onRememberMeChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = LoginBlue,
                        uncheckedColor = Color(0xFF7492B5),
                    ),
                )
                Text(
                    "Remember Me",
                    fontSize = 14.sp,
                    color = LoginNavy,
                )
            }
            TextButton(onClick = {}) {
                Text("Forgot Password?", color = Color(0xFF034CD1), fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = onLogin,
            enabled = isFormValid && uiState !is LoginViewModel.State.Loading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color(0xFF9BBFE7),
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF098CF4), Color(0xFF0849B7))))
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState is LoginViewModel.State.Loading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(" Signing in...", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Login, contentDescription = null, tint = Color.White)
                        Text(
                            "Sign In",
                            Modifier.padding(start = 12.dp),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        if (uiState is LoginViewModel.State.Error) {
            Text(
                text = uiState.message,
                color = Color(0xFFB3261E),
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        OrSeparator()
        TextButton(
            onClick = onRegister,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .border(1.5.dp, LoginBlue, RoundedCornerShape(15.dp)),
        ) {
            Text("Register", color = Color(0xFF034CD1), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            "Powered by Allbillgo",
            color = LoginNavy,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            "© ${currentLocalDate().year} All Rights Reserved",
            color = LoginNavy,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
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
