package com.materialpipe.app.ui.components

import androidx.compose.runtime.compositionLocalOf
import com.materialpipe.app.core.repository.DeArrowManager

val LocalDeArrowManager = compositionLocalOf<DeArrowManager> {
    error("No DeArrowManager provided")
}
