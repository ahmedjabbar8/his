package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.*
import com.example.ui.theme.BiometricGreenTertiary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SyndicateAmberSecondary

class MainActivity : ComponentActivity() {
    
    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkMode.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDarkTheme) {
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                
                var isOnline by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    while (true) {
                        isOnline = viewModel.syncService.isNetworkAvailable()
                        kotlinx.coroutines.delay(4000)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    // Light/Dark mode toggle button
                                    IconButton(
                                        onClick = { viewModel.toggleDarkMode() },
                                        modifier = Modifier.padding(end = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = if (isDarkTheme) "الوضع النهاري" else "الوضع الليلي",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    // Live network connectivity indicator
                                    Card(
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isOnline) {
                                                BiometricGreenTertiary.copy(alpha = 0.15f)
                                            } else {
                                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                                            }
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (isOnline) "متصل بالإنترنت" else "يعمل أوفلاين كلياً",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOnline) BiometricGreenTertiary else MaterialTheme.colorScheme.error,
                                                fontSize = 10.sp
                                            )
                                            Icon(
                                                imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                                contentDescription = null,
                                                tint = if (isOnline) BiometricGreenTertiary else MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "مهندسين ذي قار ٧٥٠",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        AppNavigation(
                            currentScreen = currentScreen,
                            onTabSelected = { selectedScreen ->
                                viewModel.navigateTo(selectedScreen)
                            }
                        )
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(
                            targetState = currentScreen,
                            label = "ScreenTransition"
                        ) { screen ->
                            when (screen) {
                                AppScreen.HOME -> HomeScreen(viewModel = viewModel)
                                AppScreen.REGISTER_MEMBER -> MemberRegistrationScreen(viewModel = viewModel)
                                AppScreen.CREATE_EVENT -> EventCreationScreen(viewModel = viewModel)
                                AppScreen.ATTENDANCE_SCANNER -> BiometricAttendanceScreen(viewModel = viewModel)
                                AppScreen.DASHBOARD -> ModeratorDashboardScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
