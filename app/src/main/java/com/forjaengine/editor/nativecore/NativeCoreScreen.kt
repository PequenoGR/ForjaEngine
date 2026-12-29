package com.forjaengine.editor.nativecore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.forjaengine.editor.R
import com.forjaengine.editor.projects.ForjaTopBar
import com.forjaengine.editor.projects.formatDecimal
import com.forjaengine.engine.EngineStats
import kotlinx.coroutines.delay

@Composable
fun NativeCoreScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val view = remember(context) { NativeEngineView(context) }
    val lifecycleOwner = LocalLifecycleOwner.current

    var spriteCount by remember { mutableStateOf(4) }
    var stats by remember { mutableStateOf<EngineStats?>(null) }
    var rendererInfo by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }

    val startingText = stringResource(R.string.native_starting)

    DisposableEffect(lifecycleOwner, view) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(view) {
        while (true) {
            stats = view.latestStats
            rendererInfo = view.rendererInfo
            failed = view.initFailed
            delay(250L)
        }
    }

    Scaffold(
        topBar = {
            ForjaTopBar(
                title = stringResource(R.string.native_title),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            AndroidView(
                factory = { view },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                update = { it.setSpriteCount(spriteCount) },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (rendererInfo.isEmpty()) startingText else rendererInfo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (failed) {
                    Text(
                        text = stringResource(R.string.native_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                val current = stats
                if (current != null) {
                    Text(
                        text = stringResource(
                            R.string.native_stats_fps,
                            formatDecimal(current.fps),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.native_stats_frame,
                            formatDecimal(current.frameMs),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(R.string.native_stats_sprites, current.sprites),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(R.string.native_stats_vertices, current.vertices),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.native_stats_draw_calls,
                            current.drawCalls,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.native_stats_size,
                            current.width,
                            current.height,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { spriteCount = 4 },
                        enabled = spriteCount != 4,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.native_demo_4))
                    }
                    OutlinedButton(
                        onClick = { spriteCount = 1000 },
                        enabled = spriteCount != 1000,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.native_test_1000))
                    }
                }
            }
        }
    }
}
