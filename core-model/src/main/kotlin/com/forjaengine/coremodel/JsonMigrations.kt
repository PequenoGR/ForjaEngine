package com.forjaengine.coremodel

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

object JsonMigrations {
    const val CURRENT_FORMAT_VERSION: Int = 1

    fun migrate(root: JsonObject): JsonObject {
        val version = readVersion(root)
        if (version > CURRENT_FORMAT_VERSION) {
            throw ProjectFormatException(
                "Formato $version mais novo do que o suportado ($CURRENT_FORMAT_VERSION)",
            )
        }
        var current = root
        if (version < 1) {
            current = migrateV0ToV1(current)
        }
        return JsonObject(current + ("formatVersion" to JsonPrimitive(CURRENT_FORMAT_VERSION)))
    }

    fun readVersion(root: JsonObject): Int {
        val element = root["formatVersion"]
        if (element == null || element is JsonNull) return 0
        if (element !is JsonPrimitive) {
            throw ProjectFormatException("Campo formatVersion invalido")
        }
        val value = if (element.isString) {
            element.content.toIntOrNull()
        } else {
            element.intOrNull
        }
        return value ?: throw ProjectFormatException("Campo formatVersion invalido")
    }

    private fun migrateV0ToV1(root: JsonObject): JsonObject {
        val out = root.toMutableMap()

        val legacyTitle = (out["title"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        if (out["name"] == null && legacyTitle != null) {
            out["name"] = JsonPrimitive(legacyTitle)
        }

        if (out["createdAtEpochMs"] == null) {
            out["createdAtEpochMs"] = JsonPrimitive(0L)
        }
        if (out["updatedAtEpochMs"] == null) {
            out["updatedAtEpochMs"] = JsonPrimitive(0L)
        }

        if (out["settings"] !is JsonObject) {
            out["settings"] = buildJsonObject {
                put("designWidth", 1280)
                put("designHeight", 720)
            }
        }

        val scenes = out["scenes"] as? JsonArray ?: JsonArray(emptyList())
        out["scenes"] = JsonArray(scenes.map { migrateSceneV0ToV1(it) })

        return JsonObject(out)
    }

    private fun migrateSceneV0ToV1(element: JsonElement): JsonElement {
        val scene = element as? JsonObject ?: return element
        val out = scene.toMutableMap()
        if (out["formatVersion"] == null) {
            out["formatVersion"] = JsonPrimitive(CURRENT_FORMAT_VERSION)
        }
        val entities = out["entities"] as? JsonArray ?: JsonArray(emptyList())
        out["entities"] = JsonArray(entities.map { migrateEntityV0ToV1(it) })
        return JsonObject(out)
    }

    private fun migrateEntityV0ToV1(element: JsonElement): JsonElement {
        val entity = element as? JsonObject ?: return element
        val out = entity.toMutableMap()

        val legacyX = out.remove("posX")
        val legacyY = out.remove("posY")
        if (out["x"] == null && legacyX != null) out["x"] = legacyX
        if (out["y"] == null && legacyY != null) out["y"] = legacyY

        if (out["x"] == null) out["x"] = JsonPrimitive(0)
        if (out["y"] == null) out["y"] = JsonPrimitive(0)
        if (out["rotation"] == null) out["rotation"] = JsonPrimitive(0)
        if (out["scaleX"] == null) out["scaleX"] = JsonPrimitive(1)
        if (out["scaleY"] == null) out["scaleY"] = JsonPrimitive(1)
        if (out["kind"] == null) out["kind"] = JsonPrimitive(EntityKind.EMPTY.name)

        return JsonObject(out)
    }
}
