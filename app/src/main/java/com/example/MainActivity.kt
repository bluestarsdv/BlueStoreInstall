package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.DeveloperHubScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel()
                
                val apps by viewModel.allApps.collectAsStateWithLifecycle()
                val libraries by viewModel.allLibraries.collectAsStateWithLifecycle()
                val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
                val isDownloading by viewModel.isDownloading.collectAsStateWithLifecycle()
                val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
                val updateLogs by viewModel.updateLogs.collectAsStateWithLifecycle()
                val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
                val appReviews by viewModel.appReviews.collectAsStateWithLifecycle()
                val appScreenshots by viewModel.appScreenshots.collectAsStateWithLifecycle()

                // Bottom Tab state (0: Explore, 1: Developer Hub)
                var currentTab by remember { mutableIntStateOf(0) }

                // Intercept back presses to close detailed app view
                BackHandler(enabled = selectedApp != null) {
                    viewModel.selectApp(null)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (selectedApp != null) {
                        val activeApp = selectedApp!!
                        AppDetailScreen(
                            app = activeApp,
                            isDownloading = isDownloading[activeApp.id] == true,
                            downloadProgress = downloadProgress[activeApp.id] ?: 0.0f,
                            screenshots = appScreenshots[activeApp.id] ?: emptyList(),
                            reviews = appReviews[activeApp.id] ?: emptyList(),
                            onBackClick = { viewModel.selectApp(null) },
                            onInstallClick = { viewModel.installApp(activeApp) },
                            onUninstallClick = { viewModel.uninstallApp(activeApp) },
                            onToggleAutoUpdate = { enabled -> viewModel.toggleAutoUpdate(activeApp, enabled) }
                        )
                    } else {
                        Scaffold(
                            topBar = {
                                CenterAlignedTopAppBar(
                                    title = {
                                        Text(
                                            text = "BLUE STORE",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 2.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background,
                                        titleContentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.statusBarsPadding()
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 8.dp,
                                    modifier = Modifier.navigationBarsPadding()
                                ) {
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Explore, contentDescription = "Explorar") },
                                        label = { Text("Loja") },
                                        selected = currentTab == 0,
                                        onClick = { currentTab = 0 },
                                        modifier = Modifier.testTag("nav_explore_tab")
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Code, contentDescription = "Desenvolvedor") },
                                        label = { Text("Dev Hub") },
                                        selected = currentTab == 1,
                                        onClick = { currentTab = 1 },
                                        modifier = Modifier.testTag("nav_dev_tab")
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                if (currentTab == 0) {
                                    ExploreScreen(
                                        apps = apps,
                                        isDownloading = isDownloading,
                                        downloadProgress = downloadProgress,
                                        onAppSelect = { viewModel.selectApp(it) },
                                        onInstallClick = { viewModel.installApp(it) }
                                    )
                                } else {
                                    DeveloperHubScreen(
                                        apps = apps,
                                        libraries = libraries,
                                        updateLogs = updateLogs,
                                        isCheckingUpdates = isCheckingUpdates,
                                        appReviews = appReviews,
                                        appScreenshots = appScreenshots,
                                        onAddAppGithub = { url, onResult -> viewModel.addCustomAppFromGithub(url, onResult) },
                                        onAddLibrary = { name, version, cat, url, desc -> viewModel.addLibrary(name, version, cat, url, desc) },
                                        onDeleteLibrary = { id -> viewModel.deleteLibrary(id) },
                                        onTriggerCheckUpdates = { viewModel.simulateBackgroundAutoUpdates() },
                                        onUpdateDescription = { appId, desc -> viewModel.updateAppDescription(appId, desc) },
                                        onUploadVersion = { appId, version, changelog -> viewModel.uploadNewAppVersion(appId, version, changelog) },
                                        onAddReply = { appId, reviewId, reply -> viewModel.addDeveloperReply(appId, reviewId, reply) },
                                        onAddScreenshot = { appId, url -> viewModel.addAppScreenshot(appId, url) },
                                        onRemoveScreenshot = { appId, url -> viewModel.removeAppScreenshot(appId, url) }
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
