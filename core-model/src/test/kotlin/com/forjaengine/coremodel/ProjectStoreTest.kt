package com.forjaengine.coremodel

import org.testng.Assert.assertEquals
import org.testng.Assert.assertFalse
import org.testng.Assert.assertNotEquals
import org.testng.Assert.assertTrue
import org.testng.annotations.AfterMethod
import org.testng.annotations.BeforeMethod
import org.testng.annotations.Test
import java.io.File
import java.nio.file.Files

class ProjectStoreTest {

    private lateinit var root: File
    private lateinit var store: ProjectStore

    @BeforeMethod
    fun setUp() {
        root = Files.createTempDirectory("forja-store-test").toFile()
        store = ProjectStore(root)
    }

    @AfterMethod
    fun tearDown() {
        deleteRecursively(root)
    }

    @Test
    fun createWritesProjectFileAndAssetsFolder() {
        val created = store.create("  Meu   jogo ", "  Cena   inicial ", nowMs = 1000L)

        assertEquals(created.name, "Meu jogo")
        assertEquals(created.createdAtEpochMs, 1000L)
        assertEquals(created.updatedAtEpochMs, 1000L)
        assertEquals(created.formatVersion, ProjectJson.CURRENT_FORMAT_VERSION)
        assertEquals(created.scenes.size, 1)
        assertEquals(created.scenes[0].name, "Cena inicial")
        assertTrue(created.scenes[0].entities.isEmpty())

        val dir = File(root, "projects/${created.id}")
        assertTrue(File(dir, ProjectStore.PROJECT_FILE).isFile)
        assertTrue(File(dir, ProjectStore.ASSETS_DIR).isDirectory)
        assertFalse(File(dir, "${ProjectStore.PROJECT_FILE}.tmp").exists())

        assertEquals(store.load(created.id), created)
        assertTrue(store.exists(created.id))
    }

    @Test
    fun createRejectsInvalidNamesWithoutWriting() {
        expectFailure<ProjectFormatException> { store.create("   ", "Cena 1", 1L) }
        expectFailure<ProjectFormatException> { store.create("Projeto", " ", 1L) }
        expectFailure<ProjectFormatException> { store.create("x".repeat(61), "Cena 1", 1L) }

        val projectsDir = File(root, "projects")
        assertTrue(!projectsDir.exists() || projectsDir.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun listReturnsEmptyWhenRootMissing() {
        assertTrue(store.list().isEmpty())
        assertFalse(store.exists("11111111-1111-4111-8111-111111111111"))
    }

    @Test
    fun listSortsByUpdatedAtDescending() {
        val first = store.create("Primeiro", "Cena", 1000L)
        val second = store.create("Segundo", "Cena", 3000L)
        val third = store.create("Terceiro", "Cena", 2000L)

        assertEquals(store.list().map { it.id }, listOf(second.id, third.id, first.id))

        store.rename(first.id, "Primeiro renomeado", 5000L)

        assertEquals(store.list().map { it.id }, listOf(first.id, second.id, third.id))
    }

    @Test
    fun loadMissingProjectFails() {
        expectFailure<ProjectFormatException> { store.load("11111111-1111-4111-8111-111111111111") }
    }

    @Test
    fun saveKeepsDataAcrossReload() {
        val created = store.create("Projeto", "Cena", 1000L)
        val edited = created.copy(
            name = "Projeto editado",
            updatedAtEpochMs = 2000L,
            settings = ProjectSettings(1920, 1080),
            scenes = created.scenes.map { scene ->
                scene.copy(
                    entities = listOf(
                        EntityDocument(
                            id = Ids.newId(),
                            name = "Jogador",
                            kind = EntityKind.SPRITE,
                            x = -12.5f,
                            y = 40f,
                            rotation = 30f,
                            scaleX = 1.5f,
                            scaleY = 0.75f,
                        ),
                    ),
                )
            },
        )

        store.save(edited)

        assertEquals(store.load(created.id), edited)
    }

    @Test
    fun renamePersistsAndRejectsInvalidName() {
        val created = store.create("Antigo", "Cena", 1000L)

        val renamed = store.rename(created.id, "  Novo   nome ", 4000L)

        assertEquals(renamed.name, "Novo nome")
        assertEquals(renamed.updatedAtEpochMs, 4000L)
        assertEquals(store.load(created.id).name, "Novo nome")

        expectFailure<ProjectFormatException> { store.rename(created.id, " ", 5000L) }
        assertEquals(store.load(created.id).name, "Novo nome")
        assertEquals(store.load(created.id).updatedAtEpochMs, 4000L)
    }

    @Test
    fun duplicateCreatesIndependentCopy() {
        val source = store.create("Original", "Cena 1", 1000L)
        val withEntity = source.withEntityAdded(
            source.scenes[0].id,
            EntityDocument(id = Ids.newId(), name = "Caixa", x = 3f, y = 4f),
            nowMs = 2000L,
        )
        store.save(withEntity)

        val copy = store.duplicate(source.id, "Original cópia", 3000L)

        assertNotEquals(copy.id, source.id)
        assertEquals(copy.name, "Original cópia")
        assertEquals(copy.createdAtEpochMs, 3000L)
        assertEquals(copy.updatedAtEpochMs, 3000L)
        assertEquals(copy.scenes.size, 1)
        assertNotEquals(copy.scenes[0].id, withEntity.scenes[0].id)
        assertEquals(copy.scenes[0].name, "Cena 1")
        assertEquals(copy.scenes[0].entities, withEntity.scenes[0].entities)
        assertEquals(store.load(source.id).name, "Original")
        assertEquals(store.load(copy.id), copy)
        assertEquals(store.list().size, 2)

        store.save(copy.copy(name = "Cópia editada", updatedAtEpochMs = 4000L))
        assertEquals(store.load(source.id).name, "Original")
    }

    @Test
    fun duplicateRejectsInvalidNewName() {
        val source = store.create("Original", "Cena 1", 1000L)

        expectFailure<ProjectFormatException> { store.duplicate(source.id, "  ", 3000L) }
        assertEquals(store.list().size, 1)
    }

    @Test
    fun deleteRemovesProjectFolder() {
        val created = store.create("Apagar", "Cena", 1000L)
        val kept = store.create("Manter", "Cena", 2000L)

        assertTrue(store.delete(created.id))

        assertFalse(store.exists(created.id))
        assertFalse(File(root, "projects/${created.id}").exists())
        assertEquals(store.list().map { it.id }, listOf(kept.id))
        assertFalse(store.delete(created.id))
    }

    @Test
    fun listIgnoresCorruptedProjectsAndUnsafeFolders() {
        val good = store.create("Bom", "Cena", 1000L)
        val projectsDir = File(root, "projects")

        val corrupt = File(projectsDir, "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
        corrupt.mkdirs()
        File(corrupt, ProjectStore.PROJECT_FILE).writeText("{ quebrado", Charsets.UTF_8)

        val missingFile = File(projectsDir, "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb")
        missingFile.mkdirs()

        val unsafe = File(projectsDir, "Pasta Com Espaco")
        unsafe.mkdirs()
        File(unsafe, ProjectStore.PROJECT_FILE).writeText(ProjectJson.encode(good), Charsets.UTF_8)

        val future = File(projectsDir, "cccccccc-cccc-4ccc-8ccc-cccccccccccc")
        future.mkdirs()
        File(future, ProjectStore.PROJECT_FILE).writeText(
            """{ "formatVersion": 99, "id": "cccccccc-cccc-4ccc-8ccc-cccccccccccc", "name": "Futuro" }""",
            Charsets.UTF_8,
        )

        assertEquals(store.list().map { it.id }, listOf(good.id))
        expectFailure<ProjectFormatException> { store.load("cccccccc-cccc-4ccc-8ccc-cccccccccccc") }
    }

    @Test
    fun rejectsUnsafeProjectIds() {
        val source = store.create("Projeto", "Cena", 1000L)

        expectFailure<ProjectFormatException> { store.load("../fora") }
        expectFailure<ProjectFormatException> { store.load("Maiusculo") }
        expectFailure<ProjectFormatException> { store.load("") }
        expectFailure<ProjectFormatException> { store.save(source.copy(id = "../fora")) }
        expectFailure<ProjectFormatException> { store.delete("../fora") }
        expectFailure<ProjectFormatException> { store.load("a".repeat(65)) }
    }

    @Test
    fun loadCorruptedFileFailsWithFormatException() {
        val created = store.create("Projeto", "Cena", 1000L)
        File(root, "projects/${created.id}/${ProjectStore.PROJECT_FILE}").writeText("nada", Charsets.UTF_8)

        expectFailure<ProjectFormatException> { store.load(created.id) }
        assertTrue(store.list().none { it.id == created.id })
    }
}
