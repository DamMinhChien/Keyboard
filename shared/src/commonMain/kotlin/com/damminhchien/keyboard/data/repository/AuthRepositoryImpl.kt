package com.damminhchien.keyboard.data.repository

import kotlinx.coroutines.flow.Flow
import com.damminhchien.keyboard.data.local.dao.UserDao
import com.damminhchien.keyboard.data.local.entity.UserEntity
import com.damminhchien.keyboard.data.remote.api.AuthApiService
import com.damminhchien.keyboard.data.remote.dto.LoginRequestDto
import com.damminhchien.keyboard.data.remote.dto.LoginResponseDto
import com.damminhchien.keyboard.data.remote.storage.TokenManager

class AuthRepositoryImpl(
    private val apiService: AuthApiService,
    private val tokenManager: TokenManager,
    private val userDao: UserDao
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<LoginResponseDto> {
        return runCatching {
            val response = apiService.login(LoginRequestDto(username, password))
            tokenManager.saveToken(response.accessToken)

            response.user?.let { userDto ->
                userDao.insertUser(
                    UserEntity(
                        id = userDto.id,
                        username = userDto.username,
                        email = userDto.email,
                        fullName = userDto.fullName
                    )
                )
            }
            response
        }
    }

    override fun getLoggedInUser(): Flow<UserEntity?> {
        return userDao.getUserFlow()
    }

    override suspend fun logout() {
        tokenManager.clearToken()
        userDao.clearUsers()
    }

    override fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }
}
