package com.forjaengine.coremodel

fun ProjectDocument.scene(sceneId: String): SceneDocument? = scenes.firstOrNull { it.id == sceneId }

fun ProjectDocument.renamed(newName: String, nowMs: Long): ProjectDocument =
    copy(name = NameRules.requireValid(newName), updatedAtEpochMs = nowMs)

fun ProjectDocument.withSceneName(sceneId: String, newName: String, nowMs: Long): ProjectDocument {
    val validName = NameRules.requireValid(newName)
    requireScene(sceneId)
    return copy(
        scenes = scenes.map { scene ->
            if (scene.id == sceneId) scene.copy(name = validName) else scene
        },
        updatedAtEpochMs = nowMs,
    )
}

fun ProjectDocument.withAddedScene(
    sceneName: String,
    nowMs: Long,
    newSceneId: String = Ids.newId(),
): ProjectDocument {
    val validName = NameRules.requireValid(sceneName)
    if (scenes.any { it.id == newSceneId }) {
        throw ProjectFormatException("Cena ja existe: $newSceneId")
    }
    val scene = SceneDocument(id = newSceneId, name = validName)
    return copy(scenes = scenes + scene, updatedAtEpochMs = nowMs)
}

fun ProjectDocument.withRemovedScene(sceneId: String, nowMs: Long): ProjectDocument {
    requireScene(sceneId)
    if (scenes.size <= 1) {
        throw ProjectFormatException("O projeto precisa de pelo menos uma cena")
    }
    return copy(
        scenes = scenes.filterNot { it.id == sceneId },
        updatedAtEpochMs = nowMs,
    )
}

fun ProjectDocument.withEntityAdded(sceneId: String, entity: EntityDocument, nowMs: Long): ProjectDocument {
    requireScene(sceneId)
    val validEntity = entity.copy(name = NameRules.requireValid(entity.name))
    return copy(
        scenes = scenes.map { scene ->
            if (scene.id != sceneId) {
                scene
            } else {
                if (scene.entities.any { it.id == validEntity.id }) {
                    throw ProjectFormatException("Entidade ja existe: ${validEntity.id}")
                }
                scene.copy(entities = scene.entities + validEntity)
            }
        },
        updatedAtEpochMs = nowMs,
    )
}

fun ProjectDocument.withEntityUpdated(sceneId: String, entity: EntityDocument, nowMs: Long): ProjectDocument {
    requireScene(sceneId)
    val validEntity = entity.copy(name = NameRules.requireValid(entity.name))
    return copy(
        scenes = scenes.map { scene ->
            if (scene.id != sceneId) {
                scene
            } else {
                if (scene.entities.none { it.id == validEntity.id }) {
                    throw ProjectFormatException("Entidade nao encontrada: ${validEntity.id}")
                }
                scene.copy(
                    entities = scene.entities.map { current ->
                        if (current.id == validEntity.id) validEntity else current
                    },
                )
            }
        },
        updatedAtEpochMs = nowMs,
    )
}

fun ProjectDocument.withEntityRemoved(sceneId: String, entityId: String, nowMs: Long): ProjectDocument {
    requireScene(sceneId)
    return copy(
        scenes = scenes.map { scene ->
            if (scene.id == sceneId) {
                scene.copy(entities = scene.entities.filterNot { it.id == entityId })
            } else {
                scene
            }
        },
        updatedAtEpochMs = nowMs,
    )
}

private fun ProjectDocument.requireScene(sceneId: String) {
    if (scenes.none { it.id == sceneId }) {
        throw ProjectFormatException("Cena nao encontrada: $sceneId")
    }
}
