package com.openlane.theblock.app.profile.domain

import kotlinx.coroutines.flow.Flow

enum class ThemeMode { System, Light, Dark }

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
