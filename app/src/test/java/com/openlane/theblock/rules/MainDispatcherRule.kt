package com.openlane.theblock.rules

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    // Set on construction, not in starting(): test classes build their ViewModel in a field
    // initializer, which runs before the rule starts, and viewModelScope captures Main then.
    init {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) = Dispatchers.resetMain()
}
