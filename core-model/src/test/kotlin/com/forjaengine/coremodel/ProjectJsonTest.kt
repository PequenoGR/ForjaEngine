package com.forjaengine.coremodel

import org.testng.Assert.assertEquals
import org.testng.Assert.assertFalse
import org.testng.Assert.assertTrue
import org.testng.annotations.Test

class ProjectJsonTest {

    private fun sampleProject(): ProjectDocument = ProjectDocument(
        id = "11111111-1111-4111-8111-111111111111",
        name = "Projeto de teste",
        createdAtEpochMs = 1000L,
        updatedAtEpochMs = 2000L,
        settings = ProjectSettings(designWidth = 1920, designHeight = 1080),
        scenes = listOf(
            SceneDocument(
                id = "22222222-2222-4222-8222-222222222222",
                name = "Cena 1",
                entities = listOf(
                    EntityDocument(
                        id = "33333333-3333-4333-8333-333333333333",
                        name = "Heroi",
                        kind = EntityKind.SPRITE,
                        x = 10.5f,
                        y = -3.25f,
                        rotation = 45f,
                        scaleX = 2f,
                        scaleY = 0.5f,
                    ),
                ),
            ),
        ),
    )

    @Test
    fun roundTripKeepsAllFields() {
        val original = sampleProject()

        val encoded = ProjectJson.encode(original)
        val decoded = ProjectJson.decode(encoded)

        assertEquals(decoded, original)
        assertTrue(encoded.contains("\"formatVersion\": 1"))
        assertTrue(encoded.contains("\"name\": \"Heroi\""))
        assertTrue(encoded.contains("\n"))
    }

    @Test
    fun encodeNormalizesRootFormatVersion() {
        val old = sampleProject().copy(formatVersion = 0)

        val encoded = ProjectJson.encode(old)
        val decoded = ProjectJson.decode(encoded)

        assertEquals(decoded.formatVersion, ProjectJson.CURRENT_FORMAT_VERSION)
        assertEquals(decoded, sampleProject())
    }

    @Test
    fun decodeIgnoresUnknownKeys() {
        val text = """
            {
              "formatVersion": 1,
              "id": "11111111-1111-4111-8111-111111111111",
              "name": "Projeto",
              "createdAtEpochMs": 0,
              "updatedAtEpochMs": 0,
              "settings": { "designWidth": 1280, "designHeight": 720, "extra": true },
              "scenes": [],
              "campoFuturo": { "a": 1 }
            }
        """.trimIndent()

        val decoded = ProjectJson.decode(text)

        assertEquals(decoded.name, "Projeto")
        assertEquals(decoded.settings, ProjectSettings())
        assertTrue(decoded.scenes.isEmpty())
    }

    @Test
    fun migratesVersion0Document() {
        val legacy = """
            {
              "title": "Projeto antigo",
              "scenes": [
                {
                  "id": "22222222-2222-4222-8222-222222222222",
                  "name": "Cena antiga",
                  "entities": [
                    {
                      "id": "33333333-3333-4333-8333-333333333333",
                      "name": "Caixa",
                      "posX": 4.0,
                      "posY": 7.5
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val legacyWithId = legacy.replaceFirst("{", "{\n  \"id\": \"11111111-1111-4111-8111-111111111111\",")

        val migrated = ProjectJson.decode(legacyWithId)

        assertEquals(migrated.formatVersion, 1)
        assertEquals(migrated.id, "11111111-1111-4111-8111-111111111111")
        assertEquals(migrated.name, "Projeto antigo")
        assertEquals(migrated.createdAtEpochMs, 0L)
        assertEquals(migrated.updatedAtEpochMs, 0L)
        assertEquals(migrated.settings, ProjectSettings(1280, 720))
        assertEquals(migrated.scenes.size, 1)
        val scene = migrated.scenes[0]
        assertEquals(scene.formatVersion, 1)
        assertEquals(scene.name, "Cena antiga")
        val entity = scene.entities[0]
        assertEquals(entity.id, "33333333-3333-4333-8333-333333333333")
        assertEquals(entity.name, "Caixa")
        assertEquals(entity.kind, EntityKind.EMPTY)
        assertEquals(entity.x, 4.0f)
        assertEquals(entity.y, 7.5f)
        assertEquals(entity.rotation, 0f)
        assertEquals(entity.scaleX, 1f)
        assertEquals(entity.scaleY, 1f)

        val reencoded = ProjectJson.encode(migrated)
        assertTrue(reencoded.contains("\"formatVersion\": 1"))
        assertFalse(reencoded.contains("posX"))
        assertFalse(reencoded.contains("\"title\""))
    }

    @Test
    fun migrationKeepsExistingNameAndAddsMissingDefaults() {
        val legacy = """
            {
              "id": "11111111-1111-4111-8111-111111111111",
              "name": "Nome novo",
              "title": "Nome velho",
              "scenes": [
                {
                  "id": "22222222-2222-4222-8222-222222222222",
                  "name": "Cena",
                  "entities": [
                    {
                      "id": "33333333-3333-4333-8333-333333333333",
                      "name": "Só X",
                      "kind": "CAMERA",
                      "posX": 3,
                      "x": 9
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val migrated = ProjectJson.decode(legacy)

        assertEquals(migrated.name, "Nome novo")
        val entity = migrated.scenes[0].entities[0]
        assertEquals(entity.kind, EntityKind.CAMERA)
        assertEquals(entity.x, 9f)
        assertEquals(entity.y, 0f)
    }

    @Test
    fun decodeRejectsFutureFormatVersion() {
        val future = """
            {
              "formatVersion": 99,
              "id": "11111111-1111-4111-8111-111111111111",
              "name": "Futuro",
              "scenes": []
            }
        """.trimIndent()

        val error = expectFailure<ProjectFormatException> { ProjectJson.decode(future) }

        assertTrue(error.message.orEmpty().contains("99"))
    }

    @Test
    fun decodeRejectsInvalidJson() {
        expectFailure<ProjectFormatException> { ProjectJson.decode("{ nao e json") }
    }

    @Test
    fun decodeRejectsBlankText() {
        expectFailure<ProjectFormatException> { ProjectJson.decode("   ") }
    }

    @Test
    fun decodeRejectsNonObjectRoot() {
        expectFailure<ProjectFormatException> { ProjectJson.decode("[1, 2, 3]") }
    }

    @Test
    fun decodeRejectsMissingRequiredFields() {
        expectFailure<ProjectFormatException> {
            ProjectJson.decode("""{ "formatVersion": 1, "name": "Sem id" }""")
        }
        expectFailure<ProjectFormatException> {
            ProjectJson.decode("""{ "formatVersion": 1, "id": "11111111-1111-4111-8111-111111111111" }""")
        }
    }

    @Test
    fun decodeRejectsInvalidFormatVersionType() {
        expectFailure<ProjectFormatException> {
            ProjectJson.decode(
                """{ "formatVersion": {}, "id": "11111111-1111-4111-8111-111111111111", "name": "X" }""",
            )
        }
        expectFailure<ProjectFormatException> {
            ProjectJson.decode(
                """{ "formatVersion": "abc", "id": "11111111-1111-4111-8111-111111111111", "name": "X" }""",
            )
        }
    }
}
