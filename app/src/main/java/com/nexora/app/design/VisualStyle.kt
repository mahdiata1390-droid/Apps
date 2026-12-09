package com.nexora.app.design

import androidx.compose.runtime.staticCompositionLocalOf

/** Liquid Glass is now an optional appearance mode. The new solid signature design is the default. */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }
