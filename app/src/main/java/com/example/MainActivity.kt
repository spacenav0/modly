package com.example

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import android.net.Uri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent()
            }
        }
    }
}

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Setup permission launcher for POST_NOTIFICATIONS (required on Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(context, "¡Notificaciones activadas!", Toast.LENGTH_SHORT).show()
            showWelcomeNotification(context)
        } else {
            Toast.makeText(context, "Permiso de notificaciones denegado", Toast.LENGTH_SHORT).show()
        }
    }

    // Launch permission dialog request gracefully when entering the app
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isPermissionGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!isPermissionGranted) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                showWelcomeNotification(context)
            }
        } else {
            // Android < 13 has notifications enabled by default, send immediately
            showWelcomeNotification(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Upper Branding Section (Fills remaining space, displaying the custom illustration)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://adalo-uploads.imgix.net/223cc047dc6a583374747124f3aa1748d65c6d600b4d2cbee8b635aa3cf746c0.png?auto=format&q=20")
                    .crossfade(true)
                    .build(),
                contentDescription = "Welcome Design Illustration",
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight()
                    .offset(y = 50.dp) // Bajada para que parezca salir desde detrás del modal azul
                    .testTag("welcome_illustration"),
                contentScale = ContentScale.Fit
            )
        }

        // Fixed Brand Bottom Card ("Azulito")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding() // Handled properly for Android systems
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D6EFD), // Modly "Azulito" sapphire/royal blue
                            Color(0xFF0A58CA)  // Deeper rich digital blue
                        )
                    )
                )
                .padding(horizontal = 26.dp, vertical = 28.dp)
                .testTag("bottom_welcome_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle visual drag indicator separator
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Heading: Servicios Digitales
                Text(
                    text = stringResource(id = R.string.welcome_title),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.testTag("welcome_card_title")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle: Encuentra a los mejores profesionales para tus proyectos
                Text(
                    text = stringResource(id = R.string.welcome_subtitle),
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.testTag("welcome_card_subtitle")
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Iniciar Sesión button (Pure clean white background with the main brand color text)
                Button(
                    onClick = onNavigateToLogin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0D6EFD)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_button"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_login),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.25.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Soy Nuevo (Crear Cuenta) button (Outlined border stroke in clean white)
                OutlinedButton(
                    onClick = onNavigateToRegister,
                    border = BorderStroke(1.5.dp, Color.White),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("register_button")
                ) {
                    Text(
                        text = stringResource(id = R.string.btn_register),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.25.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Helpful tip note at the bottom: "Crea una cuenta si eres nuevo"
                Text(
                    text = stringResource(id = R.string.create_account_tip),
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.15.sp,
                    modifier = Modifier.testTag("create_account_tip_text")
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    MyApplicationTheme {
        WelcomeScreen()
    }
}

fun showWelcomeNotification(context: Context) {
    val sharedPrefs = context.getSharedPreferences("modly_prefs", Context.MODE_PRIVATE)
    val isFirstTime = sharedPrefs.getBoolean("is_first_time", true)
    if (!isFirstTime) {
        return // Only send once
    }

    val channelId = "modly_welcome_channel"
    val notificationId = 1001

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "Bienvenido a Modly"
        val descriptionText = "Notificaciones de bienvenida para la aplicación Modly"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = descriptionText
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    // Check we have permission before notifying on Android 13+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
    }

    // Intent to open MainActivity when the notification is clicked
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }

    // Handle flag immutability requirement for Android M+ (6.0) and S+ (12)
    val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    } else {
        PendingIntent.FLAG_UPDATE_CURRENT
    }

    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        intent,
        pendingIntentFlags
    )

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.icono)
        .setContentTitle("¡Te damos la bienvenida a Modly! 👋")
        .setContentText("Encuentra a los mejores profesionales para tus proyectos aquí.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    try {
        notificationManager.notify(notificationId, builder.build())
        // Save flag so this is never requested or sent again
        sharedPrefs.edit().putBoolean("is_first_time", false).apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

// NAVIGATION STATE
sealed class AppScreen {
    object Welcome : AppScreen()
    object Login : AppScreen()
    object Register : AppScreen()
    data class Home(val userEmail: String, val userName: String, val userAvatar: String) : AppScreen()
}

// PROGRAMMATIC FIREBASE INITIALIZATION HELPER
object FirebaseInitializer {
    private var isFirebaseInitialized = false

    fun getAuth(context: Context): FirebaseAuth? {
        if (!isFirebaseInitialized) {
            try {
                // Try standard resource config initialization (default google-services.json)
                FirebaseApp.initializeApp(context)
                isFirebaseInitialized = true
            } catch (e: Exception) {
                // Programs programmatic fallback dynamic initialization if JSON config is not included
                try {
                    val options = FirebaseOptions.Builder()
                        .setApplicationId("1:599818815124:android:f777690c-c860-4093-a613-bddf07e4a771")
                        .setApiKey("AIzaSyDummyKeyForInitializationOnly")
                        .setProjectId("aistudio-modly-app")
                        .build()
                    FirebaseApp.initializeApp(context, options)
                    isFirebaseInitialized = true
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
        return if (isFirebaseInitialized) {
            try {
                FirebaseAuth.getInstance()
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
}

// MAIN COMPOSE APP WRAPPER (NAVIGATION HANDLER)
@Composable
fun MainAppContent() {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Welcome) }
    val context = LocalContext.current

    // Check pre-existing logged-in user at launch
    LaunchedEffect(Unit) {
        val auth = FirebaseInitializer.getAuth(context)
        val currentUser = auth?.currentUser
        if (currentUser != null) {
            currentScreen = AppScreen.Home(
                userEmail = currentUser.email ?: "",
                userName = currentUser.displayName ?: "Usuario de Modly",
                userAvatar = currentUser.photoUrl?.toString() ?: ""
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White
    ) { innerPadding ->
        when (val screen = currentScreen) {
            is AppScreen.Welcome -> {
                WelcomeScreen(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateToLogin = { currentScreen = AppScreen.Login },
                    onNavigateToRegister = { currentScreen = AppScreen.Register }
                )
            }
            is AppScreen.Login -> {
                LoginScreen(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateBack = { currentScreen = AppScreen.Welcome },
                    onNavigateToRegister = { currentScreen = AppScreen.Register },
                    onLoginSuccess = { email, name, avatar ->
                        currentScreen = AppScreen.Home(email, name, avatar)
                    }
                )
            }
            is AppScreen.Register -> {
                RegisterScreen(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateBack = { currentScreen = AppScreen.Welcome },
                    onNavigateToLogin = { currentScreen = AppScreen.Login },
                    onRegisterSuccess = { email, name, avatar ->
                        currentScreen = AppScreen.Home(email, name, avatar)
                    }
                )
            }
            is AppScreen.Home -> {
                HomeScreen(
                    userEmail = screen.userEmail,
                    userName = screen.userName,
                    userAvatar = screen.userAvatar,
                    modifier = Modifier.padding(innerPadding),
                    onSignOut = {
                        val auth = FirebaseInitializer.getAuth(context)
                        auth?.signOut()
                        currentScreen = AppScreen.Welcome
                    }
                )
            }
        }
    }
}

// LOGIN SCREEN COMPOSABLE
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF0D6EFD),
        unfocusedBorderColor = Color(0xFF0D6EFD),
        focusedLabelColor = Color(0xFF0D6EFD),
        unfocusedLabelColor = Color(0xFF64748B),
        focusedTextColor = Color(0xFF0F172A),
        unfocusedTextColor = Color(0xFF0F172A),
        focusedPlaceholderColor = Color(0xFF94A3B8),
        unfocusedPlaceholderColor = Color(0xFF94A3B8),
        focusedLeadingIconColor = Color(0xFF0D6EFD),
        unfocusedLeadingIconColor = Color(0xFF0D6EFD),
        focusedTrailingIconColor = Color(0xFF0D6EFD),
        unfocusedTrailingIconColor = Color(0xFF0D6EFD)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Image(
            painter = painterResource(id = R.drawable.icono),
            contentDescription = "Logo de Modly",
            modifier = Modifier
                .size(100.dp)
                .testTag("login_logo"),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Iniciar Sesión",
            color = Color(0xFF0F172A),
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.testTag("login_title")
        )

        Text(
            text = "Ingresa a tu cuenta profesional de Modly",
            color = Color(0xFF64748B),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMsg = "" },
            label = { Text("Correo electrónico") },
            placeholder = { Text("correo@ejemplo.com") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Email"
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMsg = "" },
            label = { Text("Contraseña") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock"
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Info else Icons.Default.Warning,
                        contentDescription = "Toggle password visibility"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Remember me / Forgot Password row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0D6EFD)),
                    modifier = Modifier.testTag("login_remember_checkbox")
                )
                Text(
                    text = "Recuérdame",
                    color = Color(0xFF475569),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "¿Olvidaste tu contraseña?",
                color = Color(0xFF0D6EFD),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable {
                        if (email.isEmpty()) {
                            Toast.makeText(context, "Ingresa tu correo primero", Toast.LENGTH_LONG).show()
                        } else {
                            val auth = FirebaseInitializer.getAuth(context)
                            if (auth != null) {
                                auth.sendPasswordResetEmail(email)
                                    .addOnCompleteListener { task ->
                                        if (task.isSuccessful) {
                                            Toast.makeText(context, "Correo de recuperación enviado", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Error: ${task.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                            } else {
                                Toast.makeText(context, "Error al iniciar Firebase", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .testTag("forgot_password_button")
            )
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMsg,
                color = Color.Red,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("login_error_text")
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Sign In Submit
        Button(
            onClick = {
                if (email.isEmpty() || password.isEmpty()) {
                    errorMsg = "Por favor completa todos los campos"
                    return@Button
                }
                isLoading = true
                performFirebaseLogin(
                    context = context,
                    emailState = email,
                    passwordState = password,
                    onSuccess = { email, name, avatarUrl ->
                        isLoading = false
                        onLoginSuccess(email, name, avatarUrl)
                    },
                    onFailure = { error ->
                        isLoading = false
                        errorMsg = error
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0D6EFD),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_login_button"),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = "Iniciar Sesión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Switch to sign up link
        Row {
            Text(
                text = "¿No tienes una cuenta? ",
                color = Color(0xFF64748B),
                fontSize = 14.sp
            )
            Text(
                text = "Regístrate aquí",
                color = Color(0xFF0D6EFD),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToRegister() }.testTag("switch_to_register")
            )
        }
    }
}

// REGISTER SCREEN COMPOSABLE
@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF0D6EFD),
        unfocusedBorderColor = Color(0xFF0D6EFD),
        focusedLabelColor = Color(0xFF0D6EFD),
        unfocusedLabelColor = Color(0xFF64748B),
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        focusedPlaceholderColor = Color(0xFF94A3B8),
        unfocusedPlaceholderColor = Color(0xFF94A3B8),
        focusedLeadingIconColor = Color(0xFF0D6EFD),
        unfocusedLeadingIconColor = Color(0xFF0D6EFD),
        focusedTrailingIconColor = Color(0xFF0D6EFD),
        unfocusedTrailingIconColor = Color(0xFF0D6EFD)
    )

    val avatars = listOf(
        "https://img.magnific.com/psd-gratis/ilustracion-3d-avatar-o-perfil-humano_23-2150671116.jpg",
        "https://img.magnific.com/psd-gratis/ilustracion-3d-avatar-o-perfil-humano_23-2150671134.jpg",
        "https://img.magnific.com/psd-gratis/ilustracion-3d-avatar-o-perfil-humano_23-2150671136.jpg",
        "https://img.magnific.com/psd-gratis/ilustracion-3d-avatar-o-perfil-humano_23-2150671128.jpg"
    )
    var selectedAvatar by remember { mutableStateOf(avatars[0]) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Crear Cuenta",
            color = Color(0xFF0F172A),
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            modifier = Modifier.testTag("register_title")
        )

        Text(
            text = "Selecciona tu foto de perfil de los disponibles y completa tus datos",
            color = Color(0xFF64748B),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Avatar Selection
        Text(
            text = "Elige tu avatar de perfil:",
            color = Color(0xFF475569),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            avatars.forEachIndexed { index, avatarUrl ->
                val isSelected = selectedAvatar == avatarUrl
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0D6EFD) else Color(0xFFE2E8F0),
                            shape = CircleShape
                        )
                        .clickable { selectedAvatar = avatarUrl }
                        .testTag("avatar_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(avatarUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Avatar ${index + 1}",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0D6EFD))
                                .align(Alignment.BottomEnd),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Active",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMsg = "" },
            label = { Text("Nombre completo") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Nombre completo"
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_name_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMsg = "" },
            label = { Text("Correo electrónico") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Email"
                )
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_email_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMsg = "" },
            label = { Text("Contraseña") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Contraseña"
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_password_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Repeat Password
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; errorMsg = "" },
            label = { Text("Repetir contraseña") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Repetir Contraseña"
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("register_confirm_password_input"),
            shape = RoundedCornerShape(12.dp),
            colors = inputColors
        )

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMsg,
                color = Color.Red,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("register_error_text")
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Submit Button
        Button(
            onClick = {
                if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    errorMsg = "Por favor completa todos los campos"
                    return@Button
                }
                if (password != confirmPassword) {
                    errorMsg = "Las contraseñas no coinciden"
                    return@Button
                }
                if (password.length < 6) {
                    errorMsg = "La contraseña debe tener al menos 6 caracteres"
                    return@Button
                }
                isLoading = true
                performFirebaseRegister(
                    context = context,
                    nameState = name,
                    emailState = email,
                    passwordState = password,
                    avatarUrl = selectedAvatar,
                    onSuccess = { email, name, avatarUrl ->
                        isLoading = false
                        onRegisterSuccess(email, name, avatarUrl)
                    },
                    onFailure = { error ->
                        isLoading = false
                        errorMsg = error
                    }
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF0D6EFD),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_register_button"),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = "Registrarme",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Switch to Iniciar Sesion link
        Row {
            Text(
                text = "¿Ya tienes una cuenta? ",
                color = Color(0xFF64748B),
                fontSize = 14.sp
            )
            Text(
                text = "Inicia sesión",
                color = Color(0xFF0D6EFD),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToLogin() }.testTag("switch_to_login")
            )
        }
    }
}

// HOME DASHBOARD COMPOSABLE
@Composable
fun HomeScreen(
    userEmail: String,
    userName: String,
    userAvatar: String,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        // Avatar Layout
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .border(4.dp, Color(0xFF0D6EFD), CircleShape)
                .background(Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            if (userAvatar.isNotEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(userAvatar)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Foto de Perfil",
                    modifier = Modifier
                        .size(122.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Perfil",
                    tint = Color(0xFF0D6EFD),
                    modifier = Modifier.size(80.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¡Hola, $userName! 👋",
            color = Color(0xFF0F172A),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("home_welcome_title")
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = userEmail,
            color = Color(0xFF64748B),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("home_user_email")
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Success Connection Information Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFE0F2FE))
                .border(1.dp, Color(0xFF7DD3FC), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0D6EFD)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Completo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Conectado a Firebase",
                        color = Color(0xFF0369A1),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tu perfil y autenticación se sincronizan en la nube en tiempo real.",
                        color = Color(0xFF0E7490),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Sign Out Button
        Button(
            onClick = onSignOut,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("logout_button")
        ) {
            Text(
                text = "Cerrar Sesión",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
        }
    }
}

// SAFE BACKGROUND FIREBASE HANDLERS
private fun performFirebaseLogin(
    context: Context,
    emailState: String,
    passwordState: String,
    onSuccess: (String, String, String) -> Unit,
    onFailure: (String) -> Unit
) {
    val auth = FirebaseInitializer.getAuth(context)
    if (auth == null) {
        onFailure("No se pudo iniciar Firebase. Verifica tu configuración.")
        return
    }
    auth.signInWithEmailAndPassword(emailState, passwordState)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                onSuccess(
                    user?.email ?: "",
                    user?.displayName ?: "Usuario de Modly",
                    user?.photoUrl?.toString() ?: ""
                )
            } else {
                val errorMsg = task.exception?.localizedMessage ?: "Error desconocido al iniciar sesión"
                onFailure(errorMsg)
            }
        }
}

private fun performFirebaseRegister(
    context: Context,
    nameState: String,
    emailState: String,
    passwordState: String,
    avatarUrl: String,
    onSuccess: (String, String, String) -> Unit,
    onFailure: (String) -> Unit
) {
    val auth = FirebaseInitializer.getAuth(context)
    if (auth == null) {
        onFailure("No se pudo iniciar Firebase. Verifica tu configuración.")
        return
    }
    auth.createUserWithEmailAndPassword(emailState, passwordState)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(nameState)
                    .setPhotoUri(Uri.parse(avatarUrl))
                    .build()
                user?.updateProfile(profileUpdates)
                    ?.addOnCompleteListener { profileTask ->
                        showWelcomeNotification(context)
                        onSuccess(
                            user.email ?: "",
                            nameState,
                            avatarUrl
                        )
                    } ?: run {
                        showWelcomeNotification(context)
                        onSuccess(user?.email ?: "", nameState, avatarUrl)
                    }
            } else {
                val errorMsg = task.exception?.localizedMessage ?: "Error al registrar la cuenta"
                onFailure(errorMsg)
            }
        }
}

