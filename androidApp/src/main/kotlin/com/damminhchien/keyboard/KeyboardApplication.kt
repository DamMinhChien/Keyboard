package com.damminhchien.keyboard

import android.app.Application
import android.content.Context
import com.damminhchien.keyboard.di.sharedModule
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import com.damminhchien.keyboard.ime.PanelDataStore

class KeyboardApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@KeyboardApplication)
            modules(
                sharedModule,
                module {
                    // Giữ tên file cũ để cài đặt đã lưu không mất.
                    single<Settings>(named(PANEL_STORE)) {
                        // Lịch sử bảng tạm, emoji gần đây: file riêng để loại khỏi sao lưu.
                        SharedPreferencesSettings(
                            androidContext().getSharedPreferences(PanelDataStore.FILE_NAME, Context.MODE_PRIVATE),
                        )
                    }
                    single<Settings> {
                        SharedPreferencesSettings(
                            androidContext().getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE),
                        )
                    }
                },
            )
        }
        // Dữ liệu bảng từng nằm chung file với cài đặt: chuyển sang file riêng (không làm gì nếu đã chuyển).
        val koin = org.koin.mp.KoinPlatform.getKoin()
        PanelDataStore.migrate(koin.get<Settings>(), koin.get<Settings>(named(PANEL_STORE)))
    }

    companion object {
        const val PANEL_STORE = "panel"
    }
}
