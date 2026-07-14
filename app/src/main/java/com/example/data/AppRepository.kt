package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val appDao: AppDao) {
    val allApps: Flow<List<AppEntity>> = appDao.getAllApps()
    val allLibraries: Flow<List<LibraryEntity>> = appDao.getAllLibraries()

    fun getAppById(id: String): Flow<AppEntity?> = appDao.getAppById(id)

    suspend fun insertApp(app: AppEntity) = appDao.insertApp(app)

    suspend fun updateInstalledVersion(id: String, version: String?) =
        appDao.updateInstalledVersion(id, version)

    suspend fun updateAutoUpdateEnabled(id: String, enabled: Boolean) =
        appDao.updateAutoUpdateEnabled(id, enabled)

    suspend fun deleteApp(id: String) = appDao.deleteAppById(id)

    suspend fun insertLibrary(library: LibraryEntity) = appDao.insertLibrary(library)

    suspend fun deleteLibrary(id: Int) = appDao.deleteLibraryById(id)

    suspend fun populateDefaultDataIfEmpty() {
        val apps = appDao.getAllApps().first()
        if (apps.isEmpty()) {
            val defaultApps = listOf(
                AppEntity(
                    id = "bluestarsdv/bluestore",
                    name = "Blue Store",
                    owner = "bluestarsdv",
                    repoName = "bluestore",
                    description = "A loja oficial de aplicativos open-source do GitHub para Android. Permite downloads diretos, atualizações automáticas silenciosas e gerenciamento de bibliotecas.",
                    category = "Ferramentas de Desenvolvedor",
                    stars = 420,
                    logoUrl = "https://github.com/bluestarsdv.png",
                    latestVersion = "1.2.0",
                    installedVersion = "1.2.0",
                    isAutoUpdateEnabled = true,
                    rating = 4.9f,
                    downloads = "12K+",
                    size = "8.4 MB",
                    lastUpdated = "Hoje"
                ),
                AppEntity(
                    id = "git-touch/git-touch",
                    name = "GitTouch",
                    owner = "git-touch",
                    repoName = "git-touch",
                    description = "Um cliente de código aberto para GitHub, GitLab, Bitbucket e Gitea feito com Flutter. Gerencie suas issues, pull requests e repositórios diretamente no seu celular.",
                    category = "Produtividade",
                    stars = 1850,
                    logoUrl = "https://github.com/git-touch.png",
                    latestVersion = "3.2.1",
                    installedVersion = null,
                    isAutoUpdateEnabled = false,
                    rating = 4.7f,
                    downloads = "50K+",
                    size = "18.2 MB",
                    lastUpdated = "3 dias atrás"
                ),
                AppEntity(
                    id = "RetroMusicPlayer/RetroMusicPlayer",
                    name = "Retro Music",
                    owner = "RetroMusicPlayer",
                    repoName = "RetroMusicPlayer",
                    description = "Um dos tocadores de música mais bonitos do Android, projetado de acordo com as diretrizes do Material Design 3. Recursos de letras, editor de tags e muito mais.",
                    category = "Áudio e Música",
                    stars = 5400,
                    logoUrl = "https://github.com/RetroMusicPlayer.png",
                    latestVersion = "2.1.0",
                    installedVersion = null,
                    isAutoUpdateEnabled = false,
                    rating = 4.8f,
                    downloads = "500K+",
                    size = "12.5 MB",
                    lastUpdated = "1 semana atrás"
                ),
                AppEntity(
                    id = "TeamNewPipe/NewPipe",
                    name = "NewPipe",
                    owner = "TeamNewPipe",
                    repoName = "NewPipe",
                    description = "Um frontend do YouTube leve e de código aberto para Android. Sem anúncios, com suporte a reprodução em segundo plano, download de vídeos e pop-up player.",
                    category = "Vídeo e Transmissão",
                    stars = 26500,
                    logoUrl = "https://github.com/TeamNewPipe.png",
                    latestVersion = "0.27.1",
                    installedVersion = null,
                    isAutoUpdateEnabled = true,
                    rating = 4.6f,
                    downloads = "2M+",
                    size = "10.2 MB",
                    lastUpdated = "Ontem"
                ),
                AppEntity(
                    id = "thunderbird/thunderbird-android",
                    name = "K-9 Mail",
                    owner = "thunderbird",
                    repoName = "thunderbird-android",
                    description = "Cliente de e-mail de código aberto focado em privacidade para Android. Suporta IMAP, POP3 e criptografia PGP. Agora faz parte da família Mozilla Thunderbird.",
                    category = "Produtividade",
                    stars = 8300,
                    logoUrl = "https://github.com/thunderbird.png",
                    latestVersion = "6.801",
                    installedVersion = null,
                    isAutoUpdateEnabled = false,
                    rating = 4.5f,
                    downloads = "1M+",
                    size = "14.1 MB",
                    lastUpdated = "2 semanas atrás"
                ),
                AppEntity(
                    id = "termux/termux-app",
                    name = "Termux",
                    owner = "termux",
                    repoName = "termux-app",
                    description = "Um emulador de terminal Android e ambiente Linux completo. Permite executar ferramentas de linha de comando, scripts Python, Node.js, git e muito mais sem root.",
                    category = "Ferramentas de Desenvolvedor",
                    stars = 31000,
                    logoUrl = "https://github.com/termux.png",
                    latestVersion = "0.118",
                    installedVersion = null,
                    isAutoUpdateEnabled = false,
                    rating = 4.9f,
                    downloads = "5M+",
                    size = "34.0 MB",
                    lastUpdated = "Há 1 mês"
                )
            )
            appDao.insertApps(defaultApps)
        }

        // Populate default libraries if empty
        val libs = appDao.getAllLibraries().first()
        if (libs.isEmpty()) {
            val defaultLibs = listOf(
                LibraryEntity(
                    name = "androidx.room:room-runtime",
                    version = "2.7.0",
                    latestVersion = "2.7.0",
                    category = "Banco de Dados",
                    repoUrl = "https://github.com/androidx/room",
                    description = "Biblioteca de mapeamento de objetos SQLite para um acesso robusto e seguro a banco de dados."
                ),
                LibraryEntity(
                    name = "com.squareup.retrofit2:retrofit",
                    version = "2.12.0",
                    latestVersion = "2.12.0",
                    category = "Rede e API",
                    repoUrl = "https://github.com/square/retrofit",
                    description = "Um cliente HTTP do tipo safe para Android e JVM para mapear APIs REST em interfaces Kotlin."
                ),
                LibraryEntity(
                    name = "io.coil-kt:coil-compose",
                    version = "2.7.0",
                    latestVersion = "2.7.0",
                    category = "Carregamento de Imagem",
                    repoUrl = "https://github.com/coil-kt/coil",
                    description = "Biblioteca de carregamento de imagens rápida, leve e otimizada para Jetpack Compose."
                ),
                LibraryEntity(
                    name = "org.jetbrains.kotlinx:kotlinx-coroutines-core",
                    version = "1.10.2",
                    latestVersion = "1.10.2",
                    category = "Concorrência",
                    repoUrl = "https://github.com/Kotlin/kotlinx.coroutines",
                    description = "Biblioteca oficial do Kotlin para corrotinas de forma assíncrona e não bloqueante."
                )
            )
            for (lib in defaultLibs) {
                appDao.insertLibrary(lib)
            }
        }
    }
}
