package com.lighblue.ai.ui.context

import androidx.compose.runtime.staticCompositionLocalOf
import com.lighblue.ui.toast.ToasterState

val LocalToaster = staticCompositionLocalOf<ToasterState> { error("Not provided") }