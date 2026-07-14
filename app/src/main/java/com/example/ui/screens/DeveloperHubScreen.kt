package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LibraryEntity
import com.example.data.AppEntity
import com.example.data.DeveloperReview
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.BluePrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperHubScreen(
    apps: List<AppEntity>,
    libraries: List<LibraryEntity>,
    updateLogs: List<String>,
    isCheckingUpdates: Boolean,
    appReviews: Map<String, List<DeveloperReview>>,
    appScreenshots: Map<String, List<String>>,
    onAddAppGithub: (String, (Boolean, String) -> Unit) -> Unit,
    onAddLibrary: (name: String, version: String, category: String, repoUrl: String, description: String) -> Unit,
    onDeleteLibrary: (Int) -> Unit,
    onTriggerCheckUpdates: () -> Unit,
    onUpdateDescription: (appId: String, description: String) -> Unit,
    onUploadVersion: (appId: String, version: String, changelog: String) -> Unit,
    onAddReply: (appId: String, reviewId: String, replyText: String) -> Unit,
    onAddScreenshot: (appId: String, url: String) -> Unit,
    onRemoveScreenshot: (appId: String, url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var githubUrlInput by remember { mutableStateOf("") }
    var submitStatusMessage by remember { mutableStateOf("") }
    var isSuccessStatus by remember { mutableStateOf(true) }
    var isSubmittingApp by remember { mutableStateOf(false) }

    // Library Input Dialog States
    var showAddLibDialog by remember { mutableStateOf(false) }
    var libName by remember { mutableStateOf("") }
    var libVersion by remember { mutableStateOf("") }
    var libCategory by remember { mutableStateOf("Biblioteca Geral") }
    var libRepoUrl by remember { mutableStateOf("") }
    var libDescription by remember { mutableStateOf("") }

    val categoriesList = listOf("Banco de Dados", "Rede e API", "Carregamento de Imagem", "Concorrência", "Interface e UI", "Segurança")

    var activeDevTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeDevTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Tab(
                selected = activeDevTab == 0,
                onClick = { activeDevTab = 0 },
                text = { Text("SDK & Ferramentas", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Build, contentDescription = null) },
                modifier = Modifier.testTag("dev_tab_sdk_tools")
            )
            Tab(
                selected = activeDevTab == 1,
                onClick = { activeDevTab = 1 },
                text = { Text("Painel do App", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                modifier = Modifier.testTag("dev_tab_dashboard")
            )
        }

        if (activeDevTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
        // Title Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.DeveloperMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Text(
                    text = "Área do Desenvolvedor",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Cadastre aplicativos via GitHub, gerencie bibliotecas de dependência e controle atualizações automáticas silenciosas.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
                lineHeight = 16.sp
            )
        }

        // Section 1: Submit App via GitHub
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Cadastrar Aplicativo do GitHub", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text(
                        text = "Insira o link de qualquer repositório público do GitHub contendo um aplicativo Android para indexá-lo localmente na Blue Store.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )

                    OutlinedTextField(
                        value = githubUrlInput,
                        onValueChange = { githubUrlInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_github_input"),
                        placeholder = { Text("https://github.com/usuario/repositorio", fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )

                    Button(
                        onClick = {
                            if (githubUrlInput.isBlank()) {
                                submitStatusMessage = "Por favor, digite o endereço do repositório."
                                isSuccessStatus = false
                                return@Button
                            }
                            isSubmittingApp = true
                            submitStatusMessage = ""
                            onAddAppGithub(githubUrlInput) { success, message ->
                                isSubmittingApp = false
                                isSuccessStatus = success
                                submitStatusMessage = message
                                if (success) githubUrlInput = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_github_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isSubmittingApp
                    ) {
                        if (isSubmittingApp) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Acessando GitHub...")
                        } else {
                            Icon(Icons.Default.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Importar Repositório", fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = submitStatusMessage.isNotBlank()) {
                        Text(
                            text = submitStatusMessage,
                            color = if (isSuccessStatus) AccentGreen else AccentRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSuccessStatus) AccentGreen.copy(alpha = 0.08f) else AccentRed.copy(alpha = 0.08f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // Section 2: Simulated Logs Console
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Console de Compilação & Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        IconButton(
                            onClick = onTriggerCheckUpdates,
                            enabled = !isCheckingUpdates,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    RoundedCornerShape(8.dp)
                                )
                                .size(32.dp)
                                .testTag("run_updates_button")
                        ) {
                            if (isCheckingUpdates) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp, color = MaterialTheme.colorScheme.primary)
                            } else {
                                Icon(Icons.Outlined.PlayCircle, contentDescription = "Verificar", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Text(
                        text = "Logs de depuração em tempo real mostrando atividades automáticas, conexões com CDN e rotinas de compilação da SDK.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )

                    // Monospace logs terminal
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF070C1B))
                            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            reverseLayout = false
                        ) {
                            items(updateLogs) { log ->
                                Text(
                                    text = log,
                                    color = if (log.contains("Sucesso") || log.contains("sucedido") || log.contains("concluída")) AccentGreen 
                                            else if (log.contains("Iniciando") || log.contains("Baixando")) AccentCyan 
                                            else Color(0xFFD0D1D5),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Library Dependencies Manager
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.LibraryBooks, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Gerenciar Bibliotecas SDK", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                
                Button(
                    onClick = { showAddLibDialog = true },
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("add_library_fab"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Biblioteca", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List of Libraries
        if (libraries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhuma biblioteca SDK cadastrada.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(libraries) { lib ->
                LibraryItemCard(
                    library = lib,
                    onDelete = { onDeleteLibrary(lib.id) }
                )
            }
        }
    }

    // Add Library Dialog Popup
    if (showAddLibDialog) {
        AlertDialog(
            onDismissRequest = { showAddLibDialog = false },
            title = { Text("Registrar Nova Biblioteca", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = libName,
                        onValueChange = { libName = it },
                        label = { Text("Identificador Maven (ex: com.squareup:retrofit)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dialog_lib_name")
                    )
                    OutlinedTextField(
                        value = libVersion,
                        onValueChange = { libVersion = it },
                        label = { Text("Versão Estável (ex: 2.12.0)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dialog_lib_version")
                    )

                    // Category dropdown simulator
                    var expandedDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = libCategory,
                            onValueChange = { },
                            label = { Text("Categoria") },
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            categoriesList.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        libCategory = cat
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = libRepoUrl,
                        onValueChange = { libRepoUrl = it },
                        label = { Text("URL do Repositório GitHub") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = libDescription,
                        onValueChange = { libDescription = it },
                        label = { Text("Descrição Breve") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (libName.isNotBlank() && libVersion.isNotBlank()) {
                            onAddLibrary(libName, libVersion, libCategory, libRepoUrl, libDescription)
                            // reset
                            libName = ""
                            libVersion = ""
                            libCategory = "Biblioteca Geral"
                            libRepoUrl = ""
                            libDescription = ""
                            showAddLibDialog = false
                        }
                    },
                    modifier = Modifier.testTag("dialog_confirm_lib_btn")
                ) {
                    Text("Cadastrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLibDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
        } else {
            DeveloperDashboardView(
                apps = apps,
                appReviews = appReviews,
                appScreenshots = appScreenshots,
                onUpdateDescription = onUpdateDescription,
                onUploadVersion = onUploadVersion,
                onAddReply = onAddReply,
                onAddScreenshot = onAddScreenshot,
                onRemoveScreenshot = onRemoveScreenshot,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun LibraryItemCard(
    library: LibraryEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lib_item_${library.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = library.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "v${library.version}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                        Text(
                            text = library.category,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp).testTag("delete_lib_${library.id}")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remover Biblioteca",
                        tint = AccentRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (library.description.isNotBlank()) {
                Text(
                    text = library.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                    lineHeight = 15.sp
                )
            }
        }
    }
}
