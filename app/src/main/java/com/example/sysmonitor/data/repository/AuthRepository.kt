package com.example.sysmonitor.data.repository

import com.example.sysmonitor.data.model.LoginResponse
import com.example.sysmonitor.data.model.UserResponse
import kotlinx.coroutines.delay

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(email: String, password: String, name: String): Result<LoginResponse>
}

class AuthRepositoryImpl : AuthRepository {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        delay(1200) // Simulate network delay
        val pass = MockDataStore.passwords[email]
        if (pass != null && pass == password) {
            val user = MockDataStore.users.find { it.email == email }
            return Result.success(
                LoginResponse(
                    accessToken = "mock_token_${System.currentTimeMillis()}",
                    token = null,
                    user = user
                )
            )
        }
        return Result.failure(Exception("Identifiants incorrects"))
    }

    override suspend fun register(email: String, password: String, name: String): Result<LoginResponse> {
        delay(1500) // Simulate network delay
        if (MockDataStore.passwords.containsKey(email)) {
            return Result.failure(Exception("Cet e-mail est déjà utilisé"))
        }
        
        val newUser = UserResponse(
            id = System.currentTimeMillis().toString(),
            name = name,
            email = email,
            role = "user"
        )
        MockDataStore.users.add(newUser)
        MockDataStore.passwords[email] = password
        
        return Result.success(
            LoginResponse(
                accessToken = "mock_token_${System.currentTimeMillis()}",
                token = null,
                user = newUser
            )
        )
    }
}