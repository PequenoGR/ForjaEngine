package com.forjaengine.editor.projects

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.forjaengine.coremodel.ProjectDocument
import com.forjaengine.coremodel.ProjectFormatException
import com.forjaengine.coremodel.ProjectStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ForjaAppState(private val store: ProjectStore) {
    var projects by mutableStateOf<List<ProjectDocument>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var project by mutableStateOf<ProjectDocument?>(null)
        private set

    suspend fun refreshProjects(): Result<Unit> {
        val result = withContext(Dispatchers.IO) { runCatching { store.list() } }
        loading = false
        return result.fold(
            onSuccess = { loaded ->
                projects = loaded
                Result.success(Unit)
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun loadProject(id: String): Result<ProjectDocument> {
        val result = withContext(Dispatchers.IO) { runCatching { store.load(id) } }
        return result.fold(
            onSuccess = { loaded ->
                project = loaded
                Result.success(loaded)
            },
            onFailure = {
                project = null
                Result.failure(it)
            },
        )
    }

    suspend fun createProject(rawName: String, firstSceneName: String): Result<ProjectDocument> {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val created = store.create(rawName, firstSceneName)
                created to store.list()
            }
        }
        return result.fold(
            onSuccess = { (created, loaded) ->
                projects = loaded
                project = created
                Result.success(created)
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun renameProject(id: String, rawName: String): Result<ProjectDocument> {
        val result = withContext(Dispatchers.IO) { runCatching { store.rename(id, rawName) } }
        return result.fold(
            onSuccess = { updated ->
                applyUpdated(updated)
                Result.success(updated)
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun duplicateProject(id: String, newName: String): Result<ProjectDocument> {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val copy = store.duplicate(id, newName)
                copy to store.list()
            }
        }
        return result.fold(
            onSuccess = { (copy, loaded) ->
                projects = loaded
                Result.success(copy)
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun deleteProject(id: String): Result<Unit> {
        val result = withContext(Dispatchers.IO) { runCatching { store.delete(id) } }
        return result.fold(
            onSuccess = {
                if (project?.id == id) {
                    project = null
                }
                projects = projects.filterNot { item -> item.id == id }
                Result.success(Unit)
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun updateProject(transform: (ProjectDocument) -> ProjectDocument): Result<ProjectDocument> {
        val current = project ?: return Result.failure(ProjectFormatException("Nenhum projeto aberto"))
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val updated = transform(current)
                store.save(updated)
                updated
            }
        }
        return result.fold(
            onSuccess = { updated ->
                applyUpdated(updated)
                Result.success(updated)
            },
            onFailure = { Result.failure(it) },
        )
    }

    private fun applyUpdated(updated: ProjectDocument) {
        if (project?.id == updated.id) {
            project = updated
        }
        val known = projects.any { it.id == updated.id }
        val next = if (known) {
            projects.map { if (it.id == updated.id) updated else it }
        } else {
            projects + updated
        }
        projects = next.sortedByDescending { it.updatedAtEpochMs }
    }
}
