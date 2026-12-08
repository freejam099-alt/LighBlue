package com.lighblue.ai.di

import com.lighblue.ai.ui.pages.assistant.AssistantVM
import com.lighblue.ai.ui.pages.assistant.detail.AssistantDetailVM
import com.lighblue.ai.ui.pages.backup.BackupVM
import com.lighblue.ai.ui.pages.chat.ChatDrawerVM
import com.lighblue.ai.ui.pages.chat.ChatVM
import com.lighblue.ai.ui.pages.debug.DebugVM
import com.lighblue.ai.ui.pages.extensions.PromptVM
import com.lighblue.ai.ui.pages.extensions.QuickMessagesVM
import com.lighblue.ai.ui.pages.extensions.skills.SkillDetailVM
import com.lighblue.ai.ui.pages.extensions.skills.SkillsVM
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceDetailVM
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceSshEditorVM
import com.lighblue.ai.ui.pages.extensions.workspace.WorkspaceVM
import com.lighblue.ai.ui.pages.favorite.FavoriteVM
import com.lighblue.ai.ui.pages.history.HistoryVM
import com.lighblue.ai.ui.pages.imggen.ImgGenVM
import com.lighblue.ai.ui.pages.mediacreation.MediaCreationSessionsVM
import com.lighblue.ai.ui.pages.mediacreation.MediaCreationVM
import com.lighblue.ai.ui.pages.memory.MemoryFileVM
import com.lighblue.ai.ui.pages.quickstart.QuickStartVM
import com.lighblue.ai.ui.pages.search.SearchVM
import com.lighblue.ai.ui.pages.setting.SettingVM
import com.lighblue.ai.ui.pages.share.handler.ShareHandlerVM
import com.lighblue.ai.ui.pages.stats.StatsVM
import com.lighblue.ai.ui.pages.translator.TranslatorVM
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModel<ChatVM> { params ->
        ChatVM(
            id = params.get(),
            context = get(),
            settingsStore = get(),
            chatService = get(),
            updateChecker = get(),
            filesManager = get(),
            favoriteRepository = get(),
            backgroundShellManager = get(),
            draftStore = get(),
            appScope = get(),
        )
    }
    viewModelOf(::ChatDrawerVM)
    viewModelOf(::SettingVM)
    viewModelOf(::DebugVM)
    viewModelOf(::HistoryVM)
    viewModelOf(::AssistantVM)
    viewModel<AssistantDetailVM> {
        AssistantDetailVM(
            id = it.get(),
            settingsStore = get(),
            memoryRepository = get(),
            memoryConsolidationScheduler = get(),
            filesManager = get(),
            skillManager = get(),
            workspaceRepository = get(),
        )
    }
    viewModel<MemoryFileVM> {
        MemoryFileVM(
            memoryId = it[0],
            path = it[1],
            memoryRepository = get(),
        )
    }
    viewModelOf(::TranslatorVM)
    viewModel<ShareHandlerVM> {
        ShareHandlerVM(
            text = it.get(),
            settingsStore = get(),
        )
    }
    viewModelOf(::BackupVM)
    viewModelOf(::QuickStartVM)
    viewModelOf(::ImgGenVM)
    viewModelOf(::MediaCreationSessionsVM)
    viewModel<MediaCreationVM> {
        MediaCreationVM(
            id = it.get(),
            context = get(),
            settingsStore = get(),
            repository = get(),
            service = get(),
            remoteFileStore = get(),
            appScope = get(),
        )
    }
    viewModelOf(::PromptVM)
    viewModelOf(::QuickMessagesVM)
    viewModelOf(::SkillsVM)
    viewModelOf(::SkillDetailVM)
    viewModelOf(::WorkspaceVM)
    viewModel<WorkspaceDetailVM> {
        WorkspaceDetailVM(
            id = it.get(),
            repository = get(),
            terminalSessionManager = get(),
            backgroundShellManager = get(),
        )
    }
    viewModel<WorkspaceSshEditorVM> {
        WorkspaceSshEditorVM(
            id = it.getOrNull(),
            repository = get(),
        )
    }
    viewModelOf(::FavoriteVM)
    viewModelOf(::SearchVM)
    viewModelOf(::StatsVM)
}
