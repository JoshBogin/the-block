package com.openlane.theblock.app.profile.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveThemeMode @Inject constructor(
    private val settings: SettingsRepository,
) {
    operator fun invoke(): Flow<ThemeMode> = settings.themeMode
}
