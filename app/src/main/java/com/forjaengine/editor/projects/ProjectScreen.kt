package com.forjaengine.editor.projects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.forjaengine.coremodel.ProjectDocument
import com.forjaengine.coremodel.SceneDocument
import com.forjaengine.coremodel.withAddedScene
import com.forjaengine.coremodel.withRemovedScene
import com.forjaengine.coremodel.withSceneName
import com.forjaengine.editor.R
import kotlinx.coroutines.launch

@Composable
fun ProjectScreen(
    state: ForjaAppState,
    projectId: String,
    onBack: () -> Unit,
    onOpenScene: (SceneDocument) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorText = stringResource(R.string.error_action_failed)
    val project = state.project?.takeIf { it.id == projectId }

    var loadFailed by remember(projectId) { mutableStateOf(false) }
    var showRenameProject by remember { mutableStateOf(false) }
    var showCreateScene by remember { mutableStateOf(false) }
    var menuSceneId by remember { mutableStateOf<String?>(null) }
    var renameScene by remember { mutableStateOf<SceneDocument?>(null) }
    var deleteScene by remember { mutableStateOf<SceneDocument?>(null) }

    LaunchedEffect(projectId) {
        val current = state.project
        if (current == null || current.id != projectId) {
            loadFailed = state.loadProject(projectId).isFailure
        }
    }

    Scaffold(
        topBar = {
            ForjaTopBar(
                title = project?.name ?: stringResource(R.string.app_name),
                onBack = onBack,
                actions = {
                    if (project != null) {
                        TextButton(onClick = { showRenameProject = true }) {
                            Text(stringResource(R.string.action_rename))
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            if (project != null) {
                ExtendedFloatingActionButton(onClick = { showCreateScene = true }) {
                    Text(stringResource(R.string.scene_new))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                project != null -> ProjectContent(
                    project = project,
                    menuSceneId = menuSceneId,
                    onOpenScene = onOpenScene,
                    onMenuToggle = { sceneId ->
                        menuSceneId = if (menuSceneId == sceneId) null else sceneId
                    },
                    onDismissMenu = { menuSceneId = null },
                    onRenameScene = { scene ->
                        menuSceneId = null
                        renameScene = scene
                    },
                    onDeleteScene = { scene ->
                        menuSceneId = null
                        deleteScene = scene
                    },
                )

                loadFailed -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.project_load_failed),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onBack) {
                        Text(stringResource(R.string.action_back))
                    }
                }

                else -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }

    if (showRenameProject && project != null) {
        TextInputDialog(
            title = stringResource(R.string.project_rename_title),
            label = stringResource(R.string.field_project_name),
            initialValue = project.name,
            confirmLabel = stringResource(R.string.action_save),
            onConfirm = { name ->
                showRenameProject = false
                scope.launch {
                    state.renameProject(projectId, name).onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { showRenameProject = false },
        )
    }

    if (showCreateScene && project != null) {
        TextInputDialog(
            title = stringResource(R.string.scene_new),
            label = stringResource(R.string.field_scene_name),
            initialValue = "",
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { name ->
                showCreateScene = false
                val now = System.currentTimeMillis()
                scope.launch {
                    state.updateProject { doc -> doc.withAddedScene(name, now) }.onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { showCreateScene = false },
        )
    }

    renameScene?.let { scene ->
        TextInputDialog(
            title = stringResource(R.string.scene_rename_title),
            label = stringResource(R.string.field_scene_name),
            initialValue = scene.name,
            confirmLabel = stringResource(R.string.action_save),
            onConfirm = { name ->
                renameScene = null
                val now = System.currentTimeMillis()
                scope.launch {
                    state.updateProject { doc -> doc.withSceneName(scene.id, name, now) }.onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { renameScene = null },
        )
    }

    deleteScene?.let { scene ->
        ConfirmDialog(
            title = stringResource(R.string.scene_delete_title),
            message = stringResource(R.string.scene_delete_message, scene.name),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deleteScene = null
                val now = System.currentTimeMillis()
                scope.launch {
                    state.updateProject { doc -> doc.withRemovedScene(scene.id, now) }.onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { deleteScene = null },
        )
    }
}

@Composable
private fun ProjectContent(
    project: ProjectDocument,
    menuSceneId: String?,
    onOpenScene: (SceneDocument) -> Unit,
    onMenuToggle: (String) -> Unit,
    onDismissMenu: () -> Unit,
    onRenameScene: (SceneDocument) -> Unit,
    onDeleteScene: (SceneDocument) -> Unit,
) {
    val canDeleteScene = project.scenes.size > 1
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        R.string.project_resolution,
                        project.settings.designWidth,
                        project.settings.designHeight,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.project_scenes_header),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        items(project.scenes, key = { it.id }) { scene ->
            SceneCard(
                scene = scene,
                menuExpanded = menuSceneId == scene.id,
                canDelete = canDeleteScene,
                onOpen = { onOpenScene(scene) },
                onMenuToggle = { onMenuToggle(scene.id) },
                onDismissMenu = onDismissMenu,
                onRename = { onRenameScene(scene) },
                onDelete = { onDeleteScene(scene) },
            )
        }
    }
}

@Composable
private fun SceneCard(
    scene: SceneDocument,
    menuExpanded: Boolean,
    canDelete: Boolean,
    onOpen: () -> Unit,
    onMenuToggle: () -> Unit,
    onDismissMenu: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpen)
                    .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
            ) {
                Text(
                    text = scene.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.scene_entity_count, scene.entities.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                TextButton(onClick = onMenuToggle) {
                    Text(stringResource(R.string.action_options))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = onDismissMenu,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_rename)) },
                        onClick = onRename,
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete)) },
                        onClick = onDelete,
                        enabled = canDelete,
                    )
                }
            }
        }
    }
}
