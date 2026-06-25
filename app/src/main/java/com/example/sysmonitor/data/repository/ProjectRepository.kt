package com.example.sysmonitor.data.repository

import com.example.sysmonitor.data.model.CreateProjectRequest
import com.example.sysmonitor.data.model.ProjectModel
import com.example.sysmonitor.data.model.ServerDropdownItem

import kotlinx.coroutines.flow.StateFlow

class ProjectRepository {
    val projectsFlow: StateFlow<List<ProjectModel>> = MockDataStore.projects

    suspend fun createProject(request: CreateProjectRequest): Result<ProjectModel> {
        val project = MockDataStore.addProject(request)
        return Result.success(project)
    }

    suspend fun deleteProject(id: String): Result<Unit> {
        MockDataStore.deleteProject(id)
        return Result.success(Unit)
    }
    
    suspend fun deployProject(id: String): Result<Unit> {
        MockDataStore.deployProject(id)
        return Result.success(Unit)
    }
    
    suspend fun restartProject(id: String): Result<Unit> {
        MockDataStore.restartProject(id)
        return Result.success(Unit)
    }
    
    suspend fun stopProject(id: String): Result<Unit> {
        MockDataStore.stopProject(id)
        return Result.success(Unit)
    }

    suspend fun getServersForDropdown(): Result<List<ServerDropdownItem>> {
        val servers = MockDataStore.servers.value.map {
            ServerDropdownItem(it.id, it.name)
        }
        return Result.success(servers)
    }
}