package com.forjaengine.coremodel

import java.io.File
import java.io.IOException

class ProjectStore(rootDir: File) {
    private val projectsDir = File(rootDir, "projects")

    fun list(): List<ProjectDocument> {
        if (!projectsDir.isDirectory) return emptyList()
        val dirs = projectsDir.listFiles() ?: return emptyList()
        return dirs.asSequence()
            .filter { it.isDirectory && isSafeId(it.name) }
            .mapNotNull { dir -> runCatching { load(dir.name) }.getOrNull() }
            .sortedByDescending { it.updatedAtEpochMs }
            .toList()
    }

    fun create(
        rawName: String,
        firstSceneName: String,
        nowMs: Long = System.currentTimeMillis(),
    ): ProjectDocument {
        val name = NameRules.requireValid(rawName)
        val sceneName = NameRules.requireValid(firstSceneName)
        val project = ProjectDocument(
            id = Ids.newId(),
            name = name,
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
            settings = ProjectSettings(),
            scenes = listOf(SceneDocument(id = Ids.newId(), name = sceneName)),
        )
        save(project)
        return project
    }

    fun load(id: String): ProjectDocument {
        val file = projectFile(id)
        if (!file.isFile) {
            throw ProjectFormatException("Projeto nao encontrado: $id")
        }
        return ProjectJson.decode(file.readText(Charsets.UTF_8))
    }

    fun save(project: ProjectDocument) {
        val dir = projectDir(project.id)
        if (!dir.exists() && !dir.mkdirs()) {
            throw IOException("Nao foi possivel criar a pasta do projeto")
        }
        val assetsDir = File(dir, ASSETS_DIR)
        if (!assetsDir.exists() && !assetsDir.mkdirs()) {
            throw IOException("Nao foi possivel criar a pasta de assets do projeto")
        }
        val target = File(dir, PROJECT_FILE)
        val tmp = File(dir, "$PROJECT_FILE.tmp")
        tmp.writeText(ProjectJson.encode(project), Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
    }

    fun rename(
        id: String,
        rawName: String,
        nowMs: Long = System.currentTimeMillis(),
    ): ProjectDocument {
        val updated = load(id).renamed(rawName, nowMs)
        save(updated)
        return updated
    }

    fun duplicate(
        id: String,
        newName: String,
        nowMs: Long = System.currentTimeMillis(),
    ): ProjectDocument {
        val source = load(id)
        val copy = source.copy(
            id = Ids.newId(),
            name = NameRules.requireValid(newName),
            createdAtEpochMs = nowMs,
            updatedAtEpochMs = nowMs,
            scenes = source.scenes.map { scene -> scene.copy(id = Ids.newId()) },
        )
        save(copy)
        return copy
    }

    fun delete(id: String): Boolean {
        val dir = projectDir(id)
        if (!dir.exists()) return false
        return dir.deleteRecursively()
    }

    fun exists(id: String): Boolean = projectFile(id).isFile

    private fun projectDir(id: String): File {
        if (!isSafeId(id)) {
            throw ProjectFormatException("Id de projeto invalido: $id")
        }
        return File(projectsDir, id)
    }

    private fun projectFile(id: String): File = File(projectDir(id), PROJECT_FILE)

    private fun isSafeId(id: String): Boolean {
        if (id.isEmpty() || id.length > 64) return false
        return id.all { it in 'a'..'z' || it in '0'..'9' || it == '-' }
    }

    companion object {
        const val PROJECT_FILE = "project.json"
        const val ASSETS_DIR = "assets"
    }
}
