package com.example.sysmonitor.data.repository

import com.example.sysmonitor.data.model.CreateServerRequest
import com.example.sysmonitor.data.model.ServerModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

interface ServerRepository {
    val serversFlow: StateFlow<List<ServerModel>>
    suspend fun createServer(request: CreateServerRequest): Result<ServerModel>
    suspend fun deleteServer(id: String): Result<Unit>
    suspend fun updateServerStatus(id: String, status: String): Result<Unit>
}

class ServerRepositoryImpl(private val tokenManager: TokenManager) : ServerRepository {

    override val serversFlow: StateFlow<List<ServerModel>> = MockDataStore.servers

    override suspend fun createServer(request: CreateServerRequest): Result<ServerModel> {
        delay(800) // Simulate network latency
        val newServer = MockDataStore.addServer(request)
        return Result.success(newServer)
    }

    override suspend fun deleteServer(id: String): Result<Unit> {
        delay(600)
        MockDataStore.deleteServer(id)
        return Result.success(Unit)
    }

    override suspend fun updateServerStatus(id: String, status: String): Result<Unit> {
        delay(1200)
        MockDataStore.updateServerStatus(id, status)
        return Result.success(Unit)
    }
}