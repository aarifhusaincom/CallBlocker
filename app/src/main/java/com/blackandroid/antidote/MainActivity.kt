package com.blackandroid.antidote

import android.app.role.RoleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.blackandroid.antidote.model.SettingsManager
import com.blackandroid.antidote.ui.AboutDeveloperScreen
import com.blackandroid.antidote.ui.BlockedLogsScreen
import com.blackandroid.antidote.ui.ProtectionDashboard
import com.blackandroid.antidote.ui.SeriesManagementScreen
import com.blackandroid.antidote.viewmodel.AntidoteViewModel

class MainActivity : ComponentActivity() {

    private lateinit var settingsManager: SettingsManager
    private lateinit var viewModel: AntidoteViewModel

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "App set as Default Caller ID", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permission Denied! Call blocker won't work.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsManager = SettingsManager(this)
        viewModel = ViewModelProvider(this, AntidoteViewModel.Factory(settingsManager))[AntidoteViewModel::class.java]

        requestRole()

        val permissions = mutableListOf(
            android.Manifest.permission.READ_CONTACTS,
            android.Manifest.permission.READ_CALL_LOG,
            android.Manifest.permission.WRITE_CALL_LOG
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        requestPermissions(permissions.toTypedArray(), 100)

        setContent {
            val darkTheme = isSystemInDarkTheme()
            val context = LocalContext.current
            
            val view = androidx.compose.ui.platform.LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as android.app.Activity).window
                    androidx.core.view.WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = !darkTheme
                }
            }

            val colorScheme = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                darkTheme -> darkColorScheme()
                else -> lightColorScheme()
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FuturisticMainScreen(viewModel)
                }
            }
        }
    }

    private fun requestRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as RoleManager
            if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                roleRequestLauncher.launch(intent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuturisticMainScreen(viewModel: AntidoteViewModel) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val isAntidoteServiceEnabled by viewModel.isAntidoteServiceEnabled.collectAsState()
    val isBlockUnknown by viewModel.isBlockUnknown.collectAsState()
    val isBlockSavedSeries by viewModel.isBlockSavedSeries.collectAsState()
    val isShowInLogs by viewModel.isShowInLogs.collectAsState()
    val isHangupCall by viewModel.isHangupCall.collectAsState()
    val blockedCount by viewModel.blockedCount.collectAsState()
    val blockedLogs by viewModel.blockedLogs.collectAsState()

    LaunchedEffect(isAntidoteServiceEnabled, isShowInLogs) {
        updateActiveProtectionNotification(context, isAntidoteServiceEnabled && !isShowInLogs)
    }

    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        // Landscape Mode: Content on Left, Navigation Rail on the RIGHT side, TopAppBar hidden
        Scaffold { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Main Content on Left (constrained with max width for elegant proportions)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 850.dp)
                            .fillMaxHeight()
                    ) {
                        when (selectedTab) {
                            0 -> ProtectionDashboard(
                                isAntidoteServiceEnabled = isAntidoteServiceEnabled,
                                isBlockUnknown = isBlockUnknown,
                                isBlockSavedSeries = isBlockSavedSeries,
                                isShowInLogs = isShowInLogs,
                                isHangupCall = isHangupCall,
                                blockedCount = blockedCount,
                                onAntidoteServiceChanged = { viewModel.setAntidoteService(it) },
                                onBlockUnknownChanged = { viewModel.setBlockUnknown(it) },
                                onBlockSavedSeriesChanged = { viewModel.setBlockSavedSeries(it) },
                                onShowInLogsChanged = { viewModel.setShowInLogs(it) },
                                onHangupCallChanged = { viewModel.setHangupCall(it) }
                            )
                            1 -> SeriesManagementScreen(viewModel = viewModel)
                            2 -> BlockedLogsScreen(blockedLogs = blockedLogs)
                            3 -> AboutDeveloperScreen()
                        }
                    }
                }

                // Navigation Rail on the Right Side (Scrollable)
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .widthIn(min = 90.dp, max = 110.dp)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Security, contentDescription = null) },
                            label = { Text("Protection") },
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Category, contentDescription = null) },
                            label = { Text("Series") },
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.History, contentDescription = null) },
                            label = { Text("Logs (${blockedCount})") },
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        NavigationRailItem(
                            icon = { Icon(Icons.Default.Info, contentDescription = null) },
                            label = { Text("About") },
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    } else {
        // Portrait Mode: Bottom Navigation Bar
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Antidote",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Security, contentDescription = null) },
                        label = { Text("Protection") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Category, contentDescription = null) },
                        label = { Text("Series") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("Logs ($blockedCount)") },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Info, contentDescription = null) },
                        label = { Text("About") },
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 850.dp)
                        .fillMaxHeight()
                ) {
                    when (selectedTab) {
                        0 -> ProtectionDashboard(
                            isAntidoteServiceEnabled = isAntidoteServiceEnabled,
                            isBlockUnknown = isBlockUnknown,
                            isBlockSavedSeries = isBlockSavedSeries,
                            isShowInLogs = isShowInLogs,
                            isHangupCall = isHangupCall,
                            blockedCount = blockedCount,
                            onAntidoteServiceChanged = { viewModel.setAntidoteService(it) },
                            onBlockUnknownChanged = { viewModel.setBlockUnknown(it) },
                            onBlockSavedSeriesChanged = { viewModel.setBlockSavedSeries(it) },
                            onShowInLogsChanged = { viewModel.setShowInLogs(it) },
                            onHangupCallChanged = { viewModel.setHangupCall(it) }
                        )
                        1 -> SeriesManagementScreen(viewModel = viewModel)
                        2 -> BlockedLogsScreen(blockedLogs = blockedLogs)
                        3 -> AboutDeveloperScreen()
                    }
                }
            }
        }
    }
}

fun updateActiveProtectionNotification(context: Context, show: Boolean) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channelId = "call_blocker_active_channel"

    if (show) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "Call Blocker Status",
                android.app.NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when call blocker is active and hiding call logs"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Antidote Active 🛡️")
            .setContentText("Call blocker is active. Blocked calls are hidden from logs.")
            .setOngoing(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            notificationManager.notify(999, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else {
        try {
            notificationManager.cancel(999)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
