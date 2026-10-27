package ai.aaspas.callblocker

//package com.example.callblocker

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ai.aaspas.callblocker.SettingsManager

class MainActivity : ComponentActivity() {

    private lateinit var settingsManager: SettingsManager

    // Default Caller ID Role Request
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

        requestRole() // App open hote hi Role request karein
//        requestPermissions(arrayOf(android.Manifest.permission.READ_CONTACTS), 100)
// Nayi permissions request karein
//        requestPermissionsLauncher.launch(
//            arrayOf(
//                android.Manifest.permission.READ_CONTACTS,
//                android.Manifest.permission.READ_CALL_LOG,
//                android.Manifest.permission.WRITE_CALL_LOG
//            )
//        )

        requestPermissions(arrayOf(android.Manifest.permission.READ_CONTACTS,
               android.Manifest.permission.READ_CALL_LOG,
               android.Manifest.permission.WRITE_CALL_LOG), 100)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CallBlockerScreen(settingsManager)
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

@Composable
fun CallBlockerScreen(settingsManager: SettingsManager) {
    val coroutineScope = rememberCoroutineScope()

    // DataStore se state collect karein
    val isBlockUnknown by settingsManager.blockUnknownFlow.collectAsState(initial = false)
    val isShowInLogs by settingsManager.showInLogsFlow.collectAsState(initial = false)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Call Blocker Settings", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        // Block Unknown Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Block Unknown Numbers", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = isBlockUnknown,
                onCheckedChange = { isChecked ->
                    coroutineScope.launch {
                        settingsManager.setBlockUnknown(isChecked)
                    }
                }
            )
        }
//        Text(text = "Block Unknown is : $isBlockUnknown ", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(16.dp))

        // Show in Logs Switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Show Blocked Calls in Logs", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = isShowInLogs,
                onCheckedChange = { isChecked ->
                    coroutineScope.launch {
                        settingsManager.setShowInLogs(isChecked)
                    }
                }
            )
        }
//        Text(text = "Show Blocked Logs is : $isShowInLogs", style = MaterialTheme.typography.bodyLarge)
    }
}