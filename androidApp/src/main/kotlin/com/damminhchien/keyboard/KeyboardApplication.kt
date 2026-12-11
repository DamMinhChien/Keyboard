package com.damminhchien.keyboard

import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import com.damminhchien.keyboard.di.sharedModule
import com.damminhchien.keyboard.ime.PanelDataStore
import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.settings.UiLanguage
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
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
        observeUiLanguage(koin.get<SettingsStore>())
    }

    /**
     * Đổi ngôn ngữ giao diện (app và bàn phím) khi người dùng chọn ở Cài đặt hoặc ô cài đặt nhanh.
     * Chỉ từ Android 13 có API này; lần phát đầu bị bỏ qua vì hệ thống đã nhớ ngôn ngữ app từ trước.
     */
    private fun observeUiLanguage(store: SettingsStore) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        scope.launch {
            store.settings.map { it.uiLanguage }.distinctUntilChanged().drop(1).collect { applyUiLanguage(it) }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun applyUiLanguage(language: UiLanguage) {
        val locales = language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
        getSystemService(LocaleManager::class.java).applicationLocales = locales
    }

    companion object {
        const val PANEL_STORE = "panel"
    }
}
