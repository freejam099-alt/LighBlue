package com.lighblue.ai

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.network.cachecontrol.CacheControlCacheStrategy
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.lighblue.ui.toast.Toaster
import com.lighblue.ui.toast.rememberToasterState
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import com.lighblue.ai.data.datastore.SettingsStore
import com.lighblue.ai.data.db.DatabaseMigrationTracker
import com.lighblue.ai.data.db.MigrationState
import com.lighblue.ai.data.event.AppEvent
import com.lighblue.ai.data.event.AppEventBus
import com.lighblue.ai.data.repository.MediaCreationRepository
import com.lighblue.ai.service.MediaCreationForegroundService
import com.lighblue.ai.ui.activity.SafeModeActivity
import com.lighblue.ai.ui.components.nav.NeuralFloatingNavBar
import com.lighblue.ai.ui.components.nav.NeuralTab
import com.lighblue.ai.ui.theme.NeuralMotion
import com.lighblue.ai.ui.components.ui.TTSController
import com.lighblue.ai.ui.context.LocalASRState
import com.lighblue.ai.ui.context.LocalNavController
import com.lighblue.ai.ui.context.LocalSettings
import com.lighblue.ai.ui.context.LocalSharedTransitionScope
import com.lighblue.ai.ui.context.LocalTTSState
import com.lighblue.ai.ui.context.LocalToaster
import com.lighblue.ai.ui.context.Navigator
import com.lighblue.ai.ui.hooks.readBooleanPreference
import com.lighblue.ai.ui.hooks.readStringPreference
import com.lighblue.ai.ui.hooks.rememberCustomAsrState
import com.lighblue.ai.ui.hooks.rememberCustomTtsState
import com.lighblue.ai.ui.pages.assistant.AssistantPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantBasicPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantDetailPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantExtensionsPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantLocalToolPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantMcpPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantMemoryPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantPromptPage
import com.lighblue.ai.ui.pages.assistant.detail.AssistantRequestPage
import com.lighblue.ai.ui.pages.backup.BackupPage
import com.lighblue.ai.ui.pages.chat.ChatPage
import com.lighblue.ai.ui.pages.debug.DebugPage
import com.lighblue.ai.ui.pages.extensions.ExtensionsPage
import com.lighblue.ai.ui.pages.extensions.PromptPage
import com.lighblue.ai.ui.pages.extensions.QuickMessagesPage
import com.lighblue.ai.ui.pages.extensions.skills.SkillDetailPage
import com.lighblue.ai.ui.pages.memory.MemoryFilePage
import com.lighblue.ai.ui.pages.extensions.skills.SkillsPage
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspacePage
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceDetailPage
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceFileEditorPage
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceSshEditorPage
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceTerminalPage
import com.lighblue.workspace.WorkspaceStorageArea
import com.lighblue.ai.ui.pages.favorite.FavoritePage
import com.lighblue.ai.ui.pages.history.HistoryPage
import com.lighblue.ai.ui.pages.imggen.ImageGenPage
import com.lighblue.ai.ui.pages.log.LogPage
import com.lighblue.ai.ui.pages.mediacreation.MediaCreationPage
import com.lighblue.ai.ui.pages.mediacreation.MediaCreationSessionsPage
import com.lighblue.ai.ui.pages.search.SearchPage
import com.lighblue.ai.ui.pages.setting.SettingAboutPage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesPage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesThemePage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesNotificationPage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesGeneralPage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesNetworkPage
import com.lighblue.ai.ui.pages.setting.SettingPreferencesUIPage
import com.lighblue.ai.ui.pages.setting.SettingThemePage
import com.lighblue.ai.ui.pages.setting.SettingDonatePage
import com.lighblue.ai.ui.pages.setting.SettingFilesPage
import com.lighblue.ai.ui.pages.setting.SettingMcpDetailPage
import com.lighblue.ai.ui.pages.setting.SettingMcpPage
import com.lighblue.ai.ui.pages.setting.SettingModelPage
import com.lighblue.ai.ui.pages.setting.SettingPage
import com.lighblue.ai.ui.pages.setting.SettingProviderDetailPage
import com.lighblue.ai.ui.pages.setting.SettingProviderPage
import com.lighblue.ai.ui.pages.setting.SettingSearchDetailPage
import com.lighblue.ai.ui.pages.setting.SettingSearchPage
import com.lighblue.ai.ui.pages.setting.SettingMediaPage
import com.lighblue.ai.ui.pages.setting.SettingMediaProviderDetailPage
import com.lighblue.ai.ui.pages.setting.SettingSpeechPage
import com.lighblue.ai.ui.pages.setting.SettingWebPage
import com.lighblue.ai.ui.pages.quickstart.QuickStartPage
import com.lighblue.ai.ui.pages.share.handler.ShareHandlerPage
import com.lighblue.ai.ui.pages.stats.StatsPage
import com.lighblue.ai.ui.pages.translator.TranslatorPage
import com.lighblue.ai.ui.pages.webview.WebViewPage
import com.lighblue.ai.ui.theme.LighBlueTheme
import com.lighblue.ai.utils.CrashHandler
import com.lighblue.ai.utils.openUsageAccessSettings
import okhttp3.OkHttpClient
import org.koin.android.ext.android.inject
import org.koin.compose.koinInject
import kotlin.uuid.Uuid

private const val TAG = "RouteActivity"
private const val ACTION_TRANSLATE = "com.lighblue.ai.action.TRANSLATE"
private const val ACTION_MEDIA_CREATION = "com.lighblue.ai.action.MEDIA_CREATION"
private const val EXTRA_CONVERSATION_ID = "conversationId"

/** 打开指定会话的聊天页 */
fun conversationIntent(context: Context, conversationId: String): Intent =
    Intent(context, RouteActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_CONVERSATION_ID, conversationId)
    }

class RouteActivity : ComponentActivity() {
    private val okHttpClient by inject<OkHttpClient>()
    private val settingsStore by inject<SettingsStore>()
    private val mediaCreationRepository by inject<MediaCreationRepository>()
    private var navStack: MutableList<NavKey>? = null
    private val pendingIntents = ArrayDeque<Intent>()

    // Volume key listener registry — last registered handler wins
    internal val volumeKeyListeners = mutableListOf<(isVolumeUp: Boolean) -> Boolean>()

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val isVolumeUp = when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> true
                KeyEvent.KEYCODE_VOLUME_DOWN -> false
                else -> return super.dispatchKeyEvent(event)
            }
            if (volumeKeyListeners.lastOrNull()?.invoke(isVolumeUp) == true) return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        disableNavigationBarContrast()
        super.onCreate(savedInstanceState)
        if (CrashHandler.hasCrashed(this)) {
            startActivity(Intent(this, SafeModeActivity::class.java))
            finish()
            return
        }
        if (savedInstanceState == null) {
            handleIntent(intent)
        }
        setContent {
            LighBlueTheme {
                setSingletonImageLoaderFactory { context ->
                    ImageLoader.Builder(context)
                        .crossfade(true)
                        .components {
                            add(
                                OkHttpNetworkFetcherFactory(
                                    callFactory = { okHttpClient },
                                    cacheStrategy = { CacheControlCacheStrategy() },
                                )
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                add(AnimatedImageDecoder.Factory())
                            } else {
                                add(GifDecoder.Factory())
                            }
                            add(SvgDecoder.Factory(scaleToDensity = true))
                        }
                        .build()
                }
                AppRoutes()
            }
        }
    }

    private fun disableNavigationBarContrast() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        val backStack = navStack ?: run {
            // Compose 尚未创建导航栈，待就绪后处理。
            pendingIntents.addLast(intent)
            return
        }
        val destination = when (intent.action) {
            ACTION_TRANSLATE -> Screen.Translator
            ACTION_MEDIA_CREATION -> {
                openNewMediaCreation(backStack)
                null
            }
            Intent.ACTION_SEND -> Screen.ShareHandler(
                text = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty(),
                streamUri = intent.getStringExtra(Intent.EXTRA_STREAM),
            )
            Intent.ACTION_PROCESS_TEXT -> Screen.ShareHandler(
                text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty(),
            )
            else -> mediaCreationDestination(intent)
                ?: intent.getStringExtra(EXTRA_CONVERSATION_ID)?.let { Screen.Chat(it) }
        }
        if (destination != null && backStack.lastOrNull() != destination) {
            backStack.add(destination)
        }
    }

    // 快捷方式没有指定会话，打开一个空会话
    private fun openNewMediaCreation(backStack: MutableList<NavKey>) {
        lifecycleScope.launch {
            val destination = Screen.MediaCreation(mediaCreationRepository.newSession().id.toString())
            if (backStack.lastOrNull() != destination) backStack.add(destination)
        }
    }

    // 媒体创作的通知带着会话 ID，点击后直接打开那个会话
    private fun mediaCreationDestination(intent: Intent): Screen? {
        val sessionId = intent.getStringExtra(MediaCreationForegroundService.EXTRA_MEDIA_SESSION_ID) ?: return null
        return runCatching { Uuid.parse(sessionId) }.getOrNull()?.let { Screen.MediaCreation(it.toString()) }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    fun AppRoutes() {
        val toastState = rememberToasterState()
        val settings by settingsStore.settingsFlow.collectAsStateWithLifecycle()
        val tts = rememberCustomTtsState()
        val asr = rememberCustomAsrState()
        val eventBus = koinInject<AppEventBus>()
        LaunchedEffect(tts) {
            eventBus.events.collect { event ->
                when (event) {
                    is AppEvent.Speak -> tts.speak(event.text)
                    is AppEvent.OpenUsageAccessSettings -> this@RouteActivity.openUsageAccessSettings()
                    is AppEvent.ChatGenerationUpdate -> Unit // 由 ChatNotificationManager 消费
                    is AppEvent.ChatGenerationEnded -> Unit // 由 ChatNotificationManager 消费
                }
            }
        }
        val migrationState by DatabaseMigrationTracker.state.collectAsStateWithLifecycle()

        val startScreen = Screen.Chat(
            id = if (readBooleanPreference("create_new_conversation_on_start", true)) {
                Uuid.random().toString()
            } else {
                readStringPreference(
                    "lastConversationId",
                    Uuid.random().toString()
                ) ?: Uuid.random().toString()
            }
        )

        val backStack = rememberNavBackStack(startScreen)
        val navigator = remember(backStack) { Navigator(backStack) }
        val currentScreen = backStack.lastOrNull()
        val selectedTab = when (currentScreen) {
            is Screen.Chat -> NeuralTab.Chat
            is Screen.MediaCreationSessions -> NeuralTab.Imagine
            is Screen.SettingProvider -> NeuralTab.Provider
            is Screen.Setting -> NeuralTab.Settings
            else -> null
        }
        // The Chat tab returns to the conversation the user was actually in,
        // not the conversation the app happened to start with.
        var lastChatScreen by remember { mutableStateOf(startScreen) }
        SideEffect {
            (currentScreen as? Screen.Chat)?.let { lastChatScreen = it }
        }
        val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val density = LocalDensity.current
        val imeInsets = WindowInsets.ime
        val imeVisible by remember(density, imeInsets) {
            derivedStateOf { imeInsets.getBottom(density) > 0 }
        }
        val showNavBar = selectedTab != null && !imeVisible
        // Reserve the real navbar height (measured after the first layout) so a
        // large system font scale can grow the pill without the input bar or
        // the last list item sliding underneath it. The 70dp estimate covers
        // the very first frame before onSizeChanged reports the actual size.
        val navBandEstimate = with(density) { (70.dp + navigationBarInset).roundToPx() }
        var navBandHeightPx by remember(navBandEstimate) { mutableIntStateOf(navBandEstimate) }
        // Animate the reserved band so navigating into a nested screen never
        // makes the content snap taller mid-transition. When the IME appears we
        // snap instead: the keyboard owns the bottom edge and a slow gap would
        // let the input bar hover behind it.
        val navBarReserve by animateDpAsState(
            targetValue = if (showNavBar) {
                with(density) { navBandHeightPx.toDp() } + 8.dp
            } else {
                0.dp
            },
            animationSpec = if (imeVisible) snap<Dp>() else NeuralMotion.snappy<Dp>(),
            label = "neural_nav_reserve",
        )

        SideEffect {
            navStack = backStack
            while (pendingIntents.isNotEmpty()) {
                handleIntent(pendingIntents.removeFirst())
            }
        }

        SharedTransitionLayout {
            CompositionLocalProvider(
                LocalNavController provides navigator,
                LocalSharedTransitionScope provides this,
                LocalSettings provides settings,
                LocalToaster provides toastState,
                LocalTTSState provides tts,
                LocalASRState provides asr,
            ) {
                TTSController()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true }
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    NavDisplay(
                        backStack = backStack,
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = navBarReserve.coerceAtLeast(0.dp)),
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        transitionSpec = {
                            if (backStack.size == 1) {
                                fadeIn(animationSpec = NeuralMotion.settle()) togetherWith
                                    fadeOut(animationSpec = NeuralMotion.settle())
                            } else {
                                slideInHorizontally(animationSpec = NeuralMotion.settle()) { it } togetherWith
                                    (
                                        slideOutHorizontally(animationSpec = NeuralMotion.snappy()) { -it / 2 } +
                                            scaleOut(
                                                targetScale = 0.7f,
                                                animationSpec = NeuralMotion.snappy(),
                                            ) +
                                            fadeOut(animationSpec = NeuralMotion.snappy())
                                        )
                            }
                        },
                        popTransitionSpec = {
                            (
                                slideInHorizontally(animationSpec = NeuralMotion.snappy()) { -it / 2 } +
                                    scaleIn(
                                        initialScale = 0.7f,
                                        animationSpec = NeuralMotion.snappy(),
                                    ) +
                                    fadeIn(animationSpec = NeuralMotion.snappy())
                                ) togetherWith
                                slideOutHorizontally(animationSpec = NeuralMotion.settle()) { it }
                        },
                        predictivePopTransitionSpec = {
                            (
                                slideInHorizontally(animationSpec = NeuralMotion.snappy()) { -it / 2 } +
                                    scaleIn(
                                        initialScale = 0.7f,
                                        animationSpec = NeuralMotion.snappy(),
                                    ) +
                                    fadeIn(animationSpec = NeuralMotion.snappy())
                                ) togetherWith
                                slideOutHorizontally(animationSpec = NeuralMotion.settle()) { it }
                        },
                        entryProvider = entryProvider {
                            entry<Screen.Chat>(
                                metadata = NavDisplay.transitionSpec { fadeIn() togetherWith fadeOut() }
                                    + NavDisplay.popTransitionSpec { fadeIn() togetherWith fadeOut() }
                            ) { key ->
                                ChatPage(
                                    id = Uuid.parse(key.id),
                                    text = key.text,
                                    files = key.files.map { it.toUri() },
                                    nodeId = key.nodeId?.let { Uuid.parse(it) }
                                )
                            }

                            entry<Screen.ShareHandler> { key ->
                                ShareHandlerPage(
                                    text = key.text,
                                    image = key.streamUri
                                )
                            }

                            entry<Screen.History> {
                                HistoryPage()
                            }

                            entry<Screen.Favorite> {
                                FavoritePage()
                            }

                            entry<Screen.Assistant> {
                                AssistantPage()
                            }

                            entry<Screen.AssistantDetail> { key ->
                                AssistantDetailPage(key.id)
                            }

                            entry<Screen.AssistantBasic> { key ->
                                AssistantBasicPage(key.id)
                            }

                            entry<Screen.AssistantPrompt> { key ->
                                AssistantPromptPage(key.id)
                            }

                            entry<Screen.AssistantMemory> { key ->
                                AssistantMemoryPage(key.id)
                            }

                            entry<Screen.MemoryFile> { key ->
                                MemoryFilePage(memoryId = key.memoryId, path = key.path)
                            }

                            entry<Screen.AssistantRequest> { key ->
                                AssistantRequestPage(key.id)
                            }

                            entry<Screen.AssistantMcp> { key ->
                                AssistantMcpPage(key.id)
                            }

                            entry<Screen.AssistantLocalTool> { key ->
                                AssistantLocalToolPage(key.id)
                            }

                            entry<Screen.AssistantInjections> { key ->
                                AssistantExtensionsPage(key.id)
                            }

                            entry<Screen.Translator> {
                                TranslatorPage()
                            }

                            entry<Screen.Setting> {
                                SettingPage()
                            }

                            entry<Screen.Backup> {
                                BackupPage()
                            }

                            entry<Screen.ImageGen> {
                                ImageGenPage()
                            }

                            entry<Screen.MediaCreationSessions> {
                                MediaCreationSessionsPage()
                            }

                            // 从会话列表展开（容器变换），页面本身只做淡入淡出，避免和平移打架
                            entry<Screen.MediaCreation>(
                                metadata = NavDisplay.transitionSpec { fadeIn() togetherWith fadeOut() }
                                    + NavDisplay.popTransitionSpec { fadeIn() togetherWith fadeOut() }
                                    + NavDisplay.predictivePopTransitionSpec { fadeIn() togetherWith fadeOut() }
                            ) { key ->
                                MediaCreationPage(key.id)
                            }

                            entry<Screen.WebView> { key ->
                                WebViewPage(key.url, key.contentId)
                            }

                            entry<Screen.SettingTheme> {
                                SettingThemePage()
                            }

                            entry<Screen.SettingPreferences> {
                                SettingPreferencesPage()
                            }

                            entry<Screen.SettingPreferencesTheme> {
                                SettingPreferencesThemePage()
                            }

                            entry<Screen.SettingPreferencesNotification> {
                                SettingPreferencesNotificationPage()
                            }

                            entry<Screen.SettingPreferencesGeneral> {
                                SettingPreferencesGeneralPage()
                            }

                            entry<Screen.SettingPreferencesUI> {
                                SettingPreferencesUIPage()
                            }

                            entry<Screen.SettingPreferencesNetwork> {
                                SettingPreferencesNetworkPage()
                            }

                            entry<Screen.SettingProvider> {
                                SettingProviderPage()
                            }

                            entry<Screen.SettingProviderDetail> { key ->
                                val id = Uuid.parse(key.providerId)
                                SettingProviderDetailPage(id = id)
                            }

                            entry<Screen.SettingModels> {
                                SettingModelPage()
                            }

                            entry<Screen.SettingAbout> {
                                SettingAboutPage()
                            }

                            entry<Screen.SettingSearch> {
                                SettingSearchPage()
                            }

                            entry<Screen.SettingSearchDetail> { key ->
                                val id = Uuid.parse(key.serviceId)
                                SettingSearchDetailPage(id)
                            }

                            entry<Screen.SettingSpeech> {
                                SettingSpeechPage()
                            }

                            entry<Screen.SettingMedia> {
                                SettingMediaPage()
                            }

                            entry<Screen.SettingMediaProviderDetail> { key ->
                                SettingMediaProviderDetailPage(id = Uuid.parse(key.providerId))
                            }

                            entry<Screen.SettingMcp> {
                                SettingMcpPage()
                            }

                            entry<Screen.SettingMcpDetail> { key ->
                                SettingMcpDetailPage(id = Uuid.parse(key.serverId))
                            }

                            entry<Screen.SettingDonate> {
                                SettingDonatePage()
                            }

                            entry<Screen.QuickStart> {
                                QuickStartPage()
                            }

                            entry<Screen.SettingFiles> {
                                SettingFilesPage()
                            }

                            entry<Screen.SettingWeb> {
                                SettingWebPage()
                            }

                            entry<Screen.Debug> {
                                DebugPage()
                            }

                            entry<Screen.Log> {
                                LogPage()
                            }

                            entry<Screen.Extensions> {
                                ExtensionsPage()
                            }

                            entry<Screen.QuickMessages> {
                                QuickMessagesPage()
                            }

                            entry<Screen.Prompts> {
                                PromptPage()
                            }

                            entry<Screen.Skills> {
                                SkillsPage()
                            }

                            entry<Screen.Workspaces> {
                                WorkspacePage()
                            }

                            entry<Screen.WorkspaceDetail> { key ->
                                WorkspaceDetailPage(key.id)
                            }

                            entry<Screen.WorkspaceTerminal> { key ->
                                WorkspaceTerminalPage(key.id)
                            }

                            entry<Screen.WorkspaceSshEditor> { key ->
                                WorkspaceSshEditorPage(key.id)
                            }

                            entry<Screen.WorkspaceFileEditor> { key ->
                                WorkspaceFileEditorPage(
                                    id = key.id,
                                    area = WorkspaceStorageArea.valueOf(key.area),
                                    path = key.path,
                                )
                            }

                            entry<Screen.SkillDetail> { key ->
                                SkillDetailPage(skillName = key.skillName)
                            }

                            entry<Screen.MessageSearch> {
                                SearchPage()
                            }

                            entry<Screen.Stats> {
                                StatsPage()
                            }
                        }
                    )
                    AnimatedVisibility(
                        visible = showNavBar,
                        enter = slideInVertically(
                            animationSpec = NeuralMotion.settle(),
                        ) { it } + fadeIn(animationSpec = NeuralMotion.settle()),
                        exit = slideOutVertically(
                            animationSpec = NeuralMotion.press(),
                        ) { it } + fadeOut(animationSpec = NeuralMotion.press()),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .onSizeChanged { layout ->
                                if (layout.height > 0) navBandHeightPx = layout.height
                            }
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 8.dp),
                    ) {
                        NeuralFloatingNavBar(
                            selected = selectedTab,
                            onSelect = { tab ->
                                val target: Screen = when (tab) {
                                    NeuralTab.Chat -> lastChatScreen
                                    NeuralTab.Imagine -> Screen.MediaCreationSessions
                                    NeuralTab.Provider -> Screen.SettingProvider
                                    NeuralTab.Settings -> Screen.Setting
                                }
                                if (backStack.lastOrNull() != target) {
                                    navigator.clearAndNavigate(target)
                                }
                            },
                        )
                    }
                    if (BuildConfig.DEBUG) {
                        Text(
                            text = "[开发模式]",
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        )
                    }
                    AnimatedVisibility(
                        visible = migrationState is MigrationState.Migrating,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val state = migrationState as? MigrationState.Migrating
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = stringResource(R.string.db_migrating),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (state != null) {
                                    Text(
                                        text = "v${state.from} → v${state.to}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Toaster(
                        state = toastState,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
            }
        }
    }
}

sealed interface Screen : NavKey {
    @Serializable
    data class Chat(
        val id: String,
        val text: String? = null,
        val files: List<String> = emptyList(),
        val nodeId: String? = null
    ) : Screen

    @Serializable
    data class ShareHandler(val text: String, val streamUri: String? = null) : Screen

    @Serializable
    data object History : Screen

    @Serializable
    data object Favorite : Screen

    @Serializable
    data object Assistant : Screen

    @Serializable
    data class AssistantDetail(val id: String) : Screen

    @Serializable
    data class AssistantBasic(val id: String) : Screen

    @Serializable
    data class AssistantPrompt(val id: String) : Screen

    @Serializable
    data class AssistantMemory(val id: String) : Screen

    /** 记忆库 [memoryId] 里的一个文件，[path] 为 null 时新建 */
    @Serializable
    data class MemoryFile(val memoryId: String, val path: String? = null) : Screen

    @Serializable
    data class AssistantRequest(val id: String) : Screen

    @Serializable
    data class AssistantMcp(val id: String) : Screen

    @Serializable
    data class AssistantLocalTool(val id: String) : Screen

    @Serializable
    data class AssistantInjections(val id: String) : Screen

    @Serializable
    data object Translator : Screen

    @Serializable
    data object Setting : Screen

    @Serializable
    data object Backup : Screen

    @Serializable
    data object ImageGen : Screen

    @Serializable
    data object MediaCreationSessions : Screen

    @Serializable
    data class MediaCreation(val id: String) : Screen

    @Serializable
    data class WebView(val url: String = "", val contentId: String = "") : Screen

    @Serializable
    data object SettingTheme : Screen

    @Serializable
    data object SettingPreferences : Screen

    @Serializable
    data object SettingPreferencesTheme : Screen

    @Serializable
    data object SettingPreferencesNotification : Screen

    @Serializable
    data object SettingPreferencesGeneral : Screen

    @Serializable
    data object SettingPreferencesUI : Screen

    @Serializable
    data object SettingPreferencesNetwork : Screen

    @Serializable
    data object SettingProvider : Screen

    @Serializable
    data class SettingProviderDetail(val providerId: String) : Screen

    @Serializable
    data object SettingModels : Screen

    @Serializable
    data object SettingAbout : Screen

    @Serializable
    data object SettingSearch : Screen

    @Serializable
    data class SettingSearchDetail(val serviceId: String) : Screen

    @Serializable
    data object SettingSpeech : Screen

    @Serializable
    data object SettingMedia : Screen

    @Serializable
    data class SettingMediaProviderDetail(val providerId: String) : Screen

    @Serializable
    data object SettingMcp : Screen

    @Serializable
    data class SettingMcpDetail(val serverId: String) : Screen

    @Serializable
    data object SettingDonate : Screen

    @Serializable
    data object QuickStart : Screen

    @Serializable
    data object SettingFiles : Screen

    @Serializable
    data object SettingWeb : Screen

    @Serializable
    data object Debug : Screen

    @Serializable
    data object Log : Screen

    @Serializable
    data object Extensions : Screen

    @Serializable
    data object QuickMessages : Screen

    @Serializable
    data object Prompts : Screen

    @Serializable
    data object Skills : Screen

    @Serializable
    data object Workspaces : Screen

    @Serializable
    data class WorkspaceDetail(val id: String) : Screen

    @Serializable
    data class WorkspaceTerminal(val id: String) : Screen

    /** [id] 为 null 时新建 */
    @Serializable
    data class WorkspaceSshEditor(val id: String? = null) : Screen

    @Serializable
    data class WorkspaceFileEditor(val id: String, val area: String, val path: String) : Screen

    @Serializable
    data class SkillDetail(val skillName: String) : Screen

    @Serializable
    data object MessageSearch : Screen

    @Serializable
    data object Stats : Screen
}
