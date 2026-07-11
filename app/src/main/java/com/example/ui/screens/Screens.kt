package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import android.widget.Toast
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.DossierEntity
import com.example.data.model.GameEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ==========================================
// 1. LANDING SCREEN (INICIAR SESIÓN)
// ==========================================
@Composable
fun LandingScreen(viewModel: MainViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111)) // Dark slate background matching the screenshot
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Subtle parent control dashboard access button in the top-right corner
        IconButton(
            onClick = { viewModel.navigateTo("parents") },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .testTag("parental_access_button")
        ) {
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = "Parents Dashboard",
                tint = Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Tilted red square logo (Roblox style)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer(rotationZ = -15f)
                        .background(Color(0xFFE2221B), shape = RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF111111), shape = RoundedCornerShape(1.dp))
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "xCayhus",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                )
            }

            // Iniciar sesión Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1B1B)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F2C1B), shape = RoundedCornerShape(4.dp))
                            .border(BorderStroke(1.dp, Color(0xFF1E5C3A)), shape = RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF00E676), shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Base44 Cloud Auth Activo (ID: 6a4fb9ca)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))

                    // Email Label
                    Text(
                        text = "Email",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = email,
                        onValueChange = { email = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (email.isEmpty()) {
                                    Text(
                                        text = "tucorreo@ejemplo.com",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Row Label + Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Contraseña",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF888888),
                                fontSize = 13.sp
                            )
                        )
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00A2FF),
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Mecanismo de seguridad local: Recupérela con el tutor desde xCayhus Parents.", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = password,
                        onValueChange = { password = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (password.isEmpty()) {
                                    Text(
                                        text = "••••••••",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    if (errorText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF5E5E)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Iniciar sesión Button
                    Button(
                        onClick = {
                            if (email.isEmpty() || password.isEmpty()) {
                                errorText = "Por favor ingrese email y contraseña"
                            } else {
                                errorText = ""
                                viewModel.loginUser(email, password) { success ->
                                    if (!success) {
                                        errorText = "Credenciales incorrectas o cuenta no registrada"
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("submit_login_button")
                    ) {
                        Text(
                            text = "Iniciar sesión",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Regístrate redirect Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¿No tienes cuenta? ",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF888888), fontSize = 14.sp)
                        )
                        Text(
                            text = "Regístrate",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00A2FF),
                                fontSize = 14.sp
                            ),
                            modifier = Modifier
                                .clickable { viewModel.navigateTo("register") }
                                .testTag("gamer_access_button")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Terms and Privacy policy
            Row(
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Al continuar, aceptas los ")
                        withStyle(style = SpanStyle(color = Color(0xFF00A2FF), fontWeight = FontWeight.Bold)) {
                            append("Términos de uso")
                        }
                        append(" y la ")
                        withStyle(style = SpanStyle(color = Color(0xFF00A2FF), fontWeight = FontWeight.Bold)) {
                            append("Política de privacidad")
                        }
                        append(".")
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                )
            }
        }
    }
}

// ==========================================
// 2. DUAL-EMAIL REGISTRATION SCREEN
// ==========================================
@Composable
fun RegisterScreen(viewModel: MainViewModel) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var birthdate by remember { mutableStateOf("") }
    var calculatedAge by remember { mutableStateOf<Int?>(null) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Set up standard Android DatePickerDialog
    val calendar = java.util.Calendar.getInstance()
    val datePickerDialog = android.app.DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selectedDate = "${dayOfMonth.toString().padStart(2, '0')}/${(month + 1).toString().padStart(2, '0')}/$year"
            birthdate = selectedDate
            
            val today = java.util.Calendar.getInstance()
            var age = today.get(java.util.Calendar.YEAR) - year
            if (today.get(java.util.Calendar.DAY_OF_YEAR) < calendar.get(java.util.Calendar.DAY_OF_YEAR)) {
                age--
            }
            calculatedAge = age
        },
        calendar.get(java.util.Calendar.YEAR) - 12,
        calendar.get(java.util.Calendar.MONTH),
        calendar.get(java.util.Calendar.DAY_OF_MONTH)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Subtle Parents Control backdoor button in the top-right corner
        IconButton(
            onClick = { viewModel.navigateTo("parents") },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = "Parents Dashboard",
                tint = Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer(rotationZ = -15f)
                        .background(Color(0xFFE2221B), shape = RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color(0xFF111111), shape = RoundedCornerShape(1.dp))
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "xCayhus",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                )
            }

            // Register Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1B1B)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF2C2C2C)),
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F2C1B), shape = RoundedCornerShape(4.dp))
                            .border(BorderStroke(1.dp, Color(0xFF1E5C3A)), shape = RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF00E676), shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Base44 Cloud Auth Activo (ID: 6a4fb9ca)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "¡Regístrate gratis!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Crea tu cuenta y empieza a jugar",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Nombre de usuario field
                    Text(
                        text = "Nombre de usuario",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = username,
                        onValueChange = { username = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp)
                            .testTag("username_input"),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (username.isEmpty()) {
                                    Text(
                                        text = "TuNombreJugador",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Email field
                    Text(
                        text = "Email",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    BasicTextField(
                        value = email,
                        onValueChange = { email = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (email.isEmpty()) {
                                    Text(
                                        text = "tucorreo@ejemplo.com",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fecha de nacimiento field
                    Text(
                        text = "Fecha de nacimiento",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                            .clickable { datePickerDialog.show() }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = if (birthdate.isEmpty()) "" else birthdate,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Verificación de edad (opcional) field
                    Text(
                        text = "Verificación de edad (opcional)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF888888),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = {
                            val finalAge = calculatedAge ?: 12
                            viewModel.registerUser(
                                if (username.isEmpty()) "Jugador" else username,
                                if (email.isEmpty()) "tucorreo@ejemplo.com" else email,
                                "padre@ejemplo.com",
                                finalAge,
                                "password123"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B2B2B)),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, Color(0xFF3F3F3F)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Cámara",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Verificar con cámara",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password and Confirm Password Row side-by-side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Contraseña",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF888888),
                                    fontSize = 13.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BasicTextField(
                                value = password,
                                onValueChange = { password = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 12.dp),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (password.isEmpty()) {
                                            Text(
                                                text = "••••••••",
                                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Confirmar",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF888888),
                                    fontSize = 13.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BasicTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .background(Color(0xFF2B2B2B), shape = RoundedCornerShape(4.dp))
                                    .border(1.dp, Color(0xFF3F3F3F), shape = RoundedCornerShape(4.dp))
                                    .padding(horizontal = 12.dp),
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (confirmPassword.isEmpty()) {
                                            Text(
                                                text = "••••••••",
                                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }

                    if (errorText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF5E5E)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Crear cuenta Button
                    Button(
                        onClick = {
                            if (username.isEmpty() || email.isEmpty() || birthdate.isEmpty() || password.isEmpty()) {
                                errorText = "Por favor completa todos los campos correctamente."
                            } else if (password != confirmPassword) {
                                errorText = "Las contraseñas no coinciden"
                            } else {
                                errorText = ""
                                val finalAge = calculatedAge ?: 12
                                viewModel.registerUser(
                                    username,
                                    email,
                                    "padre@ejemplo.com",
                                    finalAge,
                                    password
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("submit_registration_button")
                    ) {
                        Text(
                            text = "Crear cuenta",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Inicia sesión redirect Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¿Ya tienes cuenta? ",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF888888), fontSize = 14.sp)
                        )
                        Text(
                            text = "Inicia sesión",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00A2FF),
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.clickable { viewModel.navigateTo("landing") }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. BIOMETRICS SCREEN (FACE SCANNING LIVENESS)
// ==========================================
@Composable
fun BiometricsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val biometricStep by viewModel.biometricStep.collectAsState()
    val instructions by viewModel.biometricInstructions.collectAsState()
    val resultText by viewModel.biometricResultText.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasCameraPermission = isGranted
            if (isGranted) {
                viewModel.startBiometrics()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            viewModel.startBiometrics()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Screen Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateTo("register") }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = CyberCyanPrimary)
                    }
                    Text(
                        text = "Escáner Biométrico",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Validación Gubernamental Liveness v2.4",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = AlarmAmberTertiary)
                )
            }

            // Central Video Preview Frame
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .border(4.dp, if (biometricStep == "recording") CyberCyanPrimary else CyberPurpleSecondary, CircleShape)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission && biometricStep != "idle") {
                    // Actual Camera view using CameraX PreviewView
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().apply {
                                        setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                                } catch (e: Exception) {
                                    Log.e("CameraX", "Failed to bind camera provider", e)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Rostro",
                        tint = TextMutedGray,
                        modifier = Modifier.size(100.dp)
                    )
                }

                // Superimposed high-tech scanning reticle
                val infiniteTransition = rememberInfiniteTransition(label = "scanning_loop")
                val scanOffset by infiniteTransition.animateFloat(
                    initialValue = -130f,
                    targetValue = 130f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scanLine"
                )

                if (biometricStep == "recording" || biometricStep == "processing") {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = CyberCyanPrimary,
                            start = Offset(0f, size.height / 2 + scanOffset),
                            end = Offset(size.width, size.height / 2 + scanOffset),
                            strokeWidth = 4f
                        )
                    }
                }
            }

            // Real-time Instructions and Result Box
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, CyberCyanPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "INSTRUCCIONES DE IDENTIDAD:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = AlarmAmberTertiary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = instructions,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = TextWhiteHigh,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (resultText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = resultText,
                        color = if (biometricStep == "success") GridGreenSafe else CriticalCrimsonError,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (biometricStep == "ready" || biometricStep == "fail") {
                    Button(
                        onClick = { viewModel.startLivenessVideoRecording() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_biometric_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Videocam, contentDescription = null, tint = TacticalDarkBg)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("INICIAR GRABACIÓN DE SEGURIDAD (15S)", color = TacticalDarkBg, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (biometricStep == "recording") {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(disabledContainerColor = CriticalCrimsonError.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = TextWhiteHigh, strokeWidth = 3.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("FILMANDO MOVIMIENTOS Y ACTA LEGAL...", color = TextWhiteHigh, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (biometricStep == "processing") {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(disabledContainerColor = CyberPurpleSecondary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = CyberCyanPrimary, strokeWidth = 3.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("PROCESANDO INTENSIDAD DE SPOOFING AI...", color = TextWhiteHigh, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. CHILD / GAMER HUB SCREEN
// ==========================================
@Composable
fun ChildHubScreen(viewModel: MainViewModel) {
    val activeTab by viewModel.activeHubTab.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()
    val alertNotification by viewModel.alertNotification.collectAsState()
    val currentGamePlaying by viewModel.currentGamePlaying.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalDarkBg)
    ) {
        if (currentGamePlaying != null) {
            // Screen Overlay for ACTIVE GAMEPLAY SIMULATION
            ActiveGameplayScreen(viewModel = viewModel, game = currentGamePlaying!!)
        } else {
            // General Screen Layout
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = TacticalDarkSurface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NavigationBarItem(
                            selected = activeTab == "lobby",
                            onClick = { viewModel.setHubTab("lobby") },
                            icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Lobby") },
                            label = { Text("Juegos") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyanPrimary,
                                selectedTextColor = CyberCyanPrimary,
                                unselectedIconColor = TextMutedGray,
                                unselectedTextColor = TextMutedGray,
                                indicatorColor = TacticalDarkSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_lobby")
                        )

                        NavigationBarItem(
                            selected = activeTab == "sandbox",
                            onClick = { viewModel.setHubTab("sandbox") },
                            icon = { Icon(Icons.Default.Widgets, contentDescription = "Sandbox") },
                            label = { Text("Mundo 3D") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyanPrimary,
                                selectedTextColor = CyberCyanPrimary,
                                unselectedIconColor = TextMutedGray,
                                unselectedTextColor = TextMutedGray,
                                indicatorColor = TacticalDarkSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_sandbox")
                        )

                        NavigationBarItem(
                            selected = activeTab == "chat",
                            onClick = { viewModel.setHubTab("chat") },
                            icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat") },
                            label = { Text("Seguridad Chat") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyanPrimary,
                                selectedTextColor = CyberCyanPrimary,
                                unselectedIconColor = TextMutedGray,
                                unselectedTextColor = TextMutedGray,
                                indicatorColor = TacticalDarkSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_chat")
                        )

                        NavigationBarItem(
                            selected = activeTab == "radar",
                            onClick = { viewModel.setHubTab("radar") },
                            icon = { Icon(Icons.Default.Radar, contentDescription = "Radar") },
                            label = { Text("Radar WiFi") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyanPrimary,
                                selectedTextColor = CyberCyanPrimary,
                                unselectedIconColor = TextMutedGray,
                                unselectedTextColor = TextMutedGray,
                                indicatorColor = TacticalDarkSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_radar")
                        )
                    }
                },
                topBar = {
                    Column(
                        modifier = Modifier
                            .background(TacticalDarkSurface)
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Estación: ${activeUser?.username ?: "Invitado"}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (activeUser?.isVerified == true) GridGreenSafe else AlarmAmberTertiary)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (activeUser?.isVerified == true) "Biometría Segura" else "Pendiente de Rostro",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (activeUser?.isVerified == true) GridGreenSafe else AlarmAmberTertiary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Nivel: ${activeUser?.ageTier ?: "Militar"}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CyberCyanPrimary, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = { viewModel.navigateTo("parents") },
                                    modifier = Modifier.background(TacticalDarkSurfaceVariant, CircleShape)
                                ) {
                                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Panel Padres", tint = AlarmAmberTertiary)
                                }
                                IconButton(
                                    onClick = { viewModel.logout() },
                                    modifier = Modifier.background(TacticalDarkSurfaceVariant, CircleShape)
                                ) {
                                    Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = CriticalCrimsonError)
                                }
                            }
                        }
                    }
                },
                containerColor = TacticalDarkBg
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        "lobby" -> LobbyTab(viewModel)
                        "sandbox" -> SandboxTab(viewModel)
                        "chat" -> ChatTab(viewModel)
                        "radar" -> RadarTab(viewModel)
                    }
                }
            }
        }

        // Float Warning Banners
        AnimatedVisibility(
            visible = alertNotification != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(2.dp, AlarmAmberTertiary),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Alerta", tint = AlarmAmberTertiary)
                    Text(
                        text = alertNotification ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.clearAlert() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextMutedGray)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4.1 GAMER LOBBY TAB
// ==========================================
@Composable
fun LobbyTab(viewModel: MainViewModel) {
    val games by viewModel.games.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Mundos 3D Disponibles",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Filtrados militarmente según la clasificación de edad del menor.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        // Filters out violent games if the user is in Kids class
        val filteredGames = games.filter { game ->
            if (activeUser?.ageTier == "Kids") !game.isViolent else true
        }

        items(filteredGames) { game ->
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (game.isViolent && !game.isApprovedByParent) AlarmAmberTertiary.copy(alpha = 0.4f) else CyberPurpleSecondary.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Game Icon Box
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CyberPurpleSecondary, TacticalDarkBg)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (game.isViolent) Icons.Default.Shield else Icons.Default.Layers,
                            contentDescription = null,
                            tint = if (game.isViolent) AlarmAmberTertiary else CyberCyanPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Text & Actions
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AlarmAmberTertiary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "${game.rating}", style = MaterialTheme.typography.labelSmall.copy(color = TextWhiteHigh))
                            }
                        }

                        Text(
                            text = game.genre,
                            style = MaterialTheme.typography.labelSmall.copy(color = CyberCyanPrimary, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = game.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray, lineHeight = 15.sp),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Visitas: ${game.playCount}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray)
                            )

                            Button(
                                onClick = { viewModel.launchGame(game) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (game.isViolent && !game.isApprovedByParent) AlarmAmberTertiary else CyberCyanPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("play_game_${game.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (game.isViolent && !game.isApprovedByParent) Icons.Default.Lock else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = TacticalDarkBg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (game.isViolent && !game.isApprovedByParent) "Dossier Padre" else "Jugar",
                                        color = TacticalDarkBg,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4.2 INTERACTIVE 3D WORLD SANDBOX TAB
// ==========================================
@Composable
fun SandboxTab(viewModel: MainViewModel) {
    val blocks by viewModel.sandboxBlocks.collectAsState()
    val skinColor by viewModel.avatarSkinColor.collectAsState()
    val shirt by viewModel.avatarShirt.collectAsState()
    val accessory by viewModel.avatarAccessory.collectAsState()

    var activeRotationAngle by remember { mutableStateOf(0f) }

    // Loop to rotate avatar in standard wireframe canvas
    LaunchedEffect(Unit) {
        while (true) {
            delay(30)
            activeRotationAngle = (activeRotationAngle + 2.5f) % 360f
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "xCayhus JTC 3D Sandbox",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Text(
                text = "Personaliza tu estación corporal y apila bloques criptográficos.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        // Canvas Block: 3D Render Screen
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, CyberCyanPrimary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TacticalDarkBg)
                    ) {
                        // Drawing Grid background
                        val gridSpace = 40f
                        for (i in 0..(size.width / gridSpace).toInt()) {
                            drawLine(
                                color = CyberPurpleSecondary.copy(alpha = 0.15f),
                                start = Offset(i * gridSpace, 0f),
                                end = Offset(i * gridSpace, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (j in 0..(size.height / gridSpace).toInt()) {
                            drawLine(
                                color = CyberPurpleSecondary.copy(alpha = 0.15f),
                                start = Offset(0f, j * gridSpace),
                                end = Offset(size.width, j * gridSpace),
                                strokeWidth = 1f
                            )
                        }

                        // Draw Isometric Blocks
                        val centerW = size.width / 2f
                        val centerH = size.height / 2f

                        blocks.forEach { b ->
                            // Isometric projection math:
                            val isoX = centerW + (b.x - b.y) * 40f
                            val isoY = (centerH + (b.x + b.y) * 20f) - (b.z * 40f) - 60f

                            // Draw Hex block
                            val parsedColor = try {
                                Color(android.graphics.Color.parseColor(b.colorHex))
                            } catch (e: Exception) {
                                CyberCyanPrimary
                            }

                            val pathTop = Path().apply {
                                moveTo(isoX, isoY - 20f)
                                lineTo(isoX + 35f, isoY - 5f)
                                lineTo(isoX, isoY + 10f)
                                lineTo(isoX - 35f, isoY - 5f)
                                close()
                            }
                            drawPath(pathTop, parsedColor)

                            val pathLeft = Path().apply {
                                moveTo(isoX - 35f, isoY - 5f)
                                lineTo(isoX, isoY + 10f)
                                lineTo(isoX, isoY + 45f)
                                lineTo(isoX - 35f, isoY + 30f)
                                close()
                            }
                            drawPath(pathLeft, parsedColor.copy(alpha = 0.8f))

                            val pathRight = Path().apply {
                                moveTo(isoX, isoY + 10f)
                                lineTo(isoX + 35f, isoY - 5f)
                                lineTo(isoX + 35f, isoY + 30f)
                                lineTo(isoX, isoY + 45f)
                                close()
                            }
                            drawPath(pathRight, parsedColor.copy(alpha = 0.6f))

                            // Draw Wireframe Borders
                            drawPath(pathTop, CyberCyanPrimary.copy(alpha = 0.4f), style = Stroke(width = 1.5f))
                            drawPath(pathLeft, CyberCyanPrimary.copy(alpha = 0.4f), style = Stroke(width = 1.5f))
                            drawPath(pathRight, CyberCyanPrimary.copy(alpha = 0.4f), style = Stroke(width = 1.5f))
                        }

                        // Drawing Rotating 3D Avatar Wireframe (Projected mannequin)
                        val angleRad = Math.toRadians(activeRotationAngle.toDouble())
                        val avatarX = centerW - 120f
                        val avatarY = centerH - 20f

                        // Rotation coordinates matrix
                        val rHeadX = (cos(angleRad) * 20f).toFloat()
                        val rHeadY = (sin(angleRad) * 5f).toFloat()

                        val skinParsed = try {
                            Color(android.graphics.Color.parseColor(skinColor))
                        } catch (e: Exception) {
                            CyberCyanPrimary
                        }

                        // Draw Body Capsule
                        drawCircle(skinParsed, radius = 22f, center = Offset(avatarX + rHeadX, avatarY - 80f))
                        drawRect(
                            color = skinParsed,
                            topLeft = Offset(avatarX - 25f, avatarY - 50f),
                            size = androidx.compose.ui.geometry.Size(50f, 90f)
                        )

                        // Draw Accessory Visual Indicators
                        if (accessory != "Ninguno") {
                            val accColor = if (accessory == "Casco de Combate") AlarmAmberTertiary else CyberCyanPrimary
                            drawArc(
                                color = accColor,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(avatarX - 30f + rHeadX, avatarY - 110f),
                                size = androidx.compose.ui.geometry.Size(60f, 60f),
                                style = Stroke(width = 4f)
                            )
                        }

                        // Drawing status wireframe bounding box
                        drawRect(
                            color = CyberCyanPrimary.copy(alpha = 0.3f),
                            topLeft = Offset(avatarX - 55f, avatarY - 130f),
                            size = androidx.compose.ui.geometry.Size(110f, 190f),
                            style = Stroke(width = 1f)
                        )
                    }

                    // High-tech overlays
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .background(TacticalDarkBg.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GridGreenSafe)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "3D LOCAL CORE ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(color = GridGreenSafe, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Avatar customizers
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, CyberPurpleSecondary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ajustar Estación Corporal",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Color skin
                    Text(text = "Tono de Blindaje Corporal", style = MaterialTheme.typography.labelMedium.copy(color = TextMutedGray))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("#3F51B5", "#E91E63", "#00E676", "#FF9100").forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(
                                        width = if (skinColor == hex) 3.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateAvatarColor(hex) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Accessories
                    Text(text = "Dispositivo Craneal (Accesorio)", style = MaterialTheme.typography.labelMedium.copy(color = TextMutedGray))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Ninguno", "Casco de Combate", "Auriculares Gamer", "Visor Holográfico").forEach { acc ->
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (accessory == acc) CyberPurpleSecondary else TacticalDarkSurfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(1.dp, CyberCyanPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.updateAvatarAccessory(acc) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = acc, style = MaterialTheme.typography.labelSmall.copy(color = TextWhiteHigh))
                            }
                        }
                    }
                }
            }
        }

        // Block spawner (Sandbox World building)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, CyberPurpleSecondary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Editor de Bloques Criptográficos",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val nextX = Random.nextFloat() * 4f - 2f
                                val nextY = Random.nextFloat() * 4f - 2f
                                val nextZ = Random.nextInt(0, 3).toFloat()
                                val colors = listOf("#00E5FF", "#7C4DFF", "#FFFFC400", "#FF1744", "#00E676")
                                viewModel.addSandboxBlock(nextX, nextY, nextZ, colors.random(), "Bloque Genérico")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = TacticalDarkBg)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Spawn Bloque 3D", color = TacticalDarkBg, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        Button(
                            onClick = { viewModel.clearSandboxWorld() },
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalDarkSurfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = CriticalCrimsonError)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpiar Mundo", color = CriticalCrimsonError, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4.3 AI MODERATED CHAT ROOM TAB
// ==========================================
@Composable
fun ChatTab(viewModel: MainViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    var inputMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Seguridad Chat Global - xCayhus",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Text(
                text = "Sometido a análisis contextual de IA. Se banean agresiones; descripciones neutras se aprueban.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Chat Messages Stream
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(TacticalDarkSurface)
                    .border(1.dp, CyberPurpleSecondary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Forum, contentDescription = null, tint = TextMutedGray.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No hay mensajes en el Hub Local.", style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages) { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${msg.senderName}: ",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, color = CyberCyanPrimary)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        // Approved tag
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (msg.isApproved) GridGreenSafe.copy(alpha = 0.2f) else CriticalCrimsonError.copy(alpha = 0.2f),
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (msg.isApproved) "APROBADO AI" else "SANCIONADO",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (msg.isApproved) GridGreenSafe else CriticalCrimsonError,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = msg.messageText,
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextWhiteHigh)
                                    )
                                }
                                Text(
                                    text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Input box
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputMessage,
                onValueChange = { inputMessage = it },
                placeholder = { Text("Escribe un mensaje de prueba...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhiteHigh,
                    unfocusedTextColor = TextWhiteHigh,
                    focusedBorderColor = CyberCyanPrimary,
                    unfocusedBorderColor = TextMutedGray
                ),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            IconButton(
                onClick = {
                    if (inputMessage.isNotBlank()) {
                        viewModel.sendChatMessage(inputMessage)
                        inputMessage = ""
                    }
                },
                modifier = Modifier
                    .size(54.dp)
                    .background(CyberCyanPrimary, RoundedCornerShape(12.dp))
                    .testTag("send_chat_button")
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Enviar", tint = TacticalDarkBg)
            }
        }
    }
}

// ==========================================
// 4.4 FAMILY RADAR (NETWORK ROUTER SWEET)
// ==========================================
@Composable
fun RadarTab(viewModel: MainViewModel) {
    val devices by viewModel.devices.collectAsState()
    val isScanning by viewModel.isScanningNetwork.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "xCayhus Family Radar Network",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Escanea el router de tu casa y mapea dispositivos familiares legítimos para prevenir asaltos remotos.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        item {
            Button(
                onClick = { viewModel.scanWifiRadar() },
                enabled = !isScanning,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("scan_network_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = TacticalDarkBg, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("RASTREANDO SUBRED ROUTER WI-FI...", color = TacticalDarkBg, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Radar, contentDescription = null, tint = TacticalDarkBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ESCANEAR ENTORNO DOMÉSTICO (PING SWEEP)", color = TacticalDarkBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (devices.isNotEmpty()) {
            item {
                Text(
                    text = "Dispositivos en la misma Red Router Local:",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                )
            }

            items(devices) { dev ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, if (dev.isBlocked) CriticalCrimsonError.copy(alpha = 0.5f) else CyberPurpleSecondary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (dev.isBlocked) CriticalCrimsonError else GridGreenSafe)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dev.deviceName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "IP: ${dev.ipAddress} | MAC: ${dev.macAddress}", style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray))
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .background(CyberPurpleSecondary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Asignación: ${dev.role}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyberCyanPrimary, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Block/Unblock toggle
                        Button(
                            onClick = { viewModel.blockNetworkDevice(dev.id, !dev.isBlocked) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (dev.isBlocked) GridGreenSafe else CriticalCrimsonError
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (dev.isBlocked) "Permitir" else "Bloquear",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TacticalDarkBg)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4.5 ACTIVE GAMEPLAY SIMULATOR SCREEN
// ==========================================
@Composable
fun ActiveGameplayScreen(viewModel: MainViewModel, game: GameEntity) {
    val playerX by viewModel.childPlayerX.collectAsState()
    val playerY by viewModel.childPlayerY.collectAsState()
    val blocks by viewModel.sandboxBlocks.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Isometric simulated landscape grid
            val gap = 50f
            for (i in -10..20) {
                drawLine(
                    color = CyberPurpleSecondary.copy(alpha = 0.15f),
                    start = Offset(0f, i * gap),
                    end = Offset(size.width, i * gap + 200f),
                    strokeWidth = 1f
                )
            }

            // Draw game avatar position projection
            val px = (size.width / 2f) + (playerX * 15f)
            val py = (size.height / 2f) + (playerY * 15f)

            // Draw glowing portal ring under player
            drawCircle(
                color = CyberCyanPrimary,
                radius = 35f,
                center = Offset(px, py),
                style = Stroke(width = 3f)
            )

            // Draw player model
            drawCircle(
                color = CyberPurpleSecondary,
                radius = 18f,
                center = Offset(px, py - 40f)
            )
            drawCircle(
                color = CyberCyanPrimary,
                radius = 10f,
                center = Offset(px, py - 65f)
            )
        }

        // Gameplay Hud overlay
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Jugando: ${game.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                    Text(
                        text = "Coordenadas: X: ${"%.2f".format(playerX)} | Y: ${"%.2f".format(playerY)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = { viewModel.stopPlaying() },
                    colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimsonError),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("exit_game_button")
                ) {
                    Text("SALIR DEL JUEGO", color = TextWhiteHigh, fontWeight = FontWeight.Bold)
                }
            }

            // Simulated control overlay
            Row(
                modifier = Modifier
                    .background(TacticalDarkSurface.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.SportsEsports, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "CONTROLADOR VIRTUAL xCAYHUS JTC: Renderizando motor 3D local mediante shaders acelerados. Posicionamiento físico enlazado al visor de los padres.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray, lineHeight = 16.sp),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ==========================================
// 5. PARENTAL PANEL SCREEN (xCayhus PARENTS)
// ==========================================
@Composable
fun ParentsHubScreen(viewModel: MainViewModel) {
    val activeTab by viewModel.activeParentsTab.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()
    val alertNotification by viewModel.alertNotification.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalDarkBg)
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = TacticalDarkSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = activeTab == "dashboard",
                        onClick = { viewModel.setParentsTab("dashboard") },
                        icon = { Icon(Icons.Default.Monitor, contentDescription = "Dashboard") },
                        label = { Text("Panel") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlarmAmberTertiary,
                            selectedTextColor = AlarmAmberTertiary,
                            unselectedIconColor = TextMutedGray,
                            unselectedTextColor = TextMutedGray,
                            indicatorColor = TacticalDarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("parent_tab_dashboard")
                    )

                    NavigationBarItem(
                        selected = activeTab == "live",
                        onClick = { viewModel.setParentsTab("live") },
                        icon = { Icon(Icons.Default.Videocam, contentDescription = "Live Visor") },
                        label = { Text("Visor Vivo") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlarmAmberTertiary,
                            selectedTextColor = AlarmAmberTertiary,
                            unselectedIconColor = TextMutedGray,
                            unselectedTextColor = TextMutedGray,
                            indicatorColor = TacticalDarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("parent_tab_live")
                    )

                    NavigationBarItem(
                        selected = activeTab == "devices",
                        onClick = { viewModel.setParentsTab("devices") },
                        icon = { Icon(Icons.Default.Devices, contentDescription = "Radar Wifi") },
                        label = { Text("Redes") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlarmAmberTertiary,
                            selectedTextColor = AlarmAmberTertiary,
                            unselectedIconColor = TextMutedGray,
                            unselectedTextColor = TextMutedGray,
                            indicatorColor = TacticalDarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("parent_tab_devices")
                    )

                    NavigationBarItem(
                        selected = activeTab == "dossiers",
                        onClick = { viewModel.setParentsTab("dossiers") },
                        icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Dossiers") },
                        label = { Text("Dossiers") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlarmAmberTertiary,
                            selectedTextColor = AlarmAmberTertiary,
                            unselectedIconColor = TextMutedGray,
                            unselectedTextColor = TextMutedGray,
                            indicatorColor = TacticalDarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("parent_tab_dossiers")
                    )

                    NavigationBarItem(
                        selected = activeTab == "jtc",
                        onClick = { viewModel.setParentsTab("jtc") },
                        icon = { Icon(Icons.Default.VpnKey, contentDescription = "JTC") },
                        label = { Text("Cripto JTC") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlarmAmberTertiary,
                            selectedTextColor = AlarmAmberTertiary,
                            unselectedIconColor = TextMutedGray,
                            unselectedTextColor = TextMutedGray,
                            indicatorColor = TacticalDarkSurfaceVariant
                        ),
                        modifier = Modifier.testTag("parent_tab_jtc")
                    )
                }
            },
            topBar = {
                Column(
                    modifier = Modifier
                        .background(TacticalDarkSurface)
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Tutor: ${activeUser?.parentEmail ?: "Padre No Vinculado"}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "MONITORIZACIÓN MILITAR ABSOLUTA",
                                style = MaterialTheme.typography.labelSmall.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.navigateTo("hub") },
                            modifier = Modifier.background(TacticalDarkSurfaceVariant, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextWhiteHigh)
                        }
                    }
                }
            },
            containerColor = TacticalDarkBg
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    "dashboard" -> ParentDashboardTab(viewModel)
                    "live" -> ParentLiveVisorTab(viewModel)
                    "devices" -> ParentDevicesTab(viewModel)
                    "dossiers" -> ParentDossiersTab(viewModel)
                    "jtc" -> ParentJtcTab(viewModel)
                }
            }
        }
    }
}

// ==========================================
// 5.1 PARENT DASHBOARD TAB
// ==========================================
@Composable
fun ParentDashboardTab(viewModel: MainViewModel) {
    val user by viewModel.activeUser.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Control Parental Consolidado",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Accede a controles absolutos sobre las amistades, chat y vida del avatar del menor.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        if (user == null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface)) {
                    Text(
                        text = "Registre un menor antes de aplicar controles.",
                        color = AlarmAmberTertiary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            // Stats quick box
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Rostro Liveness", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (user!!.isVerified) "Verificado" else "Sin Verificar",
                                color = if (user!!.isVerified) GridGreenSafe else CriticalCrimsonError,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Estado Sanción", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray))
                            Spacer(modifier = Modifier.height(4.dp))
                            val isSuspended = user!!.accountSuspendedUntil > System.currentTimeMillis()
                            Text(
                                text = if (isSuspended) "SUSPENDIDO" else "ACTIVO",
                                color = if (isSuspended) CriticalCrimsonError else GridGreenSafe,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Absolute restrictions switches
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, CyberPurpleSecondary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Restricciones Inmediatas de Canales",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Row chat
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Silenciar Chat de Texto", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = TextWhiteHigh))
                                Text("Bloquea mensajes salientes del menor", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray))
                            }
                            Switch(
                                checked = user!!.isChatMuted,
                                onCheckedChange = { viewModel.parentSetChatMuted(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = AlarmAmberTertiary)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Row mic
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Bloquear Micrófono", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = TextWhiteHigh))
                                Text("Cancela transmisión de voz del menor", style = MaterialTheme.typography.labelSmall.copy(color = TextMutedGray))
                            }
                            Switch(
                                checked = user!!.isMicMuted,
                                onCheckedChange = { viewModel.parentSetMicMuted(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = AlarmAmberTertiary)
                            )
                        }
                    }
                }
            }

            // Sanciones rapidas
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, CyberPurpleSecondary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Sanciones de Acceso Físico",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.parentBanUser(1 * 60 * 1000L) }, // 1 min ban
                                colors = ButtonDefaults.buttonColors(containerColor = AlarmAmberTertiary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Suspender 1 Min", color = TacticalDarkBg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }

                            Button(
                                onClick = { viewModel.parentBanUser(-1L) }, // Permaban
                                colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimsonError),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Baneo Permanente", color = TextWhiteHigh, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }

                            Button(
                                onClick = { viewModel.parentPardonUser() },
                                colors = ButtonDefaults.buttonColors(containerColor = TacticalDarkSurfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Perdonar Todo", color = GridGreenSafe, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5.2 PARENT LIVE CHILD VISOR STREAM
// ==========================================
@Composable
fun ParentLiveVisorTab(viewModel: MainViewModel) {
    val childX by viewModel.childPlayerX.collectAsState()
    val childY by viewModel.childPlayerY.collectAsState()
    val gamePlaying by viewModel.currentGamePlaying.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Transmisión de Visor en Vivo",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
        )
        Text(
            text = "Vigila la pantalla y el estado geográfico espacial del menor en tiempo real.",
            style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
            border = BorderStroke(1.dp, AlarmAmberTertiary.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TacticalDarkBg)
            ) {
                if (gamePlaying == null) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.VideocamOff, contentDescription = null, tint = TextMutedGray.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Menor Fuera de Juego (Estación de juego libre)",
                            color = TextMutedGray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    // Custom streaming visual radar
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = AlarmAmberTertiary.copy(alpha = 0.1f),
                            radius = 200f,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                        drawCircle(
                            color = AlarmAmberTertiary.copy(alpha = 0.2f),
                            radius = 100f,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = 1f)
                        )

                        val px = (size.width / 2f) + (childX * 12f)
                        val py = (size.height / 2f) + (childY * 12f)

                        // Draw rotating radar line sweep
                        drawCircle(
                            color = AlarmAmberTertiary,
                            radius = 15f,
                            center = Offset(px, py)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .background(TacticalDarkBg.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CriticalCrimsonError)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE TRANSMITTING: ${gamePlaying!!.title}",
                            style = MaterialTheme.typography.labelSmall.copy(color = CriticalCrimsonError, fontWeight = FontWeight.Bold)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Cuentas espaciales locales: X: ${"%.2f".format(childX)} | Y: ${"%.2f".format(childY)}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextWhiteHigh, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // KICK button
        if (gamePlaying != null) {
            Button(
                onClick = { viewModel.stopPlaying() },
                colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimsonError),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Cancel, contentDescription = null, tint = TextWhiteHigh)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("EXPULSAR DEL JUEGO INMEDIATAMENTE (KICK)", color = TextWhiteHigh, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// 5.3 PARENT DEVICES CONTROL TAB
// ==========================================
@Composable
fun ParentDevicesTab(viewModel: MainViewModel) {
    val devices by viewModel.devices.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dispositivos Wi-Fi Descubiertos",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Controla qué hardware de red puede comunicarse con la estación de juego de tu hijo.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        if (devices.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface)) {
                    Text(
                        text = "El menor debe escanear el entorno local para visualizar los roles asignados aquí.",
                        color = AlarmAmberTertiary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(devices) { dev ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, if (dev.isBlocked) CriticalCrimsonError.copy(alpha = 0.5f) else CyberPurpleSecondary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = dev.deviceName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "IP: ${dev.ipAddress} | MAC: ${dev.macAddress}", style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray))
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .background(AlarmAmberTertiary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ROLES: ${dev.role}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.blockNetworkDevice(dev.id, !dev.isBlocked) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (dev.isBlocked) GridGreenSafe else CriticalCrimsonError
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (dev.isBlocked) "Dar Acceso" else "Bloquear",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TacticalDarkBg)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5.4 PARENT DOSSIERS (APPROVAL CENTER)
// ==========================================
@Composable
fun ParentDossiersTab(viewModel: MainViewModel) {
    val dossiers by viewModel.dossiers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Petición de Dossier de Contenido",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Los juegos con violencia en nivel SELECT generan un dossier detallado mediante IA semántica que requiere tu anclaje para liberarse.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        if (dossiers.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface)) {
                    Text(
                        text = "No hay peticiones de dossier en espera.",
                        color = GridGreenSafe,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dossiers) { dos ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                    border = BorderStroke(1.dp, if (dos.isApproved) GridGreenSafe.copy(alpha = 0.4f) else AlarmAmberTertiary.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dos.gameTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                            )

                            Box(
                                modifier = Modifier
                                    .background(
                                        if (dos.isApproved) GridGreenSafe.copy(alpha = 0.2f)
                                        else if (dos.isRejected) CriticalCrimsonError.copy(alpha = 0.2f)
                                        else AlarmAmberTertiary.copy(alpha = 0.2f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (dos.isApproved) "APROBADO" else if (dos.isRejected) "RECHAZADO" else "PENDIENTE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (dos.isApproved) GridGreenSafe else if (dos.isRejected) CriticalCrimsonError else AlarmAmberTertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Nivel de Violencia: ${dos.violenceLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Análisis de Impacto AI:\n${dos.impactAnalysis}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextWhiteHigh, lineHeight = 15.sp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Mecánicas Violentas:\n${dos.mechanicsDescription}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray, lineHeight = 15.sp)
                        )

                        if (!dos.isApproved && !dos.isRejected) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.parentApproveDossier(dos.id, dos.gameId, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GridGreenSafe),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("AUTORIZAR", color = TacticalDarkBg, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }

                                Button(
                                    onClick = { viewModel.parentApproveDossier(dos.id, dos.gameId, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimsonError),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("RECHAZAR", color = TextWhiteHigh, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        } else if (dos.isApproved) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Anclaje de Hardware Firmado: ${dos.parentHardwareToken}",
                                style = MaterialTheme.typography.labelSmall.copy(color = GridGreenSafe, fontFamily = FontFamily.Monospace)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5.5 xCAYHUS JTC (VPN CRYPTO REVOLVER)
// ==========================================
@Composable
fun ParentJtcTab(viewModel: MainViewModel) {
    val keys = viewModel.getJtcKeys()
    val countdown by viewModel.jtcCountdownSeconds.collectAsState()

    val minutes = countdown / 60
    val seconds = countdown % 60

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "xCayhus JTC Cryptographic Protocol",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Controla la rotación de claves raíz del sistema y expulsa estaciones infectadas en ciclos mensuales de seguridad.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, CyberCyanPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Integración Base44 Cloud Auth",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0F2C1B), shape = RoundedCornerShape(4.dp))
                                .border(BorderStroke(1.dp, Color(0xFF1E5C3A)), shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CONECTADO",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Servidor de Distribución:", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(text = "xcayhus.base44.app", style = MaterialTheme.typography.bodyMedium.copy(color = TextWhiteHigh))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Application ID:", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(
                            text = "6a4fb9ca3ae5b17f143e83ec",
                            style = MaterialTheme.typography.bodyMedium.copy(color = CyberCyanPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("API Secret Key:", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(
                            text = "a9ab0f7f958b431e8b00bce6e1a74a16",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, CyberCyanPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Claves de Estación de Juego (JTC)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mes Corriente (${keys["currentMonth"]}):", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(
                            text = keys["currentKey"] ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(color = CyberCyanPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mes Próximo (${keys["nextMonth"]}):", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(
                            text = keys["nextKey"] ?: "",
                            style = MaterialTheme.typography.bodyMedium.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Período de Validez:", style = MaterialTheme.typography.bodyMedium.copy(color = TextMutedGray))
                        Text(text = keys["certValidity"] ?: "", style = MaterialTheme.typography.bodyMedium.copy(color = TextWhiteHigh))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TacticalDarkSurface),
                border = BorderStroke(1.dp, AlarmAmberTertiary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Cronómetro de Renovación Global Obligatorio",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextWhiteHigh)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Cada 4 meses se revocan globalmente los certificados de estación y se purga el sistema expulsando a todos los usuarios para evitar filtraciones físicas.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMutedGray, textAlign = TextAlign.Center, lineHeight = 16.sp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Timer rendering
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = AlarmAmberTertiary,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SIGUIENTE PURGA EN CURSO",
                        style = MaterialTheme.typography.labelSmall.copy(color = AlarmAmberTertiary, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
