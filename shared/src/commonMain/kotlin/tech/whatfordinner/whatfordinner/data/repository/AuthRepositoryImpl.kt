package tech.whatfordinner.whatfordinner.data.repository

import kotlinx.coroutines.flow.Flow
import tech.whatfordinner.whatfordinner.data.local.dao.UserDao
import tech.whatfordinner.whatfordinner.data.local.entity.UserEntity
import tech.whatfordinner.whatfordinner.data.remote.api.AuthApiService
import tech.whatfordinner.whatfordinner.data.remote.dto.LoginRequestDto
import tech.whatfordinner.whatfordinner.data.remote.dto.LoginResponseDto
import tech.whatfordinner.whatfordinner.data.remote.storage.TokenManager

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
