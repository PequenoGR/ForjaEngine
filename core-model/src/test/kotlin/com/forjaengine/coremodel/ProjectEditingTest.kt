package com.forjaengine.coremodel

import org.testng.Assert.assertEquals
import org.testng.Assert.assertFalse
import org.testng.Assert.assertTrue
import org.testng.annotations.Test

class ProjectEditingTest {

    private val sceneId = "22222222-2222-4222-8222-222222222222"
    private val otherSceneId = "44444444-4444-4444-8444-444444444444"
    private val entityId = "33333333-3333-4333-8333-333333333333"

    private fun baseProject(): ProjectDocument = ProjectDocument(
        id = "11111111-1111-4111-8111-111111111111",
        name = "Projeto",
        createdAtEpochMs = 100L,
        updatedAtEpochMs = 100L,
        scenes = listOf(
            SceneDocument(
                id = sceneId,
                name = "Cena 1",
                entities = listOf(
                    EntityDocument(id = entityId, name = "Caixa", x = 1f, y = 2f),
                ),
            ),
            SceneDocument(id = otherSceneId, name = "Cena 2"),
        ),
    )

    @Test
    fun sceneFindsById() {
        val project = baseProject()

        assertEquals(project.scene(sceneId)?.name.orEmpty(), "Cena 1")
        assertTrue(project.scene("inexistente") == null)
    }

    @Test
    fun renamedNormalizesAndUpdatesTimestamp() {
        val renamed = baseProject().renamed("  Meu   projeto  ", 500L)

        assertEquals(renamed.name, "Meu projeto")
        assertEquals(renamed.updatedAtEpochMs, 500L)
        assertEquals(renamed.createdAtEpochMs, 100L)
    }

    @Test
    fun renamedRejectsInvalidNames() {
        expectFailure<ProjectFormatException> { baseProject().renamed("   ", 500L) }
        expectFailure<ProjectFormatException> { baseProject().renamed("x".repeat(61), 500L) }
        assertEquals(baseProject().renamed("x".repeat(60), 500L).name.length, 60)
    }

    @Test
    fun withSceneNameRenamesOnlyTargetScene() {
        val updated = baseProject().withSceneName(sceneId, "  Fase   inicial ", 900L)

        assertEquals(updated.scene(sceneId)?.name.orEmpty(), "Fase inicial")
        assertEquals(updated.scene(otherSceneId)?.name.orEmpty(), "Cena 2")
        assertEquals(updated.updatedAtEpochMs, 900L)
    }

    @Test
    fun withSceneNameRejectsUnknownSceneAndInvalidName() {
        expectFailure<ProjectFormatException> { baseProject().withSceneName("nao-existe", "Nova", 1L) }
        expectFailure<ProjectFormatException> { baseProject().withSceneName(sceneId, " ", 1L) }
    }

    @Test
    fun withAddedSceneAppendsSceneWithNewId() {
        val newId = "55555555-5555-4555-8555-555555555555"

        val updated = baseProject().withAddedScene("  Cena   nova ", 700L, newId)

        assertEquals(updated.scenes.size, 3)
        val added = updated.scene(newId)
        assertEquals(added?.name.orEmpty(), "Cena nova")
        assertTrue(added?.entities?.isEmpty() == true)
        assertEquals(updated.updatedAtEpochMs, 700L)
        assertEquals(updated.scenes[0], baseProject().scenes[0])
    }

    @Test
    fun withAddedSceneRejectsDuplicatesAndInvalidNames() {
        expectFailure<ProjectFormatException> { baseProject().withAddedScene("Outra", 1L, sceneId) }
        expectFailure<ProjectFormatException> { baseProject().withAddedScene("   ", 1L) }
    }

    @Test
    fun withRemovedSceneRemovesSceneAndEntities() {
        val updated = baseProject().withRemovedScene(sceneId, 800L)

        assertEquals(updated.scenes.map { it.id }, listOf(otherSceneId))
        assertEquals(updated.updatedAtEpochMs, 800L)
    }

    @Test
    fun withRemovedSceneRefusesToRemoveLastScene() {
        val single = ProjectDocument(
            id = "11111111-1111-4111-8111-111111111111",
            name = "Projeto",
            scenes = listOf(SceneDocument(id = sceneId, name = "Única")),
        )

        val error = expectFailure<ProjectFormatException> { single.withRemovedScene(sceneId, 1L) }

        assertTrue(error.message.orEmpty().contains("pelo menos uma cena"))
        expectFailure<ProjectFormatException> { baseProject().withRemovedScene("nao-existe", 1L) }
    }

    @Test
    fun withEntityAddedAddsEntityToScene() {
        val newEntity = EntityDocument(id = "66666666-6666-4666-8666-666666666666", name = "  Nova   entidade ", x = 5f)

        val updated = baseProject().withEntityAdded(sceneId, newEntity, 600L)

        val entities = updated.scene(sceneId)?.entities.orEmpty()
        assertEquals(entities.size, 2)
        assertEquals(entities[1].name, "Nova entidade")
        assertEquals(entities[1].x, 5f)
        assertEquals(updated.updatedAtEpochMs, 600L)
        assertEquals(updated.scene(otherSceneId)?.entities.orEmpty().size, 0)
    }

    @Test
    fun withEntityAddedRejectsDuplicateIdInvalidNameAndUnknownScene() {
        val duplicate = EntityDocument(id = entityId, name = "Repetida")
        expectFailure<ProjectFormatException> { baseProject().withEntityAdded(sceneId, duplicate, 1L) }
        expectFailure<ProjectFormatException> {
            baseProject().withEntityAdded(sceneId, EntityDocument(id = "outra", name = " "), 1L)
        }
        expectFailure<ProjectFormatException> {
            baseProject().withEntityAdded("nao-existe", EntityDocument(id = "outra", name = "Valida"), 1L)
        }
    }

    @Test
    fun withEntityUpdatedReplacesFieldsButKeepsOrder() {
        val changed = EntityDocument(
            id = entityId,
            name = "Caixa maior",
            kind = EntityKind.SPRITE,
            x = 9f,
            y = 8f,
            rotation = 90f,
            scaleX = 2f,
            scaleY = 3f,
        )

        val updated = baseProject().withEntityUpdated(sceneId, changed, 650L)

        val entities = updated.scene(sceneId)?.entities.orEmpty()
        assertEquals(entities.size, 1)
        assertEquals(entities[0], changed)
        assertEquals(updated.updatedAtEpochMs, 650L)
    }

    @Test
    fun withEntityUpdatedRejectsUnknownEntityAndScene() {
        val ghost = EntityDocument(id = "nao-existe", name = "Fantasma")
        expectFailure<ProjectFormatException> { baseProject().withEntityUpdated(sceneId, ghost, 1L) }
        expectFailure<ProjectFormatException> { baseProject().withEntityUpdated("nao-existe", ghost, 1L) }
    }

    @Test
    fun withEntityRemovedDeletesOnlyTargetEntity() {
        val updated = baseProject().withEntityRemoved(sceneId, entityId, 750L)

        assertTrue(updated.scene(sceneId)?.entities?.isEmpty() == true)
        assertEquals(updated.scenes.size, 2)
        assertEquals(updated.updatedAtEpochMs, 750L)
    }

    @Test
    fun withEntityRemovedIgnoresUnknownEntityAndRejectsUnknownScene() {
        val updated = baseProject().withEntityRemoved(sceneId, "nao-existe", 750L)

        assertEquals(updated.scene(sceneId)?.entities.orEmpty().size, 1)
        expectFailure<ProjectFormatException> { baseProject().withEntityRemoved("nao-existe", entityId, 1L) }
    }

    @Test
    fun nameRulesValidateAndNormalize() {
        assertTrue(NameRules.isValid("  Projeto   legal "))
        assertFalse(NameRules.isValid(""))
        assertFalse(NameRules.isValid("   \t\n "))
        assertFalse(NameRules.isValid("a".repeat(61)))
        assertTrue(NameRules.isValid("a".repeat(60)))
        assertEquals(NameRules.normalize("  a \n\t b  "), "a b")
        assertEquals(NameRules.requireValid("  Nome  "), "Nome")
        expectFailure<ProjectFormatException> { NameRules.requireValid(" ") }
        expectFailure<ProjectFormatException> { NameRules.requireValid("b".repeat(61)) }
    }

    @Test
    fun copyNameFitsWithinLimit() {
        assertEquals(NameRules.copyName("Projeto", "cópia"), "Projeto cópia")
        assertEquals(NameRules.copyName("  Projeto   legal ", "cópia"), "Projeto legal cópia")

        val longName = "N".repeat(NameRules.MAX_LENGTH)
        val copied = NameRules.copyName(longName, "cópia")

        assertTrue(copied.length <= NameRules.MAX_LENGTH)
        assertTrue(copied.endsWith(" cópia"))
        assertEquals(NameRules.copyName("Projeto", ""), "Projeto")
        assertTrue(NameRules.copyName("x".repeat(80), "").length == NameRules.MAX_LENGTH)
    }

    @Test
    fun idsAreLowercaseUuid() {
        val first = Ids.newId()
        val second = Ids.newId()

        assertEquals(first.length, 36)
        assertTrue(first.all { it in 'a'..'z' || it in '0'..'9' || it == '-' })
        assertTrue(first != second)
    }
}
