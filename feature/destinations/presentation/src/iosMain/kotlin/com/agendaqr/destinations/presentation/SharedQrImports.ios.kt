package com.agendaqr.destinations.presentation

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

actual fun observeSharedQrImports(): Flow<QrImportResult> = emptyFlow()

actual fun observeImportErrors(): Flow<String> = emptyFlow()
