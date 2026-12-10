package com.damminhchien.keyboard.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module
import com.damminhchien.keyboard.data.local.AppDatabase
import com.damminhchien.keyboard.data.local.getDatabaseBuilder
import com.damminhchien.keyboard.data.remote.api.AuthApiService
import com.damminhchien.keyboard.data.remote.api.KtorClientFactory
import com.damminhchien.keyboard.data.remote.storage.TokenManager
import com.damminhchien.keyboard.data.remote.storage.createSettings
import com.damminhchien.keyboard.data.repository.AuthRepository
import com.damminhchien.keyboard.data.repository.AuthRepositoryImpl
import com.damminhchien.keyboard.ui.auth.LoginViewModel

val storageModule = module {
    single { createSettings() }
    singleOf(::TokenManager)
}

val networkModule = module {
    single { KtorClientFactory.create(get()) }
    singleOf(::AuthApiService)
}

val databaseModule = module {
    single<AppDatabase> {
        getDatabaseBuilder()
            .setDriver(BundledSQLiteDriver())
            .build()
    }
    single { get<AppDatabase>().userDao() }
}

val repositoryModule = module {
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
}

val viewModelModule = module {
    viewModelOf(::LoginViewModel)
}

val appModule = module {
    includes(storageModule, networkModule, databaseModule, repositoryModule, viewModelModule)
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(appModule)
    }
