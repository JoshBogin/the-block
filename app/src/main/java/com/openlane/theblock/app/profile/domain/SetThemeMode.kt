package com.openlane.theblock.app.profile.domain

import javax.inject.Inject

class SetThemeMode @Inject constructor(
    private val settings: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = settings.setThemeMode(mode)
}
