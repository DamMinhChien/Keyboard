package com.damminhchien.keyboard

import android.app.Application
import android.content.Context
import com.damminhchien.keyboard.di.sharedModule
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class KeyboardApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KeyboardApplication)
            modules(
                sharedModule,
                module {
                    // Giữ tên file cũ để cài đặt đã lưu không mất.
                    single<Settings> {
                        SharedPreferencesSettings(
                            androidContext().getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE),
                        )
                    }
                },
            )
        }
    }
}
