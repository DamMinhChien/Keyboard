import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Lõi logic dùng chung (Telex/VNI, bố cục phím, cài đặt, theme, gợi ý, clipboard...), không phụ thuộc UI.
// Android dùng trực tiếp; iOS nhận qua framework KeyboardCore và tự viết UI bằng SwiftUI.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
}

kotlin {
    jvmToolchain(libs.versions.jvmTarget.get().toInt())

    android {
        namespace = "com.damminhchien.keyboard.core"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.valueOf("JVM_${libs.versions.jvmTarget.get()}"))
        }
        withHostTest {}
    }

    // Chỉ biên dịch được trên macOS; trên Windows Gradle bỏ qua (kotlin.native.ignoreDisabledTargets).
    listOf(iosArm64(), iosSimulatorArm64(), iosX64()).forEach { target ->
        target.binaries.framework {
            baseName = "KeyboardCore"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.napier)
            api(libs.kotlinx.coroutines.core)
            api(libs.multiplatform.settings)
            api(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.multiplatform.settings.test)
        }
    }
}
