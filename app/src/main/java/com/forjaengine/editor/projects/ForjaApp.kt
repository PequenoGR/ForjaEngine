package com.forjaengine.editor.projects

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import com.forjaengine.coremodel.ProjectStore
import com.forjaengine.editor.nativecore.NativeCoreScreen
import java.io.File

sealed interface ForjaScreen {
    data object ProjectList : ForjaScreen
    data class Project(val projectId: String) : ForjaScreen
    data class Scene(val projectId: String, val sceneId: String) : ForjaScreen
    data object NativeCore : ForjaScreen
}

@Composable
fun ForjaApp(projectsDir: File, footerText: String) {
    val state = remember(projectsDir) { ForjaAppState(ProjectStore(projectsDir)) }
    val backStack = remember { mutableStateListOf<ForjaScreen>(ForjaScreen.ProjectList) }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        goBack()
    }

    when (val screen = backStack.last()) {
        ForjaScreen.ProjectList -> ProjectListScreen(
            state = state,
            footerText = footerText,
            onOpenProject = { project ->
                backStack.add(ForjaScreen.Project(project.id))
            },
            onOpenNativeCore = {
                backStack.add(ForjaScreen.NativeCore)
            },
        )

        is ForjaScreen.Project -> ProjectScreen(
            state = state,
            projectId = screen.projectId,
            onBack = { goBack() },
            onOpenScene = { scene ->
                backStack.add(ForjaScreen.Scene(screen.projectId, scene.id))
            },
        )

        is ForjaScreen.Scene -> SceneScreen(
            state = state,
            projectId = screen.projectId,
            sceneId = screen.sceneId,
            onBack = { goBack() },
        )

        ForjaScreen.NativeCore -> NativeCoreScreen(
            onBack = { goBack() },
        )
    }
}
