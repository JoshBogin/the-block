package com.openlane.theblock.fakes

import com.openlane.theblock.app.profile.domain.SettingsRepository
import com.openlane.theblock.app.profile.domain.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository(initial: ThemeMode = ThemeMode.System) : SettingsRepository {
    private val mode = MutableStateFlow(initial)

    var failWrites = false

    override val themeMode: Flow<ThemeMode> = mode

    override suspend fun setThemeMode(mode: ThemeMode) {
        if (failWrites) throw IOException("write failed")
        this.mode.value = mode
    }
}
