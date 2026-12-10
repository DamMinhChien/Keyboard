import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Lõi logic dùng chung (Telex/VNI, bố cục phím, cài đặt, theme, gợi ý, clipboard...), không phụ thuộc UI.
// Android dùng trực tiếp; iOS nhận qua framework KeyboardCore và tự viết UI bằng SwiftUI.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    jvmToolchain(libs.versions.jvmTarget.get().toInt())

    androidTarget {
        compilerOptions {
            jvmTarget = JvmTarget.valueOf("JVM_${libs.versions.jvmTarget.get()}")
        }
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

configure<LibraryExtension> {
    namespace = "com.damminhchien.keyboard.core"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
        targetCompatibility = JavaVersion.toVersion(libs.versions.jvmTarget.get())
    }
}
