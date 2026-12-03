package com.nexora.app.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** Convenience for one-off reads; repositories expose flows for the UI and history for actions. */
suspend fun <T> firstValue(flow: Flow<T>): T = flow.first()
