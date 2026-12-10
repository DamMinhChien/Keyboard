package tech.whatfordinner.whatfordinner

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import tech.whatfordinner.whatfordinner.data.repository.AuthRepository
import tech.whatfordinner.whatfordinner.di.appModule
import tech.whatfordinner.whatfordinner.ui.auth.LoginScreen
import tech.whatfordinner.whatfordinner.ui.auth.LoginViewModel
import tech.whatfordinner.whatfordinner.ui.home.HomeScreen

@Composable
fun App() {
    KoinApplication(application = {
        modules(appModule)
    }) {
        MaterialTheme {
            val authRepository: AuthRepository = koinInject()
            var currentScreen by remember {
                mutableStateOf(if (authRepository.isLoggedIn()) "home" else "login")
            }
            val scope = rememberCoroutineScope()

            when (currentScreen) {
                "login" -> {
                    val viewModel: LoginViewModel = koinViewModel()
                    LoginScreen(
                        viewModel = viewModel,
                        onNavigateToHome = {
                            currentScreen = "home"
                        }
                    )
                }
                "home" -> {
                    HomeScreen(
                        userName = "User",
                        onLogout = {
                            scope.launch {
                                authRepository.logout()
                                currentScreen = "login"
                            }
                        }
                    )
                }
            }
        }
    }
}
