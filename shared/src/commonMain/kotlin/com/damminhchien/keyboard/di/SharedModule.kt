package com.damminhchien.keyboard.di

import com.damminhchien.keyboard.settings.SettingsStore
import com.damminhchien.keyboard.settings.SettingsStoreImpl
import org.koin.dsl.module

/** Phần Koin dùng chung; nền tảng khai báo thêm `Settings` cụ thể. */
val sharedModule = module {
    single<SettingsStore> { SettingsStoreImpl(get()) }
}
