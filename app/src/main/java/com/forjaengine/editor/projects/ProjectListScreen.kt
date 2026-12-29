package com.forjaengine.editor.projects

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.forjaengine.coremodel.NameRules
import com.forjaengine.coremodel.ProjectDocument
import com.forjaengine.editor.R
import kotlinx.coroutines.launch

@Composable
fun ProjectListScreen(
    state: ForjaAppState,
    footerText: String,
    onOpenProject: (ProjectDocument) -> Unit,
    onOpenNativeCore: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorText = stringResource(R.string.error_action_failed)
    val defaultSceneName = stringResource(R.string.scene_default_name)
    val copySuffix = stringResource(R.string.project_copy_suffix)

    var showCreate by remember { mutableStateOf(false) }
    var menuProjectId by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<ProjectDocument?>(null) }
    var duplicateTarget by remember { mutableStateOf<ProjectDocument?>(null) }
    var deleteTarget by remember { mutableStateOf<ProjectDocument?>(null) }

    LaunchedEffect(Unit) {
        state.refreshProjects().onFailure {
            snackbarHostState.showSnackbar(errorText)
        }
    }

    Scaffold(
        topBar = {
            ForjaTopBar(
                title = stringResource(R.string.app_name),
                actions = {
                    TextButton(onClick = onOpenNativeCore) {
                        Text(stringResource(R.string.native_open))
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showCreate = true }) {
                Text(stringResource(R.string.project_new))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {
                    state.loading && state.projects.isEmpty() -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    state.projects.isEmpty() -> {
                        EmptyProjects(modifier = Modifier.align(Alignment.Center))
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(state.projects, key = { it.id }) { project ->
                                ProjectCard(
                                    project = project,
                                    menuExpanded = menuProjectId == project.id,
                                    onOpen = {
                                        scope.launch {
                                            val result = state.loadProject(project.id)
                                            result.fold(
                                                onSuccess = { loaded -> onOpenProject(loaded) },
                                                onFailure = {
                                                    snackbarHostState.showSnackbar(errorText)
                                                },
                                            )
                                        }
                                    },
                                    onMenuToggle = {
                                        menuProjectId =
                                            if (menuProjectId == project.id) null else project.id
                                    },
                                    onDismissMenu = { menuProjectId = null },
                                    onRename = {
                                        menuProjectId = null
                                        renameTarget = project
                                    },
                                    onDuplicate = {
                                        menuProjectId = null
                                        duplicateTarget = project
                                    },
                                    onDelete = {
                                        menuProjectId = null
                                        deleteTarget = project
                                    },
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = footerText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }

    if (showCreate) {
        TextInputDialog(
            title = stringResource(R.string.project_new),
            label = stringResource(R.string.field_project_name),
            initialValue = "",
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { name ->
                showCreate = false
                scope.launch {
                    val result = state.createProject(name, defaultSceneName)
                    result.fold(
                        onSuccess = { created -> onOpenProject(created) },
                        onFailure = {
                            snackbarHostState.showSnackbar(errorText)
                        },
                    )
                }
            },
            onDismiss = { showCreate = false },
        )
    }

    renameTarget?.let { target ->
        TextInputDialog(
            title = stringResource(R.string.project_rename_title),
            label = stringResource(R.string.field_project_name),
            initialValue = target.name,
            confirmLabel = stringResource(R.string.action_save),
            onConfirm = { name ->
                renameTarget = null
                scope.launch {
                    state.renameProject(target.id, name).onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { renameTarget = null },
        )
    }

    duplicateTarget?.let { target ->
        TextInputDialog(
            title = stringResource(R.string.project_duplicate_title),
            label = stringResource(R.string.field_project_name),
            initialValue = NameRules.copyName(target.name, copySuffix),
            confirmLabel = stringResource(R.string.action_duplicate),
            onConfirm = { name ->
                duplicateTarget = null
                scope.launch {
                    state.duplicateProject(target.id, name).onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { duplicateTarget = null },
        )
    }

    deleteTarget?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.project_delete_title),
            message = stringResource(R.string.project_delete_message, target.name),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deleteTarget = null
                scope.launch {
                    state.deleteProject(target.id).onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun EmptyProjects(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.logo_desc),
            modifier = Modifier.size(160.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.project_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.project_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ProjectCard(
    project: ProjectDocument,
    menuExpanded: Boolean,
    onOpen: () -> Unit,
    onMenuToggle: () -> Unit,
    onDismissMenu: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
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
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(
                        R.plurals.project_scene_count,
                        project.scenes.size,
                        project.scenes.size,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.project_updated_at,
                        formatDateTime(project.updatedAtEpochMs),
                    ),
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
                        text = { Text(stringResource(R.string.action_duplicate)) },
                        onClick = onDuplicate,
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_delete)) },
                        onClick = onDelete,
                    )
                }
            }
        }
    }
}
