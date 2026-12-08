package com.lighblue.ai.ui.context

import androidx.compose.runtime.compositionLocalOf
import com.lighblue.ai.ui.hooks.CustomAsrState

val LocalASRState = compositionLocalOf<CustomAsrState> { error("Not provided yet") }

