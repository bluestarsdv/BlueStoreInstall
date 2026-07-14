package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppEntity
import com.example.data.AppRepository
import com.example.data.LibraryEntity
import com.example.data.DeveloperReview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository
    
    val allApps: StateFlow<List<AppEntity>>
    val allLibraries: StateFlow<List<LibraryEntity>>

    private val _appReviews = MutableStateFlow<Map<String, List<DeveloperReview>>>(
        mapOf(
            "bluestarsdv/bluestore" to listOf(
                DeveloperReview("r1", "Thiago Santos", 5, "Melhor ferramenta para gerenciar meus apps open-source! O instalador automático de APKs é maravilhoso e super rápido.", "Há 2 horas"),
                DeveloperReview("r2", "Maria Eduarda", 4, "Muito útil! Só gostaria de poder ver o tamanho das dependências antes de instalá-las no Dev Hub.", "Ontem"),
                DeveloperReview("r3", "Rodrigo Lima", 5, "Design incrível e o console de logs em tempo real me ajuda muito a depurar.", "Há 3 dias")
            ),
            "git-touch/git-touch" to listOf(
                DeveloperReview("r4", "Lucas Almeida", 5, "Finalmente um cliente mobile de altíssima qualidade para GitHub e GitLab. Integração fluida.", "Há 1 semana"),
                DeveloperReview("r5", "Carla Dias", 3, "Bom app, mas as notificações de novas issues falham às vezes no Android 14.", "Há 2 semanas")
            ),
            "TeamNewPipe/NewPipe" to listOf(
                DeveloperReview("r6", "João Souza", 5, "Sem anúncios, reprodutor em segundo plano perfeito. Não consigo viver sem esse aplicativo!", "Há 4 horas"),
                DeveloperReview("r7", "Felipe Neto", 4, "Excelente alternativa open-source, porém o carregamento de lives às vezes engasga um pouco.", "Ontem")
            )
        )
    )
    val appReviews: StateFlow<Map<String, List<DeveloperReview>>> = _appReviews.asStateFlow()

    private val _appScreenshots = MutableStateFlow<Map<String, List<String>>>(
        mapOf(
            "bluestarsdv/bluestore" to listOf(
                "https://images.unsplash.com/photo-1607799279861-4dd421887fb3?w=400&auto=format&fit=crop&q=60",
                "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=400&auto=format&fit=crop&q=60"
            ),
            "git-touch/git-touch" to listOf(
                "https://images.unsplash.com/photo-1618401471353-b98aedd07871?w=400&auto=format&fit=crop&q=60"
            ),
            "TeamNewPipe/NewPipe" to listOf(
                "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=400&auto=format&fit=crop&q=60"
            )
        )
    )
    val appScreenshots: StateFlow<Map<String, List<String>>> = _appScreenshots.asStateFlow()
    
    private val _selectedApp = MutableStateFlow<AppEntity?>(null)
    val selectedApp: StateFlow<AppEntity?> = _selectedApp.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _isDownloading = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isDownloading: StateFlow<Map<String, Boolean>> = _isDownloading.asStateFlow()

    private val _updateLogs = MutableStateFlow<List<String>>(
        listOf("Sistema Blue Store iniciado.", "Verificando repositórios locais...")
    )
    val updateLogs: StateFlow<List<String>> = _updateLogs.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    init {
        val appDao = AppDatabase.getDatabase(application).appDao()
        repository = AppRepository(appDao)
        
        viewModelScope.launch {
            repository.populateDefaultDataIfEmpty()
        }

        allApps = repository.allApps.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allLibraries = repository.allLibraries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectApp(app: AppEntity?) {
        _selectedApp.value = app
    }

    fun addLog(message: String) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val time = sdf.format(Date())
        _updateLogs.update { listOf("[$time] $message") + it.take(29) }
    }

    fun installApp(app: AppEntity) {
        if (_isDownloading.value[app.id] == true) return

        viewModelScope.launch {
            _isDownloading.update { it + (app.id to true) }
            addLog("Iniciando download de ${app.name} (${app.size}) de github.com/${app.id}")
            
            var progress = 0.0f
            while (progress < 1.0f) {
                delay(150)
                progress += 0.05f + (Math.random() * 0.1f).toFloat()
                if (progress > 1.0f) progress = 1.0f
                _downloadProgress.update { it + (app.id to progress) }
                
                val percentage = (progress * 100).toInt()
                if (percentage % 25 == 0 || percentage == 100) {
                    addLog("Baixando ${app.name}: $percentage% concluído")
                }
            }

            addLog("Instalando APK para ${app.name}...")
            delay(1000)
            
            repository.updateInstalledVersion(app.id, app.latestVersion)
            _isDownloading.update { it + (app.id to false) }
            _downloadProgress.update { it - app.id }
            addLog("Sucesso: ${app.name} ${app.latestVersion} instalado com sucesso!")
            
            // Update selectedApp if it is the currently viewed one
            if (_selectedApp.value?.id == app.id) {
                _selectedApp.value = _selectedApp.value?.copy(installedVersion = app.latestVersion)
            }
        }
    }

    fun updateApp(app: AppEntity) {
        // Simple helper that updates an already installed app
        installApp(app)
    }

    fun uninstallApp(app: AppEntity) {
        viewModelScope.launch {
            addLog("Removendo aplicativo ${app.name} do dispositivo...")
            delay(800)
            repository.updateInstalledVersion(app.id, null)
            addLog("${app.name} desinstalado com sucesso.")
            
            if (_selectedApp.value?.id == app.id) {
                _selectedApp.value = _selectedApp.value?.copy(installedVersion = null)
            }
        }
    }

    fun toggleAutoUpdate(app: AppEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAutoUpdateEnabled(app.id, enabled)
            val status = if (enabled) "ativadas" else "desativadas"
            addLog("Atualizações automáticas $status para ${app.name}.")
            
            if (_selectedApp.value?.id == app.id) {
                _selectedApp.value = _selectedApp.value?.copy(isAutoUpdateEnabled = enabled)
            }
        }
    }

    fun simulateBackgroundAutoUpdates() {
        if (_isCheckingUpdates.value) return
        
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            addLog("Iniciando rotina de atualização automática silenciosa...")
            delay(1500)
            
            val appsToUpdate = allApps.value.filter { 
                it.isAutoUpdateEnabled && 
                it.installedVersion != null && 
                it.installedVersion != it.latestVersion 
            }

            if (appsToUpdate.isEmpty()) {
                addLog("Verificação de atualizações concluída: Todos os apps estão atualizados.")
            } else {
                addLog("Encontrados ${appsToUpdate.size} apps qualificados para atualização automática.")
                for (app in appsToUpdate) {
                    addLog("Fila de Atualizações: Atualizando ${app.name} em segundo plano...")
                    delay(1000)
                    repository.updateInstalledVersion(app.id, app.latestVersion)
                    addLog("Autodiagnóstico: ${app.name} atualizado silenciosamente para a versão ${app.latestVersion}")
                }
            }
            _isCheckingUpdates.value = false
        }
    }

    // Custom app submitter
    fun addCustomAppFromGithub(githubUrl: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            // Trim and sanitize
            val cleanUrl = githubUrl.trim().removeSuffix("/")
            
            // Parse owner/repo from URL
            val pattern = Regex("github\\.com/([^/]+)/([^/]+)")
            val matchResult = pattern.find(cleanUrl)
            
            if (matchResult == null) {
                onResult(false, "URL do GitHub inválida. Use o formato: https://github.com/usuario/repositorio")
                return@launch
            }

            val owner = matchResult.groupValues[1]
            val repoName = matchResult.groupValues[2]
            val id = "$owner/$repoName"

            // Check if app already exists
            if (allApps.value.any { it.id.lowercase() == id.lowercase() }) {
                onResult(false, "Este aplicativo já está cadastrado no Blue Store!")
                return@launch
            }

            addLog("Acessando repositório GitHub de $id...")
            delay(1500)

            // Auto-generate realistic fields based on parsed name
            val formattedName = repoName.replace("-", " ")
                .replace("_", " ")
                .split(" ")
                .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }

            val mockApp = AppEntity(
                id = id,
                name = formattedName,
                owner = owner,
                repoName = repoName,
                description = "Aplicativo open source carregado via repositório de desenvolvedor GitHub. Contém ferramentas, compilações automatizadas e documentação integrada.",
                category = "Ferramentas de Desenvolvedor",
                stars = (100..4500).random(),
                logoUrl = "https://github.com/$owner.png",
                latestVersion = "1.0.0",
                installedVersion = null,
                isAutoUpdateEnabled = true,
                rating = 4.5f + (Math.random() * 0.5f).toFloat(),
                downloads = "Novo",
                size = "${(4..35).random()}.${(0..9).random()} MB",
                lastUpdated = "Agora mesmo"
            )

            repository.insertApp(mockApp)
            addLog("Repositório $id importado com sucesso!")
            onResult(true, "Repositório '$formattedName' importado com sucesso!")
        }
    }

    // Custom developer library operations
    fun addLibrary(name: String, version: String, category: String, repoUrl: String, description: String) {
        viewModelScope.launch {
            val lib = LibraryEntity(
                name = name,
                version = version,
                latestVersion = version,
                category = category,
                repoUrl = repoUrl,
                description = description
            )
            repository.insertLibrary(lib)
            addLog("Biblioteca registrada: $name ($version)")
        }
    }

    fun deleteLibrary(id: Int) {
        viewModelScope.launch {
            repository.deleteLibrary(id)
            addLog("Biblioteca removida com sucesso.")
        }
    }

    // Developer Dashboard methods
    fun updateAppDescription(appId: String, newDescription: String) {
        viewModelScope.launch {
            val app = allApps.value.find { it.id == appId } ?: return@launch
            val updated = app.copy(description = newDescription)
            repository.insertApp(updated)
            addLog("Descrição atualizada para o app ${app.name}.")
            
            if (_selectedApp.value?.id == appId) {
                _selectedApp.value = updated
            }
        }
    }

    fun uploadNewAppVersion(appId: String, newVersion: String, changelog: String) {
        viewModelScope.launch {
            val app = allApps.value.find { it.id == appId } ?: return@launch
            val updated = app.copy(latestVersion = newVersion, lastUpdated = "Agora mesmo")
            repository.insertApp(updated)
            addLog("Nova versão $newVersion publicada para ${app.name}!")
            addLog("Changelog: $changelog")
            
            if (_selectedApp.value?.id == appId) {
                _selectedApp.value = updated
            }
        }
    }

    fun addDeveloperReply(appId: String, reviewId: String, replyText: String) {
        _appReviews.update { currentReviewsMap ->
            val reviewsList = currentReviewsMap[appId] ?: emptyList()
            val updatedList = reviewsList.map { review ->
                if (review.id == reviewId) {
                    review.copy(developerReply = replyText)
                } else {
                    review
                }
            }
            currentReviewsMap + (appId to updatedList)
        }
        addLog("Resposta de desenvolvedor publicada no review do app $appId.")
    }

    fun addAppScreenshot(appId: String, url: String) {
        _appScreenshots.update { currentMap ->
            val list = currentMap[appId] ?: emptyList()
            currentMap + (appId to (list + url))
        }
        addLog("Nova captura de tela registrada para $appId.")
    }

    fun removeAppScreenshot(appId: String, url: String) {
        _appScreenshots.update { currentMap ->
            val list = currentMap[appId] ?: emptyList()
            currentMap + (appId to list.filter { it != url })
        }
        addLog("Captura de tela removida de $appId.")
    }
}
