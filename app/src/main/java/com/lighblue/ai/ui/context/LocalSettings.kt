package com.lighblue.ai.ui.context

import androidx.compose.runtime.compositionLocalOf
import com.lighblue.ai.data.datastore.Settings

val LocalSettings = compositionLocalOf<Settings> {
    error("No SettingsStore provided")
}
