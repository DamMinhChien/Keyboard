package com.damminhchien.keyboard.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.damminhchien.keyboard.data.remote.dto.LoginRequestDto
import com.damminhchien.keyboard.data.remote.dto.LoginResponseDto

class AuthApiService(private val client: HttpClient) {

    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return client.post("/api/v1/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}
