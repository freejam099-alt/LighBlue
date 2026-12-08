package com.lighblue.ai.di

import android.content.Context
import com.lighblue.ai.data.files.ChatDraftStore
import com.lighblue.ai.data.files.FileFolders
import com.lighblue.ai.data.files.FilesManager
import com.lighblue.ai.data.repository.ConversationRepository
import com.lighblue.ai.data.repository.FavoriteRepository
import com.lighblue.ai.data.repository.FilesRepository
import com.lighblue.ai.data.repository.FolderRepository
import com.lighblue.ai.data.repository.GenMediaRepository
import com.lighblue.ai.data.repository.MediaCreationRepository
import com.lighblue.ai.data.repository.MemoryRepository
import com.lighblue.ai.data.repository.TranslationHistoryRepository
import com.lighblue.ai.data.repository.WorkspaceRepository
import com.lighblue.ai.data.skills.SkillManager
import com.lighblue.ai.data.sync.importer.DeepSeekMigrator
import com.lighblue.workspace.ProotShellRunner
import com.lighblue.workspace.RootfsInstaller
import com.lighblue.workspace.WorkspaceBindMount
import com.lighblue.workspace.WorkspaceManager
import com.lighblue.workspace.ssh.SshConnectionPool
import org.koin.dsl.module
import org.koin.dsl.onClose
import java.io.File

val repositoryModule = module {
    single {
        ConversationRepository(get(), get(), get(), get(), get(), get())
    }

    single {
        FolderRepository(get(), get())
    }

    single {
        MemoryRepository(get())
    }

    single {
        TranslationHistoryRepository(get())
    }

    single {
        GenMediaRepository(get())
    }

    single {
        MediaCreationRepository(context = get(), database = get(), dao = get(), json = get())
    }

    single {
        FilesRepository(get())
    }

    single {
        FavoriteRepository(get())
    }

    single {
        val context: Context = get()
        WorkspaceManager(
            baseDir = File(context.filesDir, "workspaces"),
            shellRunner = ProotShellRunner(
                nativeLibraryDir = File(context.applicationInfo.nativeLibraryDir),
            ),
            // 同一份挂载表同时用于 PRoot 的 -b 参数 (命令执行与终端)、文件工具的路径解析和写入审批, 避免多处漂移
            bindMounts = listOf(
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.SKILLS).apply { mkdirs() },
                    target = "/skills",
                    writable = true,
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.BUILTIN_SKILLS).apply { mkdirs() },
                    target = "/builtin_skills",
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.TOOL_OUTPUTS).apply { mkdirs() },
                    target = "/tool_outputs",
                ),
                WorkspaceBindMount(
                    source = File(context.filesDir, FileFolders.UPLOAD).apply { mkdirs() },
                    target = "/upload",
                ),
            ),
        )
    }

    single {
        RootfsInstaller(get())
    }

    single {
        SshConnectionPool()
    } onClose { it?.close() }

    single {
        WorkspaceRepository(get(), get(), get(), get(), get())
    }

    single {
        FilesManager(get(), get(), get())
    }

    single {
        ChatDraftStore(get(), get())
    }

    single {
        SkillManager(get(), get())
    }

    single {
        DeepSeekMigrator(get(), get(), get(), get())
    }
}
