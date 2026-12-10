package com.damminhchien.keyboard.data.repository

import kotlinx.coroutines.flow.Flow
import com.damminhchien.keyboard.data.local.entity.UserEntity
import com.damminhchien.keyboard.data.remote.dto.LoginResponseDto

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<LoginResponseDto>
    fun getLoggedInUser(): Flow<UserEntity?>
    suspend fun logout()
    fun isLoggedIn(): Boolean
}
