package com.forjaengine.coremodel

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

object ProjectJson {
    const val CURRENT_FORMAT_VERSION: Int = JsonMigrations.CURRENT_FORMAT_VERSION

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(project: ProjectDocument): String {
        val normalized = project.copy(formatVersion = CURRENT_FORMAT_VERSION)
        return json.encodeToString(ProjectDocument.serializer(), normalized)
    }

    fun decode(text: String): ProjectDocument {
        if (text.isBlank()) {
            throw ProjectFormatException("Arquivo de projeto vazio")
        }
        val root = try {
            json.parseToJsonElement(text).jsonObject
        } catch (e: Exception) {
            throw ProjectFormatException("JSON invalido: ${e.message ?: "erro desconhecido"}")
        }
        val migrated = JsonMigrations.migrate(root)
        return try {
            json.decodeFromJsonElement(ProjectDocument.serializer(), migrated)
        } catch (e: Exception) {
            throw ProjectFormatException("Projeto invalido: ${e.message ?: "erro desconhecido"}")
        }
    }
}
