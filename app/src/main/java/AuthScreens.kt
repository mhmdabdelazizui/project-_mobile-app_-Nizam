package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

private val AuthBorder = Color(0xFFCBD8D5)

@Composable
private fun AuthLayout(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NizamColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(NizamColors.Teal, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("N", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            title,
            color = NizamColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            color = NizamColors.Muted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    var show by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(label, color = NizamColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(placeholder, color = NizamColors.Muted.copy(alpha = 0.6f)) },
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !show) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = {
                if (isPassword) {
                    Text(
                        if (show) "Hide" else "Show",
                        color = NizamColors.Teal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { show = !show }
                            .padding(12.dp)
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NizamColors.Teal,
                unfocusedBorderColor = AuthBorder,
                focusedContainerColor = NizamColors.Surface,
                unfocusedContainerColor = NizamColors.Surface,
                focusedTextColor = NizamColors.Ink,
                unfocusedTextColor = NizamColors.Ink,
                cursorColor = NizamColors.Teal
            )
        )
    }
}

@Composable
private fun AuthError(message: String?) {
    if (message != null) {
        Text(
            message,
            color = Color(0xFFB42318),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun AuthButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(top = 24.dp)
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = NizamColors.Teal,
            contentColor = Color.White
        )
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AuthSwitchText(prefix: String, action: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(prefix, color = NizamColors.Muted, fontSize = 14.sp)
        Text(
            action,
            color = NizamColors.Teal,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable { onClick() }
                .padding(vertical = 4.dp)
        )
    }
}

@Composable
fun LoginScreen(nav: NavHostController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AuthLayout(title = "Welcome back", subtitle = "Log in to continue") {
        AuthField("Email", email, { email = it }, "you@example.com", KeyboardType.Email)
        AuthField("Password", password, { password = it }, "Your password", KeyboardType.Password, true)
        AuthError(error)
        AuthButton("Log in") {
            if (email.isBlank() || password.isBlank()) {
                error = "Enter your email and password"
            } else if (AuthStore.login(context, email, password)) {
                nav.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            } else {
                error = "Wrong email or password"
            }
        }
        AuthSwitchText("Don't have an account? ", "Sign up") {
            nav.navigate(Screen.Register.route)
        }
    }
}

@Composable
fun RegisterScreen(nav: NavHostController) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AuthLayout(
        title = "Create account",
        subtitle = "Set up Nizam to organize your study day"
    ) {
        AuthField("Full name", name, { name = it }, "Your name")
        AuthField("Email", email, { email = it }, "you@example.com", KeyboardType.Email)
        AuthField("Password", password, { password = it }, "At least 6 characters", KeyboardType.Password, true)
        AuthField("Confirm password", confirm, { confirm = it }, "Repeat your password", KeyboardType.Password, true)
        AuthError(error)
        AuthButton("Create account") {
            val emailOk = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
            if (name.isBlank()) {
                error = "Enter your name"
            } else if (!emailOk) {
                error = "Enter a valid email"
            } else if (password.length < 6) {
                error = "Password must be at least 6 characters"
            } else if (password != confirm) {
                error = "Passwords do not match"
            } else if (AuthStore.register(context, name, email, password)) {
                nav.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            } else {
                error = "This email is already registered"
            }
        }
        AuthSwitchText("Already have an account? ", "Log in") {
            nav.popBackStack()
        }
    }
}