package com.openlane.theblock.fakes

import com.openlane.theblock.app.profile.domain.SettingsRepository
import com.openlane.theblock.app.profile.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository(initial: ThemeMode = ThemeMode.System) : SettingsRepository {
    private val mode = MutableStateFlow(initial)

    override val themeMode: Flow<ThemeMode> = mode

    override suspend fun setThemeMode(mode: ThemeMode) {
        this.mode.value = mode
    }
}
