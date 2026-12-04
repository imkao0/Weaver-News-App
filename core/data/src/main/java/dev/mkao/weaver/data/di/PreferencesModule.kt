package dev.mkao.weaver.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dev.mkao.weaver.data.preferences.UserPreferencesRepository
import org.koin.dsl.module

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "weaver_settings",
)

val preferencesModule = module {
    single<DataStore<Preferences>> { get<Context>().dataStore }
    single { UserPreferencesRepository(get(), get()) }
}
