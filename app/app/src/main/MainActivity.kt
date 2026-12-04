package com.ffgamingpanel.app

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ==========================================
// 1. COLOR PALETTE & THEME
// ==========================================
val BgBlack = Color(0xFF09090B)
val SurfaceDark = Color(0xFF141418)
val SurfaceElevated = Color(0xFF1E1E24)
val CrimsonRed = Color(0xFFFF1E2D)
val DarkCrimson = Color(0xFF8A0B14)
val TextPrimary = Color(0xFFF4F4F6)
val TextSecondary = Color(0xFFA1A1AA)
val SuccessGreen = Color(0xFF10B981)
val BorderSubtle = Color(0xFF27272A)

private val GamingColorScheme = darkColorScheme(
    primary = CrimsonRed,
    onPrimary = Color.White,
    background = BgBlack,
    surface = SurfaceDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderSubtle
)

// ==========================================
// 2. PERSISTENT LOCAL STORAGE (SharedPrefs)
// ==========================================
class PanelStorage(context: Context) {
    private val prefs = context.getSharedPreferences("ff_gaming_panel_prefs", Context.MODE_PRIVATE)

    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var username: String
        get() = prefs.getString("username", "Survivor_FF") ?: "Survivor_FF"
        set(value) = prefs.edit().putString("username", value).apply()

    var email: String
        get() = prefs.getString("email", "") ?: ""
        set(value) = prefs.edit().putString("email", value).apply()

    var playerUid: String
        get() = prefs.getString("player_uid", "124578963") ?: "124578963"
        set(value) = prefs.edit().putString("player_uid", value).apply()

    var serverRegion: String
        get() = prefs.getString("server_region", "India") ?: "India"
        set(value) = prefs.edit().putString("server_region", value).apply()

    var preferredRole: String
        get() = prefs.getString("preferred_role", "Rusher / One-Tap") ?: "Rusher / One-Tap"
        set(value) = prefs.edit().putString("preferred_role", value).apply()

    fun saveSensitivity(key: String, value: Int) {
        prefs.edit().putInt("sens_$key", value).apply()
    }

    fun getSensitivity(key: String, default: Int): Int {
        return prefs.getInt("sens_$key", default)
    }

    var selectedHud: String
        get() = prefs.getString("selected_hud", "3-Finger Claw") ?: "3-Finger Claw"
        set(value) = prefs.edit().putString("selected_hud", value).apply()

    var selectedGraphics: String
        get() = prefs.getString("selected_graphics", "Standard + High FPS") ?: "Standard + High FPS"
        set(value) = prefs.edit().putString("selected_graphics", value).apply()

    fun saveChecklistState(id: String, checked: Boolean) {
        prefs.edit().putBoolean("check_$id", checked).apply()
    }

    fun getChecklistState(id: String): Boolean {
        return prefs.getBoolean("check_$id", false)
    }
}

// ==========================================
// 3. NAVIGATION ROUTES & MODELS
// ==========================================
enum class ScreenRoute(val title: String) {
    AUTH("Account Access"),
    DASHBOARD("FF GAMING PANEL"),
    PROFILE("Player Profile & UID"),
    SENSITIVITY("Sensitivity Settings"),
    CUSTOM_HUD("Custom HUD Guide"),
    DPI_GUIDE("DPI Calculator & Guide"),
    HEADSHOT_TRAINING("Headshot Training"),
    DRAG_TIPS("Drag Headshot Tips"),
    GRAPHICS("Graphics Settings"),
    FPS_OPTIMIZATION("FPS Optimization"),
    PERFORMANCE_TIPS("Performance Tips"),
    DEVICE_INFO("Device Information"),
    SETTINGS_ABOUT("Settings & About")
}

data class DashboardFeature(
    val route: ScreenRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

// ==========================================
// 4. MAIN ACTIVITY
// ==========================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = PanelStorage(this)

        setContent {
            MaterialTheme(colorScheme = GamingColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgBlack
                ) {
                    FFGamingPanelApp(storage)
                }
            }
        }
    }
}

@Composable
fun FFGamingPanelApp(storage: PanelStorage) {
    var currentScreen by remember {
        mutableStateOf(if (storage.isLoggedIn) ScreenRoute.DASHBOARD else ScreenRoute.AUTH)
    }

    BackHandler(enabled = currentScreen != ScreenRoute.DASHBOARD && currentScreen != ScreenRoute.AUTH) {
        currentScreen = ScreenRoute.DASHBOARD
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn() + slideInHorizontally { it / 6 } togetherWith fadeOut()
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            ScreenRoute.AUTH -> AuthScreen(
                storage = storage,
                onAuthSuccess = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.DASHBOARD -> DashboardScreen(
                storage = storage,
                onNavigate = { currentScreen = it }
            )
            ScreenRoute.PROFILE -> ProfileAndUidScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.SENSITIVITY -> SensitivityScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.CUSTOM_HUD -> CustomHudScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.DPI_GUIDE -> DpiGuideScreen(
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.HEADSHOT_TRAINING -> HeadshotTrainingScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.DRAG_TIPS -> DragHeadshotTipsScreen(
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.GRAPHICS -> GraphicsSettingsScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.FPS_OPTIMIZATION -> FpsOptimizationScreen(
                storage = storage,
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.PERFORMANCE_TIPS -> PerformanceTipsScreen(
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.DEVICE_INFO -> DeviceInfoScreen(
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
            ScreenRoute.SETTINGS_ABOUT -> SettingsAboutScreen(
                storage = storage,
                onLogout = {
                    storage.isLoggedIn = false
                    currentScreen = ScreenRoute.AUTH
                },
                onBack = { currentScreen = ScreenRoute.DASHBOARD }
            )
        }
    }
}

// ==========================================
// 5. REUSABLE GAMING UI COMPONENTS
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamingScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = BgBlack,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(20.dp)
                                .background(CrimsonRed, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = title.uppercase(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = CrimsonRed
                            )
                        }
                    }
                },
                actions = actions
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

@Composable
fun GamingCard(
    modifier: Modifier = Modifier,
    highlightBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(
            width = if (highlightBorder) 1.5.dp else 1.dp,
            color = if (highlightBorder) CrimsonRed else BorderSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun CrimsonButton(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = Color.White
        )
    }
}

// ==========================================
// 6. FEATURE 1: LOGIN & REGISTRATION SCREEN
// ==========================================
@Composable
fun AuthScreen(storage: PanelStorage, onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    var isRegisterMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF230508), BgBlack, BgBlack)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CrimsonRed.copy(alpha = 0.15f))
                .border(2.dp, CrimsonRed, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = null,
                tint = CrimsonRed,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "FF GAMING PANEL",
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Tactical HUD, Sensitivity & Device Optimizer",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Mode Toggle Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceDark)
                .padding(4.dp)
        ) {
            listOf("Login" to false, "Register" to true).forEach { (label, mode) ->
                val active = isRegisterMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CrimsonRed else Color.Transparent)
                        .clickable { isRegisterMode = mode }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label.uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        GamingCard {
            if (isRegisterMode) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uid,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) uid = it },
                    label = { Text("Free Fire UID (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email or Player ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            CrimsonButton(
                text = if (isRegisterMode) "Create Player Account" else "Enter Gaming Panel",
                icon = Icons.Default.Bolt,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (email.isBlank() || password.length < 4) {
                    Toast.makeText(context, "Enter valid email and 4+ char password", Toast.LENGTH_SHORT).show()
                } else {
                    if (isRegisterMode && username.isNotBlank()) {
                        storage.username = username.trim()
                    } else if (storage.username == "Survivor_FF") {
                        storage.username = email.substringBefore("@").ifBlank { "ProPlayer" }
                    }
                    if (uid.isNotBlank()) storage.playerUid = uid
                    storage.email = email.trim()
                    storage.isLoggedIn = true
                    onAuthSuccess()
                }
            }
        }
    }
}

// ==========================================
// 7. MAIN DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(
    storage: PanelStorage,
    onNavigate: (ScreenRoute) -> Unit
) {
    val features = remember {
        listOf(
            DashboardFeature(ScreenRoute.PROFILE, "Player Profile & UID", "Manage IGN, UID & Region", Icons.Default.Person),
            DashboardFeature(ScreenRoute.SENSITIVITY, "Sensitivity Settings", "200-scale aim presets", Icons.Default.MyLocation),
            DashboardFeature(ScreenRoute.CUSTOM_HUD, "Custom HUD Guide", "2, 3 & 4-finger claw layouts", Icons.Default.Gamepad),
            DashboardFeature(ScreenRoute.DPI_GUIDE, "DPI Guide", "Safe pointer speed & width", Icons.Default.Speed),
            DashboardFeature(ScreenRoute.HEADSHOT_TRAINING, "Headshot Training", "Daily drill checklist", Icons.Default.TrackChanges),
            DashboardFeature(ScreenRoute.DRAG_TIPS, "Drag Headshot Tips", "J-drag & rotation mechanics", Icons.Default.SwipeUp),
            DashboardFeature(ScreenRoute.GRAPHICS, "Graphics Settings", "Balanced visual presets", Icons.Default.DisplaySettings),
            DashboardFeature(ScreenRoute.FPS_OPTIMIZATION, "FPS Optimization", "Eliminate frame drops", Icons.Default.RocketLaunch),
            DashboardFeature(ScreenRoute.PERFORMANCE_TIPS, "Performance Tips", "Thermal & network stability", Icons.Default.Memory),
            DashboardFeature(ScreenRoute.DEVICE_INFO, "Device Information", "Live RAM, CPU & OS specs", Icons.Default.Smartphone),
            DashboardFeature(ScreenRoute.SETTINGS_ABOUT, "Settings & About", "Fair-play policy & logout", Icons.Default.
