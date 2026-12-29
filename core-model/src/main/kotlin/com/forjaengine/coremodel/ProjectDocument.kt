package com.forjaengine.coremodel

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ProjectDocument(
    val formatVersion: Int = ProjectJson.CURRENT_FORMAT_VERSION,
    val id: String,
    val name: String,
    val createdAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L,
    val settings: ProjectSettings = ProjectSettings(),
    val scenes: List<SceneDocument> = emptyList(),
)

@Serializable
data class ProjectSettings(
    val designWidth: Int = 1280,
    val designHeight: Int = 720,
)

@Serializable
data class SceneDocument(
    val formatVersion: Int = ProjectJson.CURRENT_FORMAT_VERSION,
    val id: String,
    val name: String,
    val entities: List<EntityDocument> = emptyList(),
)

@Serializable
data class EntityDocument(
    val id: String,
    val name: String,
    val kind: EntityKind = EntityKind.EMPTY,
    val x: Float = 0f,
    val y: Float = 0f,
    val rotation: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
)

@Serializable
enum class EntityKind {
    EMPTY,
    CAMERA,
    SPRITE,
}

object Ids {
    fun newId(): String = UUID.randomUUID().toString()
}

object NameRules {
    const val MAX_LENGTH = 60
    private val WHITESPACE = Regex("\\s+")

    fun normalize(raw: String): String = raw.trim().replace(WHITESPACE, " ")

    fun copyName(original: String, suffix: String): String {
        val base = normalize(original)
        val cleanSuffix = normalize(suffix)
        if (cleanSuffix.isEmpty()) return base.take(MAX_LENGTH).trimEnd()
        val full = "$base $cleanSuffix"
        if (full.length <= MAX_LENGTH) return full
        val room = (MAX_LENGTH - cleanSuffix.length - 1).coerceAtLeast(1)
        return "${base.take(room).trimEnd()} $cleanSuffix"
    }

    fun isValid(raw: String): Boolean {
        val normalized = normalize(raw)
        return normalized.isNotEmpty() && normalized.length <= MAX_LENGTH
    }

    fun requireValid(raw: String): String {
        val normalized = normalize(raw)
        if (normalized.isEmpty()) {
            throw ProjectFormatException("O nome nao pode ficar vazio")
        }
        if (normalized.length > MAX_LENGTH) {
            throw ProjectFormatException("O nome pode ter no maximo $MAX_LENGTH caracteres")
        }
        return normalized
    }
}

class ProjectFormatException(message: String) : IllegalArgumentException(message)
