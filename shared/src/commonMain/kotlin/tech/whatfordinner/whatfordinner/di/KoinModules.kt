package tech.whatfordinner.whatfordinner.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module
import tech.whatfordinner.whatfordinner.data.local.AppDatabase
import tech.whatfordinner.whatfordinner.data.local.getDatabaseBuilder
import tech.whatfordinner.whatfordinner.data.remote.api.AuthApiService
import tech.whatfordinner.whatfordinner.data.remote.api.KtorClientFactory
import tech.whatfordinner.whatfordinner.data.remote.storage.TokenManager
import tech.whatfordinner.whatfordinner.data.remote.storage.createSettings
import tech.whatfordinner.whatfordinner.data.repository.AuthRepository
import tech.whatfordinner.whatfordinner.data.repository.AuthRepositoryImpl
import tech.whatfordinner.whatfordinner.ui.auth.LoginViewModel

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
