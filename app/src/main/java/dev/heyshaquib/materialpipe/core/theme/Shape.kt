package dev.heyshaquib.materialpipe.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val MaterialPipeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),    // Chips
    small = RoundedCornerShape(8.dp),          // Cards
    medium = RoundedCornerShape(12.dp),        // Dialogs
    large = RoundedCornerShape(16.dp),         // Bottom sheets
    extraLarge = RoundedCornerShape(28.dp),    // FAB
)
