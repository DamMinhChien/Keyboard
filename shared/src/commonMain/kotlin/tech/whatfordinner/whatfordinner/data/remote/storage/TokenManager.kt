package tech.whatfordinner.whatfordinner.data.remote.storage

import com.russhwolf.settings.Settings

class TokenManager(private val settings: Settings) {

    fun saveToken(token: String) {
        settings.putString(KEY_TOKEN, token)
    }

    fun getToken(): String? {
        return settings.getStringOrNull(KEY_TOKEN)
    }

    fun clearToken() {
        settings.remove(KEY_TOKEN)
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank()
    }

    companion object {
        private const val KEY_TOKEN = "jwt_access_token"
    }
}
