package dev.heyshaquib.materialpipe.ui.components

import androidx.compose.runtime.compositionLocalOf
import dev.heyshaquib.materialpipe.core.repository.DeArrowManager

val LocalDeArrowManager = compositionLocalOf<DeArrowManager> {
    error("No DeArrowManager provided")
}
