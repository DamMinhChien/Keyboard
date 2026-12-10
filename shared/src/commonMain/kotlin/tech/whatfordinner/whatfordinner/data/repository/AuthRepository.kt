package tech.whatfordinner.whatfordinner.data.repository

import kotlinx.coroutines.flow.Flow
import tech.whatfordinner.whatfordinner.data.local.entity.UserEntity
import tech.whatfordinner.whatfordinner.data.remote.dto.LoginResponseDto

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<LoginResponseDto>
    fun getLoggedInUser(): Flow<UserEntity?>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
