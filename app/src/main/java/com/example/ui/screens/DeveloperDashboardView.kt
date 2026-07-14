package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppEntity
import com.example.data.DeveloperReview
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BlueSecondary
import com.example.ui.theme.BlueTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDashboardView(
    apps: List<AppEntity>,
    appReviews: Map<String, List<DeveloperReview>>,
    appScreenshots: Map<String, List<String>>,
    onUpdateDescription: (appId: String, description: String) -> Unit,
    onUploadVersion: (appId: String, version: String, changelog: String) -> Unit,
    onAddReply: (appId: String, reviewId: String, replyText: String) -> Unit,
    onAddScreenshot: (appId: String, url: String) -> Unit,
    onRemoveScreenshot: (appId: String, url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedAppId by remember { mutableStateOf("") }
    
    // Select first app by default when the list becomes available
    LaunchedEffect(apps) {
        if (selectedAppId.isEmpty() && apps.isNotEmpty()) {
            selectedAppId = apps.first().id
        }
    }

    val selectedApp = apps.find { it.id == selectedAppId }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // App Selector Header Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.Dashboard,
                    contentDescription = null,
                    tint = BluePrimary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Painel de Aplicativos",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Selecione um aplicativo para ver estatísticas, gerenciar versões, screenshots e responder avaliações.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
                lineHeight = 16.sp
            )
        }

        // Horizontal Row of App Cards to select
        if (apps.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = AccentRed, modifier = Modifier.size(40.dp))
                        Text(
                            text = "Nenhum aplicativo cadastrado",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Importe um aplicativo via repositório GitHub na aba 'Ferramentas SDK' para começar a gerenciá-lo.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(apps) { app ->
                        val isSelected = app.id == selectedAppId
                        Card(
                            modifier = Modifier
                                .width(150.dp)
                                .clickable { selectedAppId = app.id }
                                .testTag("dash_select_app_${app.repoName}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) BlueTertiary.copy(alpha = 0.4f) 
                                                 else MaterialTheme.colorScheme.surface
                            ),
                            border = if (isSelected) BorderStroke(2.dp, BluePrimary) else null
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AsyncImage(
                                    model = app.logoUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    fallback = painterResource(id = R.drawable.img_app_logo),
                                    error = painterResource(id = R.drawable.img_app_logo)
                                )
                                Text(
                                    text = app.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = app.category,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dashboard View for Selected App
        if (selectedApp != null) {
            val app = selectedApp
            val reviews = appReviews[app.id] ?: emptyList()
            val screenshots = appScreenshots[app.id] ?: emptyList()

            // 1. Download Statistics & Metrics Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = BluePrimary)
                            Text("Estatísticas & Downloads", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        // Grid of KPI cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Downloads", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(app.downloads, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BluePrimary)
                                Text("+120 esta semana", fontSize = 9.sp, color = AccentGreen)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Favoritos Stars", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${app.stars}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BluePrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB703), modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${app.rating}", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Versão Ativa", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(app.latestVersion, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BluePrimary)
                                Text("Compilação Ok", fontSize = 9.sp, color = AccentGreen)
                            }
                        }

                        // Beautiful Custom Chart
                        Text("Histórico de Downloads Diários", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(top = 16.dp, start = 8.dp, end = 8.dp, bottom = 4.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val points = listOf(0.1f, 0.25f, 0.18f, 0.45f, 0.38f, 0.72f, 0.55f, 0.88f, 0.95f)
                                val width = size.width
                                val height = size.height
                                val spacing = width / (points.size - 1)
                                
                                val path = Path().apply {
                                    moveTo(0f, height - (points[0] * height))
                                    for (i in 1 until points.size) {
                                        lineTo(i * spacing, height - (points[i] * height))
                                    }
                                }
                                
                                drawPath(
                                    path = path,
                                    color = BluePrimary,
                                    style = Stroke(width = 3.dp.toPx())
                                )

                                // Draw circles at data points
                                for (i in points.indices) {
                                    drawCircle(
                                        color = if (i == points.size - 1) AccentGreen else BluePrimary,
                                        radius = 4.dp.toPx(),
                                        center = androidx.compose.ui.geometry.Offset(i * spacing, height - (points[i] * height))
                                    )
                                }
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Segunda", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Quarta", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Hoje (Domingo)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        }
                    }
                }
            }

            // 2. Upload New Version Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Publish, contentDescription = null, tint = BluePrimary)
                            Text("Publicar Nova Versão (Upload APK)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        
                        var newVer by remember { mutableStateOf("") }
                        var changelog by remember { mutableStateOf("") }
                        var statusMsg by remember { mutableStateOf("") }

                        Text(
                            text = "Publique um novo pacote estável no GitHub do seu app. Isso mudará a versão de download da loja instantaneamente, e os clientes qualificados serão atualizados.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = newVer,
                                onValueChange = { newVer = it },
                                placeholder = { Text("v1.3.0") },
                                label = { Text("Nova Versão") },
                                singleLine = true,
                                modifier = Modifier
                                    .width(110.dp)
                                    .testTag("upload_version_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BluePrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                            
                            OutlinedTextField(
                                value = changelog,
                                onValueChange = { changelog = it },
                                placeholder = { Text("Correções de estabilidade e novos temas...") },
                                label = { Text("Notas de Lançamento (Changelog)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("upload_changelog_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BluePrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }

                        Button(
                            onClick = {
                                if (newVer.isBlank() || changelog.isBlank()) {
                                    statusMsg = "Preencha a versão e as notas de lançamento!"
                                    return@Button
                                }
                                onUploadVersion(app.id, newVer, changelog)
                                statusMsg = "Versão $newVer publicada com sucesso!"
                                newVer = ""
                                changelog = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("upload_version_submit_btn"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compilar & Lançar Versão", fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(visible = statusMsg.isNotEmpty()) {
                            Text(
                                text = statusMsg,
                                color = if (statusMsg.contains("sucesso")) AccentGreen else AccentRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (statusMsg.contains("sucesso")) AccentGreen.copy(alpha = 0.08f) 
                                        else AccentRed.copy(alpha = 0.08f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }

            // 3. Manage Description Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.EditNote, contentDescription = null, tint = BluePrimary)
                            Text("Editar Detalhes do Aplicativo", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        var descText by remember(app.id) { mutableStateOf(app.description) }
                        var saveStatus by remember { mutableStateOf("") }

                        Text(
                            text = "Altere as informações exibidas na página principal do seu app na loja.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = descText,
                            onValueChange = { descText = it },
                            label = { Text("Descrição Geral do App") },
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_desc_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BluePrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        Button(
                            onClick = {
                                if (descText.isNotBlank()) {
                                    onUpdateDescription(app.id, descText)
                                    saveStatus = "Descrição salva com sucesso!"
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(38.dp)
                                .testTag("dashboard_desc_save_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Salvar Informações", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(visible = saveStatus.isNotEmpty()) {
                            Text(
                                text = saveStatus,
                                color = AccentGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AccentGreen.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                    .padding(6.dp)
                            )
                        }
                    }
                }
            }

            // 4. Screenshot Gallery Manager Card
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
                                Icon(Icons.Outlined.Collections, contentDescription = null, tint = BluePrimary)
                                Text("Capturas de Tela (Screenshots)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            
                            // Mock generator button
                            TextButton(
                                onClick = {
                                    val randomIdx = (10..99).random()
                                    val randomUrl = "https://picsum.photos/seed/app_${app.repoName}_$randomIdx/400/800"
                                    onAddScreenshot(app.id, randomUrl)
                                },
                                modifier = Modifier.testTag("dashboard_screenshot_generate_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gerar Mockup AI", fontSize = 11.sp)
                            }
                        }

                        Text(
                            text = "Gerencie a galeria de imagens para atrair mais usuários para seu aplicativo.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Screenshots horizontal flow
                        if (screenshots.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Nenhuma captura de tela enviada.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(screenshots) { url ->
                                    Box(
                                        modifier = Modifier
                                            .width(90.dp)
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    ) {
                                        AsyncImage(
                                            model = url,
                                            contentDescription = "Captura de tela",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        
                                        // Delete badge
                                        IconButton(
                                            onClick = { onRemoveScreenshot(app.id, url) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(20.dp)
                                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                                .testTag("dashboard_screenshot_delete_btn")
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Remover", tint = Color.White, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Text input for Custom URL Add
                        var customUrl by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customUrl,
                                onValueChange = { customUrl = it },
                                placeholder = { Text("https://exemplo.com/screenshot.png", fontSize = 12.sp) },
                                label = { Text("URL de Imagem customizada") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("dashboard_screenshot_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BluePrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                            Button(
                                onClick = {
                                    if (customUrl.isNotBlank()) {
                                        onAddScreenshot(app.id, customUrl)
                                        customUrl = ""
                                    }
                                },
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("dashboard_screenshot_add_btn"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Adicionar", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // 5. Respond to User Reviews Section Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Forum, contentDescription = null, tint = BluePrimary)
                            Text("Avaliações dos Clientes & Feedback", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Text(
                            text = "Acompanhe o feedback dos usuários em tempo real e interaja respondendo diretamente às dúvidas e sugestões.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (reviews.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Nenhuma avaliação encontrada para este aplicativo.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                reviews.forEach { review ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                            .border(0.5.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Header: Name, Stars, Date
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(review.author, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    repeat(5) { index ->
                                                        val isFilled = index < review.rating
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = null,
                                                            tint = if (isFilled) Color(0xFFFFB703) else MaterialTheme.colorScheme.surfaceVariant,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(review.date, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        // Comment text
                                        Text(
                                            text = review.comment,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 16.sp
                                        )

                                        // Developer Reply (if exists)
                                        if (review.developerReply != null) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(BlueTertiary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                    .padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Default.Reply, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(12.dp))
                                                    Text("Resposta do Desenvolvedor", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                                }
                                                Text(
                                                    text = review.developerReply,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                        } else {
                                            // Show interactive reply textbox
                                            var replyText by remember { mutableStateOf("") }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = replyText,
                                                    onValueChange = { replyText = it },
                                                    placeholder = { Text("Agradeça ou responda ao feedback...", fontSize = 11.sp) },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .testTag("reply_input_${review.id}"),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = BluePrimary,
                                                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                                )
                                                Button(
                                                    onClick = {
                                                        if (replyText.isNotBlank()) {
                                                            onAddReply(app.id, review.id, replyText)
                                                            replyText = ""
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .height(36.dp)
                                                        .testTag("reply_submit_btn_${review.id}"),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                ) {
                                                    Text("Responder", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
