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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.forjaengine.coremodel.EntityDocument
import com.forjaengine.coremodel.EntityKind
import com.forjaengine.coremodel.Ids
import com.forjaengine.coremodel.NameRules
import com.forjaengine.coremodel.SceneDocument
import com.forjaengine.coremodel.withEntityAdded
import com.forjaengine.coremodel.withEntityRemoved
import com.forjaengine.coremodel.withEntityUpdated
import com.forjaengine.editor.R
import kotlinx.coroutines.launch

@Composable
fun SceneScreen(
    state: ForjaAppState,
    projectId: String,
    sceneId: String,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val errorText = stringResource(R.string.error_action_failed)

    var loadFailed by remember(projectId) { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }
    var editingEntityId by remember { mutableStateOf<String?>(null) }
    var deleteEntityId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(projectId) {
        val current = state.project
        if (current == null || current.id != projectId) {
            loadFailed = state.loadProject(projectId).isFailure
        }
    }

    val scene: SceneDocument? = state.project
        ?.takeIf { it.id == projectId }
        ?.scenes
        ?.firstOrNull { it.id == sceneId }

    Scaffold(
        topBar = {
            ForjaTopBar(
                title = scene?.name ?: stringResource(R.string.app_name),
                onBack = onBack,
            )
        },
        floatingActionButton = {
            if (scene != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingEntityId = null
                        dialogOpen = true
                    },
                ) {
                    Text(stringResource(R.string.entity_new))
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
                scene != null -> {
                    if (scene.entities.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.entity_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.entity_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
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
                            items(scene.entities, key = { it.id }) { entity ->
                                EntityCard(
                                    entity = entity,
                                    onClick = {
                                        editingEntityId = entity.id
                                        dialogOpen = true
                                    },
                                )
                            }
                        }
                    }
                }

                loadFailed -> {
                    Text(
                        text = stringResource(R.string.scene_missing),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                    )
                }

                else -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }

    val editingEntity = scene?.entities?.firstOrNull { it.id == editingEntityId }
    if (dialogOpen && scene != null) {
        EntityDialog(
            entity = editingEntity,
            onSave = { saved ->
                dialogOpen = false
                val now = System.currentTimeMillis()
                val isExisting = editingEntity != null
                scope.launch {
                    state.updateProject { doc ->
                        if (isExisting) {
                            doc.withEntityUpdated(sceneId, saved, now)
                        } else {
                            doc.withEntityAdded(sceneId, saved, now)
                        }
                    }.onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDelete = if (editingEntity != null) {
                val entityId = editingEntity.id
                val action: () -> Unit = {
                    dialogOpen = false
                    deleteEntityId = entityId
                }
                action
            } else {
                null
            },
            onDismiss = { dialogOpen = false },
        )
    }

    val deletingEntity = scene?.entities?.firstOrNull { it.id == deleteEntityId }
    if (deletingEntity != null) {
        ConfirmDialog(
            title = stringResource(R.string.entity_delete_title),
            message = stringResource(R.string.entity_delete_message, deletingEntity.name),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deleteEntityId = null
                val now = System.currentTimeMillis()
                val entityId = deletingEntity.id
                scope.launch {
                    state.updateProject { doc ->
                        doc.withEntityRemoved(sceneId, entityId, now)
                    }.onFailure {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }
            },
            onDismiss = { deleteEntityId = null },
        )
    }
}

@Composable
private fun EntityCard(entity: EntityDocument, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entity.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.entity_summary,
                    formatDecimal(entity.x),
                    formatDecimal(entity.y),
                    formatDecimal(entity.rotation),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EntityDialog(
    entity: EntityDocument?,
    onSave: (EntityDocument) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(entity?.name ?: "") }
    var xText by remember { mutableStateOf(formatDecimal(entity?.x ?: 0f)) }
    var yText by remember { mutableStateOf(formatDecimal(entity?.y ?: 0f)) }
    var rotationText by remember { mutableStateOf(formatDecimal(entity?.rotation ?: 0f)) }
    var scaleXText by remember { mutableStateOf(formatDecimal(entity?.scaleX ?: 1f)) }
    var scaleYText by remember { mutableStateOf(formatDecimal(entity?.scaleY ?: 1f)) }

    val x = parseDecimalInput(xText)
    val y = parseDecimalInput(yText)
    val rotation = parseDecimalInput(rotationText)
    val scaleX = parseDecimalInput(scaleXText)
    val scaleY = parseDecimalInput(scaleYText)
    val canSave = NameRules.isValid(name) &&
        x != null && y != null && rotation != null && scaleX != null && scaleY != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (entity == null) R.string.entity_new else R.string.entity_edit_title,
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_entity_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(
                        value = xText,
                        onValueChange = { xText = it },
                        label = stringResource(R.string.field_x),
                        valid = x != null,
                        modifier = Modifier.weight(1f),
                    )
                    NumberField(
                        value = yText,
                        onValueChange = { yText = it },
                        label = stringResource(R.string.field_y),
                        valid = y != null,
                        modifier = Modifier.weight(1f),
                    )
                }
                NumberField(
                    value = rotationText,
                    onValueChange = { rotationText = it },
                    label = stringResource(R.string.field_rotation),
                    valid = rotation != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(
                        value = scaleXText,
                        onValueChange = { scaleXText = it },
                        label = stringResource(R.string.field_scale_x),
                        valid = scaleX != null,
                        modifier = Modifier.weight(1f),
                    )
                    NumberField(
                        value = scaleYText,
                        onValueChange = { scaleYText = it },
                        label = stringResource(R.string.field_scale_y),
                        valid = scaleY != null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (x != null && y != null && rotation != null &&
                        scaleX != null && scaleY != null
                    ) {
                        onSave(
                            EntityDocument(
                                id = entity?.id ?: Ids.newId(),
                                name = NameRules.normalize(name),
                                kind = entity?.kind ?: EntityKind.EMPTY,
                                x = x,
                                y = y,
                                rotation = rotation,
                                scaleX = scaleX,
                                scaleY = scaleY,
                            ),
                        )
                    }
                },
                enabled = canSave,
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(stringResource(R.string.action_delete))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        },
    )
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    valid: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = !valid,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        supportingText = {
            if (!valid) {
                Text(stringResource(R.string.field_number_invalid))
            }
        },
        modifier = modifier,
    )
}
