package com.openlane.theblock.testing

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.core.di.NetworkModule
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json

fun inMemoryDatabase(): TheBlockDatabase =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), TheBlockDatabase::class.java)
        .allowMainThreadQueries()
        .build()

fun mockClient(handler: MockRequestHandler): HttpClient =
    HttpClient(MockEngine(handler)) {
        expectSuccess = true
        install(ContentNegotiation) { json(NetworkModule.provideJson()) }
    }
